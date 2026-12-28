package com.github.stazxr.zblog.foundation.mask;

import org.junit.jupiter.api.Test;
import com.alibaba.fastjson2.annotation.JSONField;
import com.github.stazxr.zblog.foundation.mask.core.FieldMask;
import com.github.stazxr.zblog.foundation.mask.filter.MaskFilter;
import com.github.stazxr.zblog.foundation.mask.filter.ResponseMaskFilter;
import com.github.stazxr.zblog.foundation.security.core.SecurityRole;
import com.github.stazxr.zblog.foundation.security.core.SecurityUser;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MaskContractTest {
    static class Contact {
        @JSONField(name = "contact")
        @FieldMask(type = MaskType.MOBILE_NUMBER, scene = MaskScene.ALL, roles = "EDITOR")
        public String[] phones;

        @JSONField(name = "secret")
        @FieldMask(type = MaskType.PASSWORD)
        public String password;
    }

    static class Member extends Contact {}

    @Test
    void masksInheritedAliasesAndNestedValuesWithoutChangingSource() {
        ResponseMaskFilter filter = new ResponseMaskFilter();
        Member member = new Member();
        String[] source = {"13812345678"};
        List<Object> list = new ArrayList<>();
        list.add(Collections.singletonMap("phone", source));
        list.add(list);
        Object masked = filter.apply(member, "contact", list);
        assertTrue(masked.toString().contains("138****5678"), masked.toString());
        assertEquals("13812345678", source[0]);
        assertFalse(filter.includeField(member, "secret", "password"));
    }

    @Test
    void roleOnlyAllowsPlaintextInResponse() {
        SecurityUser user = mock(SecurityUser.class);
        when(user.getId()).thenReturn(2L);
        when(user.getUsername()).thenReturn("editor");
        SecurityRole role = new SecurityRole();
        role.setRoleCode("ROLE_EDITOR");
        role.setEnabled(true);
        doReturn(Collections.singletonList(role)).when(user).getAuthorities();
        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
            Member member = new Member();
            String phone = "13812345678";
            assertEquals(phone, new ResponseMaskFilter().apply(member, "contact", phone));
            assertNotEquals(phone, new MaskFilter().apply(member, "contact", phone));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
