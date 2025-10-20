package com.veap.block.utils.java;

import com.veap.block.utils.AnnotationInspector;
import com.veap.block.utils.ClassNameResolver;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AnnotationInspectorUtil {

    /**
     * 获取指定注解源文件的属性清单
     *
     * @param filePath  注解源文件路径
     * @param className 注解类名称
     * @return
     */
    public static String[][] getAnnotationAttrArr(String filePath, String className) {
        String classPackage = null;
        try {
            classPackage = ClassNameResolver.findClassPackage(filePath, className);
        } catch (IOException e) {
        }
        return getAnnotationAttrArrPackage(classPackage, className);
    }

    /**
     * 获取指定注解源文件的属性清单
     *
     * @param classPackage 注解源文件包路径
     * @param className    注解类名称
     * @return
     */
    public static String[][] getAnnotationAttrArrPackage(String classPackage, String className) {
        try {
            if (!classPackage.endsWith("." + className)) {
                classPackage = classPackage + "." + className;
            }
            Class aClass = Class.forName(classPackage);
            List<Map<String, Object>> annotationAttributes = AnnotationInspector.getAnnotationAttributes(aClass);
            String string[][] = new String[annotationAttributes.size()][2];
            for (int i = 0; i < annotationAttributes.size(); i++) {
                Map<String, Object> map = annotationAttributes.get(i);
                String namess = map.get("name").toString();
                string[i] = new String[]{namess, namess};
            }
            return string;
        } catch (ClassNotFoundException e) {

        }
        return null;
    }

    /**
     * 获取指定包路径下注解源文件的属性清单
     *
     * @param classPackage 注解源文件包路径
     * @param className    注解类名称
     * @return
     */
    public static List<AnnotationVO> getAnnotationAttrArrPackage1(String classPackage, String className) {
        try {
            if (!classPackage.endsWith("." + className)) {
                classPackage = classPackage + "." + className;
            }
            Class aClass = Class.forName(classPackage);
            List<AnnotationVO> annotationVOList = new ArrayList<>();
            List<Map<String, Object>> annotationAttributes = AnnotationInspector.getAnnotationAttributes(aClass);
            for (int i = 0; i < annotationAttributes.size(); i++) {
                Map<String, Object> map = annotationAttributes.get(i);
                String atype = map.get("type").toString();
//                if(Objects.equals(type, "String")){
//                    annotationVOList.add(new AnnotationVO(map.get("name").toString(), map.get("name").toString(), map.get("type").toString()));
//                }
                annotationVOList.add(new AnnotationVO(map.get("name").toString(), map.get("name").toString(), map.get("type").toString()));
            }
            return annotationVOList;
        } catch (ClassNotFoundException e) {

        }
        return null;
    }


}
