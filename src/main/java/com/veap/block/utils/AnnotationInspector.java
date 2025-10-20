package com.veap.block.utils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnnotationInspector {
    /**
     * 获取注解定义的属性清单及元数据
     * @param annotationClass 注解类型（如MyAnnotation.class）
     * @return List<Map<String, Object>> 包含属性名、类型、初始值的集合
     */
    public static List<Map<String, Object>> getAnnotationAttributes(Class<? extends Annotation> annotationClass) {
        List<Map<String, Object>> attributes = new ArrayList<>();

        // 仅处理注解类型‌:ml-citation{ref="1,5" data="citationList"}
        if (!annotationClass.isAnnotation()) {
            return attributes;
        }

        // 遍历注解定义的方法（对应属性）‌:ml-citation{ref="5,7" data="citationList"}
        for (Method method : annotationClass.getDeclaredMethods()) {
            // 过滤掉非属性方法（如Object继承的方法）‌:ml-citation{ref="5,7" data="citationList"}
            if (method.getParameterCount() == 0 && method.getDeclaringClass() == annotationClass) {
                Map<String, Object> attr = new HashMap<>();
                attr.put("name", method.getName());
                attr.put("type", method.getReturnType().getSimpleName());
                attr.put("defaultValue", method.getDefaultValue());
                attributes.add(attr);
            }
        }
        return attributes;
    }
}

