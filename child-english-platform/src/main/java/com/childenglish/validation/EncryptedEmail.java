package com.childenglish.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 加密邮箱验证注解
 * 验证加密后的邮箱格式（先解密再验证）
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EncryptedEmailValidator.class)
@Documented
public @interface EncryptedEmail {
    String message() default "邮箱格式不正确";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}

