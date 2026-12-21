package com.github.stazxr.zblog.foundation.mask.core;

import com.github.stazxr.zblog.foundation.mask.MaskScene;
import com.github.stazxr.zblog.foundation.mask.MaskType;

import java.lang.annotation.*;

/**
 * Annotation for field masking.

 * <p>This annotation marks fields that need to be masked.
 *
 * @author SunTao
 * @since 2024-05-15
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface FieldMask {
    /**
     * Masking type.
     * Defaults to first letter mask.
     *
     * @return MaskType enum representing the type of masking
     */
    MaskType type() default MaskType.FIRST_MASK;

    /**
     * 脱敏场景，默认仅处理日志
     *
     * @return MaskScene
     */
    MaskScene scene() default MaskScene.LOG;

    /**
     * 可查看响应明文的角色，支持 ADMIN、ROLE_ADMIN，任一匹配即可
     *
     * @return role_codes
     */
    String[] roles() default {};

    /**
     * 可查看响应明文的权限编码，匹配任一编码或任一指定角色即可
     *
     * @return permission_codes
     */
    String[] permission() default {};
}
