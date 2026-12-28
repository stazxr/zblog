package com.github.stazxr.zblog.foundation.security;

import com.github.stazxr.zblog.foundation.cache.memory.MemoryCache;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.security.jwt.storage.TokenPayload;
import com.github.stazxr.zblog.foundation.security.jwt.storage.impl.JwtTokenStorageImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class JwtSessionStorageTest {
    private final JwtTokenStorageImpl storage = new JwtTokenStorageImpl();
    private final String uid = "session-test-" + UUID.randomUUID();

    @BeforeAll
    public static void initializeCache() {
        GlobalCache.init(new MemoryCache<>());
    }

    @AfterEach
    public void cleanUp() {
        storage.remove(uid);
    }

    @Test
    public void snapshotsDoNotMutateCachedSession() {
        TokenPayload original = login("a1", "r1");
        original.setAccessTokenId("wrong");
        TokenPayload snapshot = storage.get(uid);
        snapshot.setKickOut(true);
        snapshot.getLoginTime().setTime(0);
        assertEquals("a1", storage.get(uid).getAccessTokenId());
        assertFalse(storage.get(uid).isKickOut());
        assertTrue(storage.get(uid).getLoginTime().getTime() > 0);
    }

    @Test
    public void oldRenewalCannotOverwriteNewLoginOrReviveLogout() {
        login("a1", "r1");
        TokenPayload old = storage.get(uid);
        login("a2", "r2");
        assertFalse(renew("r1", "a1", "old"));
        old.setAccessTokenId("old");
        old.setRenewTime(new Date());
        try {
            storage.update(uid, old);
            fail("stale session must be rejected");
        } catch (IllegalStateException expected) {
            assertEquals("a2", storage.get(uid).getAccessTokenId());
        }
        storage.remove(uid);
        assertFalse(renew("r2", "a2", "new"));
        assertNull(storage.get(uid));
    }

    @Test
    public void onlyOneConcurrentRenewalOfSameSnapshotSucceeds() throws Exception {
        login("a1", "r1");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> first = pool.submit(() -> { start.await(); return renew("r1", "a1", "a2"); });
            Future<Boolean> second = pool.submit(() -> { start.await(); return renew("r1", "a1", "a3"); });
            start.countDown();
            boolean a = first.get(5, TimeUnit.SECONDS);
            boolean b = second.get(5, TimeUnit.SECONDS);
            assertTrue(a ^ b);
            assertEquals(a ? "a2" : "a3", storage.get(uid).getAccessTokenId());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    public void kickoutPreservesNewAccessIdAndBlocksRenewal() {
        login("a1", "r1");
        TokenPayload old = storage.get(uid);
        assertTrue(renew("r1", "a1", "a2"));
        old.setKickOut(true);
        storage.update(uid, old);
        assertTrue(storage.get(uid).isKickOut());
        assertEquals("a2", storage.get(uid).getAccessTokenId());
        assertFalse(renew("r1", "a2", "a3"));
    }

    @Test
    public void expiryAndRemainingTtlAreChecked() {
        login("a1", "r1");
        assertFalse(storage.renewAccessToken(uid, "r1", "a1", "a2", new Date(), new Date(0)));
        long before = GlobalCache.expire("TOKEN:" + uid);
        assertTrue(renew("r1", "a1", "a2"));
        long after = GlobalCache.expire("TOKEN:" + uid);
        assertTrue(after > 0 && after <= before + 50);
        try {
            storage.put(uid, new TokenPayload(uid, "test", new Date(), "a3", "r3"), 0);
            fail("zero TTL must be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("a2", storage.get(uid).getAccessTokenId());
        }
    }

    @Test
    public void accessTimeIsMonotonicAndIsolatedWithoutRefreshToken() {
        login("a1", null);
        TokenPayload old = storage.get(uid);
        Date newest = new Date(old.getLoginTime().getTime() + 1000);
        storage.updateAccessTime(old, newest);
        storage.updateAccessTime(storage.get(uid), new Date(newest.getTime() - 1));
        assertEquals(newest, storage.get(uid).getLastAccessTime());
        login("a2", null);
        storage.updateAccessTime(old, new Date(newest.getTime() + 1000));
        TokenPayload current = storage.get(uid);
        assertEquals(current.getLoginTime(), current.getLastAccessTime());
        assertNull(GlobalCache.get("TOKEN_ACCESS_TIME:" + uid + ":a1"));
    }

    private TokenPayload login(String accessId, String refreshId) {
        TokenPayload token = new TokenPayload(uid, "test", new Date(), accessId, refreshId);
        storage.put(uid, token, 60);
        return token;
    }

    private boolean renew(String refreshId, String expectedAccessId, String newAccessId) {
        Date now = new Date();
        return storage.renewAccessToken(uid, refreshId, expectedAccessId, newAccessId, now, new Date(now.getTime() + 60000));
    }

    @Test
    void oldLogoutCannotRemoveNewLogin() {
        TokenPayload old = login("a1", "r1");
        login("a2", "r2");
        assertFalse(storage.removeSession(uid, old.getSessionId()));
        assertTrue(renew("r2", "a2", "a3"));
        assertTrue(storage.removeSession(uid, "r2"));
        assertNull(storage.get(uid));
    }

    @Test
    void simultaneousLogoutAndRenewalCannotReviveSession() throws Exception {
        login("a1", "r1");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> renewal = pool.submit(() -> {
                start.await();
                return renew("r1", "a1", "a2");
            });
            Future<Boolean> logout = pool.submit(() -> {
                start.await();
                return storage.removeSession(uid, "r1");
            });
            start.countDown();
            assertTrue(logout.get(5, TimeUnit.SECONDS));
            renewal.get(5, TimeUnit.SECONDS);
            assertNull(storage.get(uid));
        } finally {
            pool.shutdownNow();
        }
    }
}
