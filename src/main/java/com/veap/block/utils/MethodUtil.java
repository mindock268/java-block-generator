package com.veap.block.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

public class MethodUtil {
    private static final Logger log = LoggerFactory.getLogger(MethodUtil.class);

    /**
     * 判断类包含指定名称的函数
     *
     * @param clazz
     * @param methodName
     * @return
     */
    public static boolean hasMethod(Class<?> clazz, String methodName) {
        Method[] methods = clazz.getDeclaredMethods();
        for (Method method : methods) {
            if (method.getName().equals(methodName)) {
                return true;
            }
        }
        Class<?> superclass = clazz.getSuperclass();
        if (null != superclass) {
            return hasMethod(superclass, methodName);
        }
        return false;
    }

    /**
     * 获取当前类指定名称的函数
     *
     * @param clazz
     * @param methodName
     * @return
     * @throws NoSuchMethodException
     */
    public static Method getMethod(Class<?> clazz, String methodName) throws NoSuchMethodException {
        Method clazzMethod = clazz.getMethod(methodName);
        if (null != clazzMethod) {
            return clazzMethod;
        }
        Class<?> superclass = clazz.getSuperclass();
        if (null != superclass) {
            return getMethod(superclass, methodName);
        }
        return null;
    }


}
