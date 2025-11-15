package com.childenglish.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 可选模式匹配验证注解
 * 如果字段为空或null，则跳过验证
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = OptionalPatternValidator.class)
@Documented
public @interface OptionalPattern {
    String message() default "格式不正确";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * 正则表达式
     */
    String regexp();
    
    /**
     * 正则表达式标志
     */
    javax.validation.constraints.Pattern.Flag[] flags() default {};
}

