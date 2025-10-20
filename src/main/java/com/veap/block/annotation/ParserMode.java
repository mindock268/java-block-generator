package com.veap.block.annotation;

import java.lang.annotation.*;

/**
 * 自定义javaparser解析模式：默认为整个类每个对象每个函数均解析；
 * 标注在类上：仅解析为API，不解析API的实现详情；
 * 标注在函数上：仅当前函数解析为API，不解析API的实现详情；
 */
@Target({ElementType.TYPE, ElementType.METHOD})
// 运行时保留，可以通过反射访问
@Retention(RetentionPolicy.RUNTIME)
// 包含在javadoc中
@Documented
public @interface ParserMode {

    String value() default "";


}
