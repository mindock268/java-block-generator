package com.veap.block.utils;

import static com.veap.block.utils.PathUtil.findProjectRoot;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseProblemException;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.AnnotationDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ProjectAnalyzer {

    // ------------------- 数据结构定义 -------------------

    public static class ClassInfo {
        private final String className;
        private final String packageName;

        public ClassInfo(String className, String packageName) {
            this.className = className;
            this.packageName = packageName;
        }

        public String getClassName() {
            return className;
        }

        public String getPackageName() {
            return packageName;
        }

        @Override
        public String toString() {
            return "ClassInfo{package='" + packageName + "', className='" + className + "'}";
        }
    }

    public static class ClassMembers {
        private final List<String> fields;
        private final List<String> methods;

        public ClassMembers(List<String> fields, List<String> methods) {
            this.fields = fields;
            this.methods = methods;
        }

        public List<String> getFields() {
            return fields;
        }

        public List<String> getMethods() {
            return methods;
        }

        @Override
        public String toString() {
            return "ClassMembers{fields=" + fields + ", methods=" + methods + "}";
        }
    }

    /**
     * 索引条目，包括类名、包路径及类型标记：
     *  - type 为 "ANNOTATION" 表示注解，
     *  - type 为 "CLASS" 表示所有非注解类型（包含接口、抽象类、实体类、枚举等）
     */
    public static class IndexEntry {
        private final String className;
        private final String packageName;
        private final String type; // "ANNOTATION" 或 "CLASS"

        public IndexEntry(String className, String packageName, String type) {
            this.className = className;
            this.packageName = packageName;
            this.type = type;
        }

        public String getClassName() {
            return className;
        }

        public String getPackageName() {
            return packageName;
        }

        public String getType() {
            return type;
        }

        public String getFullName() {
            return packageName.isEmpty() ? className : packageName + "." + className;
        }

        @Override
        public String toString() {
            return "IndexEntry{fullName='" + getFullName() + "', type='" + type + "'}";
        }
    }

    // ------------------- 工程扫描工具函数 -------------------

    /**
     * 返回整个工程引入的 jar 文件清单。
     * 结合系统 classpath（包含 Maven/Gradle 依赖）与工程目录中存在的 jar（如 lib 下）。
     */
    public static List<Path> listProjectJarFiles(Path projectRoot) {
        Set<Path> jarPaths = new HashSet<>();
        String classpath = System.getProperty("java.class.path");
        for (String entry : classpath.split(File.pathSeparator)) {
            if (entry.endsWith(".jar")) {
                jarPaths.add(Paths.get(entry));
            }
        }
        try (Stream<Path> stream = Files.walk(projectRoot)) {
            stream.filter(p -> !Files.isDirectory(p))
                    .filter(p -> p.toString().endsWith(".jar"))
                    .forEach(jarPaths::add);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>(jarPaths);
    }

    /**
     * 返回当前工程中所有 Java 源文件的类信息（不包括 jar 内的），包含类名称及包路径。
     */
    public static List<ClassInfo> getAllJavaSourceFiles(Path projectRoot) {
        List<ClassInfo> classInfos = new ArrayList<>();
        Set<String> excludeDirs = new HashSet<>(Arrays.asList("target", "build", ".git", "out", "lib"));
        try (Stream<Path> stream = Files.walk(projectRoot)) {
            List<Path> javaFiles = stream.filter(p -> !Files.isDirectory(p))
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> {
                        for (Path part : p) {
                            if (excludeDirs.contains(part.toString())) {
                                return false;
                            }
                        }
                        return true;
                    })
                    .collect(Collectors.toList());
            for (Path javaFile : javaFiles) {
                try {
                    CompilationUnit cu = JavaParser.parse(javaFile);
                    String packageName = cu.getPackageDeclaration().map(pkg -> pkg.getNameAsString()).orElse("");
                    // 针对文件中所有顶级类型独立加入索引
                    for (TypeDeclaration<?> type : cu.getTypes()) {
                        String className = type.getNameAsString();
                        classInfos.add(new ClassInfo(className, packageName));
                    }
                } catch (IOException | ParseProblemException e) {
                    System.err.println("解析文件出错: " + javaFile + " - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return classInfos;
    }

    /**
     * 返回指定 jar 文件中的所有类信息，解析 .class 文件得到类名称与包路径。
     */
    public static List<ClassInfo> getClassesFromJar(Path jarPath) {
        List<ClassInfo> classInfos = new ArrayList<>();
        try (JarFile jarFile = new JarFile(jarPath.toFile())) {
            Enumeration<JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (!entry.isDirectory() && entry.getName().endsWith(".class")) {
                    String classFile = entry.getName().replace('/', '.');
                    String fullClassName = classFile.substring(0, classFile.length() - 6);
                    int lastDot = fullClassName.lastIndexOf('.');
                    String packageName = (lastDot > 0) ? fullClassName.substring(0, lastDot) : "";
                    String className = (lastDot > 0) ? fullClassName.substring(lastDot + 1) : fullClassName;
                    classInfos.add(new ClassInfo(className, packageName));
                }
            }
        } catch (IOException e) {
            System.err.println("解析 jar 文件出错: " + jarPath + " - " + e.getMessage());
        }
        return classInfos;
    }

    /**
     * 返回整个工程下所有 jar 文件中的所有类信息。
     */
    public static List<ClassInfo> getAllClassesFromJars(Path projectRoot) {
        List<ClassInfo> allClassInfos = new ArrayList<>();
        List<Path> jarFiles = listProjectJarFiles(projectRoot);
        for (Path jar : jarFiles) {
            List<ClassInfo> jarClasses = getClassesFromJar(jar);
            allClassInfos.addAll(jarClasses);
        }
        return allClassInfos;
    }

    /**
     * 返回指定 Java 源文件中直接定义的属性和方法清单。
     * 针对文件中每个顶级类型均独立处理，确保多类型文件中其它类型也能建立索引。
     */
    public static ClassMembers getClassMembers(Path javaFile) {
        List<String> fieldsList = new ArrayList<>();
        List<String> methodsList = new ArrayList<>();
        try {
            CompilationUnit cu = JavaParser.parse(javaFile);
            if (!cu.getTypes().isEmpty()) {
                for (TypeDeclaration<?> type : cu.getTypes()) {
                    try {
                        for (FieldDeclaration field : type.getFields()) {
                            field.getVariables().forEach(variable ->
                                    fieldsList.add(variable.getType() + " " + variable.getNameAsString())
                            );
                        }
                        for (MethodDeclaration method : type.getMethods()) {
                            methodsList.add(method.getDeclarationAsString(false, false, false));
                        }
                    } catch (Exception ex) {
                        System.err.println("处理类型 " + type.getNameAsString() + " 时出错: " + ex.getMessage());
                    }
                }
            }
        } catch (IOException | ParseProblemException e) {
            System.err.println("解析文件出错: " + javaFile + " - " + e.getMessage());
        }
        return new ClassMembers(fieldsList, methodsList);
    }

    // ------------------- 缓存索引与搜索功能 -------------------

    private static List<IndexEntry> annotationIndex = new ArrayList<>();
    private static List<IndexEntry> allClassesIndex = new ArrayList<>();
    private static volatile boolean indexBuilt = false;
    private static volatile boolean indexBuilding = false;
    private static final Object indexLock = new Object();

    /**
     * 构建缓存索引：扫描所有 Java 源文件和 jar 文件，
     * 分别提取注解（AnnotationDeclaration 及 jar 中的注解）和所有类（包括接口、抽象类、实体类、枚举等）。
     * 为避免重复，使用 Set 保存已添加的全限定名称。
     * 单例模式：若已有构建任务在运行，则不允许再次启动，并直接输出提示信息。
     */
    private static void buildIndex(Path projectRoot) {
        System.out.println("类索引准备构建！！！");
        if (indexBuilt) {
            return;
        }
        synchronized (indexLock) {
            if (indexBuilding) {
                System.err.println("索引正在构建中，请稍后再试。");
                return;
            }
            indexBuilding = true;
            System.out.println("类索引构建完成！！！");
        }
        // 用于去重
        Set<String> annotationSet = new HashSet<>();
        Set<String> allClassesSet = new HashSet<>();

        // 1. 扫描项目源码
        Set<String> excludeDirs = new HashSet<>(Arrays.asList("target", "build", ".git", "out", "lib"));
        List<Path> javaFiles = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(projectRoot)) {
            javaFiles = stream.filter(p -> !Files.isDirectory(p))
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> {
                        for (Path part : p) {
                            if (excludeDirs.contains(part.toString())) {
                                return false;
                            }
                        }
                        return true;
                    })
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
        }
        for (Path javaFile : javaFiles) {
            try {
                CompilationUnit cu = JavaParser.parse(javaFile);
                String packageName = cu.getPackageDeclaration().map(pkg -> pkg.getNameAsString()).orElse("");
                for (TypeDeclaration<?> type : cu.getTypes()) {
                    try {
                        String className = type.getNameAsString();
                        String fullName = packageName.isEmpty() ? className : packageName + "." + className;
                        if (type instanceof AnnotationDeclaration) {
                            if (!annotationSet.contains(fullName)) {
                                annotationIndex.add(new IndexEntry(className, packageName, "ANNOTATION"));
                                annotationSet.add(fullName);
                            }
                        } else if (type instanceof ClassOrInterfaceDeclaration || type instanceof EnumDeclaration) {
                            if (!allClassesSet.contains(fullName)) {
                                allClassesIndex.add(new IndexEntry(className, packageName, "CLASS"));
                                allClassesSet.add(fullName);
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("处理类型 " + type.getNameAsString() + " in file " + javaFile + " 时出错: " + e.getMessage());
                    }
                }
            } catch (Exception e) {
                System.err.println("解析源码文件出错: " + javaFile + " - " + e.getMessage());
            }
        }

        // 2. 扫描 jar 文件中的所有类
        List<Path> jarFiles = listProjectJarFiles(projectRoot);
        for (Path jar : jarFiles) {
            List<ClassInfo> jarClasses = getClassesFromJar(jar);
            for (ClassInfo ci : jarClasses) {
                String fullName = ci.getPackageName().isEmpty() ? ci.getClassName() : ci.getPackageName() + "." + ci.getClassName();
                try {
                    Class<?> clazz = Class.forName(fullName);
                    if (clazz.isAnnotation()) {
                        if (!annotationSet.contains(fullName)) {
                            annotationIndex.add(new IndexEntry(ci.getClassName(), ci.getPackageName(), "ANNOTATION"));
                            annotationSet.add(fullName);
                        }
                    } else {
                        if (!allClassesSet.contains(fullName)) {
                            allClassesIndex.add(new IndexEntry(ci.getClassName(), ci.getPackageName(), "CLASS"));
                            allClassesSet.add(fullName);
                        }
                    }
                } catch (ClassNotFoundException e) {
                    // 过滤掉常见的无需加载的包，避免大量警告
                    if (!fullName.startsWith("org.springframework.boot.loader.jar")
                            && !fullName.startsWith("com.mchange")
                            && !fullName.startsWith("org.bouncycastle")) {
                        System.err.println("警告：无法加载类 " + fullName + " - " + e.getMessage());
                    }
                } catch (Throwable t) {
                    // 忽略其他异常
                }
            }
        }
        synchronized (indexLock) {
            indexBuilt = true;
            indexBuilding = false;
        }
    }

    /**
     * 搜索辅助：在给定索引列表中过滤满足 query 的条目，
     * 采用忽略大小写的 startsWith 匹配，并返回前 50 条。
     */
    private static List<IndexEntry> searchIndex(List<IndexEntry> indexList, String query) {
        String q = query.toLowerCase();
        return indexList.stream()
                .filter(e -> e.getClassName().toLowerCase().startsWith(q))
                .sorted(Comparator.comparing(IndexEntry::getClassName))
                .limit(50)
                .collect(Collectors.toList());
    }

    /**
     * 根据用户输入进行搜索：
     *  - 若输入以 "@" 开头，则在注解索引中搜索（忽略 "@" 后的内容）。
     *  - 否则在所有类索引中搜索（包含接口、抽象类、实体类、枚举等）。
     */
    public static List<IndexEntry> search(String query, Path projectRoot) {
        buildIndex(projectRoot);
        if (query.startsWith("@")) {
            String realQuery = query.substring(1);
            return searchIndex(annotationIndex, realQuery);
        } else {
            return searchIndex(allClassesIndex, query);
        }
    }

    // ------------------- 自动启动索引构建任务 -------------------
    // 当 Web 项目启动时，该类被加载时会自动启动后台索引构建任务
    static {
        new Thread(() -> {
            try {
                Thread.sleep(5000); // 延迟 5 秒以确保 Web 容器启动完成
                buildIndex(findProjectRoot());
            } catch (Exception e) {
                System.err.println("自动构建索引失败: " + e.getMessage());
            }
        }, "IndexBuilder").start();
    }
}
