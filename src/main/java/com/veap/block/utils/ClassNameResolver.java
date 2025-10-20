package com.veap.block.utils;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Node;
import org.reflections.Reflections;
import org.reflections.scanners.SubTypesScanner;
import org.reflections.scanners.TypeAnnotationsScanner;
import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;
import org.reflections.util.FilterBuilder;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.util.*;
import java.util.stream.Collectors;

public class ClassNameResolver {

    public static String findClassPackage(String filePath, String className) throws IOException {
        CompilationUnit compilationUnit = JavaParser.parseResource(filePath);
        return findClassPackage(compilationUnit, className);
    }

    /**
     * 从给定的Node递归查找并获取指定类名的完整包路径
     *
     * @param node      起始节点
     * @param className 需要查找的类名
     * @return 完整的类包路径，找不到返回null
     */
    public static String findClassPackage(Node node, String className) {
        // 向父节点递归查找import语句
        while (node != null) {
            // 如果是CompilationUnit（Java文件的根节点），我们可以开始检查导入
            if (node instanceof CompilationUnit) {
                CompilationUnit compilationUnit = (CompilationUnit) node;
                List<ImportDeclaration> imports = compilationUnit.getImports();
                // 遍历所有的import声明，查找类名
                for (ImportDeclaration importDeclaration : imports) {
                    String importName = importDeclaration.getNameAsString();

                    // 如果import的类名匹配，就返回完整的包路径
                    if (importName.endsWith("." + className)) {
                        return importName;
                    }
                    // 如果import是通配符导入（*），进一步查找该包
                    if (importDeclaration.isAsterisk()) {
                        // 去掉通配符，得到包路径
                        String fullClassName = findClassInPackage(importName, className);
                        if (fullClassName != null) {
                            return fullClassName;
                        }
                    }
                }
                if(coreClassesIndex.contains(className)){
                    return "";
                }else{
                    // 如果直接import未找到，再查找包路径中是否有通配符匹配
                    // 如果没有找到，则返回当前类文件的包路径 + 类名作为默认值
                    return compilationUnit.getPackageDeclaration()
                            .map(pkg -> pkg.getNameAsString() + "." + className)
                            .orElse(className);  // 如果没有包声明，就只返回类名
                }
            }
            // 向上递归到父节点
            node = node.getParentNode().orElse(null);
        }
        // 如果没有找到返回null
        return null;
    }

    public static final List<String> coreClassesIndex = Arrays.asList(
            "Appendable",
            "AutoCloseable",
            "CharSequence",
            "Cloneable",
            "Comparable",
            "Iterable",
            "Runnable",
            "Boolean",
            "Byte",
            "Character",
            "Class",
            "ClassLoader",
            "Compiler",
            "Double",
            "Enum",
            "Float",
            "InheritableThreadLocal",
            "Integer",
            "Long",
            "Math",
            "Number",
            "Object",
            "Package",
            "Process",
            "ProcessBuilder",
            "Runtime",
            "RuntimePermission",
            "SecurityManager",
            "Short",
            "StackTraceElement",
            "StrictMath",
            "String",
            "StringBuffer",
            "StringBuilder",
            "System",
            "Thread",
            "ThreadGroup",
            "ThreadLocal",
            "Throwable",
            "Void"
    );


    /**
     * 查找指定包中是否包含目标类名
     *
     * @param packageName 包路径
     * @param className   需要查找的类名
     * @return 完整的类名（如果找到了），否则返回null
     */
    private static String findClassInPackage(String packageName, String className) {
        Reflections reflections = new Reflections(
                new ConfigurationBuilder()
                        .forPackages(packageName)
                        .filterInputsBy(new FilterBuilder()
                                .includePackage(packageName)
                                .exclude("META-INF.*")) // 排除清单文件扫描‌:ml-citation{ref="1,2" data="citationList"}
                        .setScanners(
                                new SubTypesScanner(false),
                                new TypeAnnotationsScanner()
                        )
                        .addUrls(ClasspathHelper.forPackage(packageName)) // 显式指定类加载路径‌:ml-citation{ref="1" data="citationList"}
        );
        // 获取所有类型（含Object子类和非子类）
        Set<Class<?>> allTypes = reflections.getSubTypesOf(Object.class);

        // 分类过滤
        Set<Class<?>> classes = allTypes.stream()
                .filter(clazz -> !clazz.isInterface() && !clazz.isAnnotation())
                .collect(Collectors.toSet());

//        Set<Class<?>> abstractClasses = classes.stream()
//                .filter(Class::isAbstract)
//                .collect(Collectors.toSet());

        Set<Class<?>> interfaces = allTypes.stream()
                .filter(Class::isInterface)
                .collect(Collectors.toSet());

        Set<Class<? extends Annotation>> annotations =
                reflections.getSubTypesOf(Annotation.class);

        // 合并去重
        Set<Class<?>> finalResult = new LinkedHashSet<>();
        finalResult.addAll(classes);
//        finalResult.addAll(abstractClasses);
        finalResult.addAll(interfaces);
        finalResult.addAll(annotations);
        for (Class clazz : finalResult) {
            if (Objects.equals(clazz.getSimpleName(), className)) {
                return clazz.getName();
            }
        }
        return null; // 如果没有找到该类
    }

    /**
     * 查找指定包中是否包含目标类名
     *
     * @param packageName 包路径
     * @param className   需要查找的类名
     * @return 完整的类名（如果找到了），否则返回null
     */
    private static String findClassInPackage1(String packageName, String className) {
        try {
            // 获取类加载器
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            String path = packageName.replace('.', '/');
            File directory = new File(classLoader.getResource(path).toURI());

            // 获取指定包路径下所有类文件
            FilenameFilter filter = (dir, name) -> name.endsWith(".class");
            File[] files = directory.listFiles(filter);

            // 遍历文件，加载类
            for (File file : files) {
                String classFileName = file.getName();
                String classNameFromFile = classFileName.substring(0, classFileName.length() - 6); // 去掉.class后缀

                // 检查类名是否匹配
                if (classNameFromFile.equals(className)) {
                    String fullClassName = packageName + "." + classNameFromFile;
                    Class<?> clazz = classLoader.loadClass(fullClassName);
                    return clazz.getName(); // 返回完整的类名
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // 如果没有找到该类
    }
}
