package com.github.stazxr.zblog.foundation.security;

import com.github.stazxr.zblog.foundation.security.core.SecurityUser;
import com.github.stazxr.zblog.foundation.security.core.UserType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class SecurityUtilsTest {
    @AfterEach
    public void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void authenticatedPrincipalIsSecurityUser() {
        SecurityUser user = user();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        assertTrue(SecurityUtils.isAuthenticated());
        assertSame(user, SecurityUtils.getLoginUser());
        assertEquals(Long.valueOf(1L), SecurityUtils.getLoginId());
        assertTrue(SecurityUtils.isAdmin());
    }

    @Test
    public void anonymousAndUnauthenticatedAreRejected() {
        SecurityContextHolder.clearContext();
        assertFalse(SecurityUtils.isAuthenticated());
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "test", "anonymousUser", Collections.singletonList(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));
        assertFalse(SecurityUtils.isAuthenticated());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user(), null));
        assertFalse(SecurityUtils.isAuthenticated());
    }

    @Test
    public void incompleteAdministratorCannotBypassIdentityCheck() {
        SecurityUser user = user();
        user.setId(null);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        assertFalse(SecurityUtils.isAuthenticated());
        assertFalse(SecurityUtils.isAdmin());
        assertFalse(SecurityUtils.hasPermission("test"));
        try {
            SecurityUtils.getLoginUser();
            fail("invalid principal must be rejected");
        } catch (InsufficientAuthenticationException expected) {
            // expected
        }
    }

    private SecurityUser user() {
        SecurityUser user = new SecurityUser();
        user.setId(1L);
        user.setUsername("test");
        user.setUserType(UserType.ADMIN_USER.getType());
        return user;
    }
}
