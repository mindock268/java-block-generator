package com.veap.block.utils;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.FileFilter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class PathUtil {

    /**
     * 查询当前项目下所有的源文件
     * @return
     */
    public List<File> findAllJavaFileList() {
        List<File> javaFiles1 = new ArrayList<>();
        File projectRoot = findProjectRoot().toFile();
        if (projectRoot == null) {
            throw new RuntimeException("Unable to locate project root directory.");
        }
        List<File> moduleSourceDirectories = findModuleSourceDirectories(projectRoot);
        if (moduleSourceDirectories.isEmpty()) {
            throw new RuntimeException("No module source directories found.");
        }
        for (File sourceDirectory : moduleSourceDirectories) {
            List<File> javaFiles = findJavaFiles(sourceDirectory);
            for (File javaFile : javaFiles) {
                javaFiles1.add(javaFile);
            }
        }
        return javaFiles1;
    }

    /**
     * 查找项目根目录：
     * 对于 Maven 项目，查找目录中存在 pom.xml 且该 pom.xml 不包含 <parent> 节点的目录
     * 对于 Gradle 项目，查找同时存在 build.gradle 和 settings.gradle[.kts] 的目录
     * 如果未找到则抛出异常
     */
    public static Path findProjectRoot() {
        Path current = Paths.get("").toAbsolutePath();
        while (current != null) {
            // Maven项目判断
            Path pom = current.resolve("pom.xml");
            if (Files.exists(pom)) {
                if (!hasParentPom(pom)) {
                    return current;
                }
            }
            // Gradle项目判断
            Path buildGradle = current.resolve("build.gradle");
            Path settingsGradle = current.resolve("settings.gradle");
            Path settingsGradleKts = current.resolve("settings.gradle.kts");
            if (Files.exists(buildGradle) && (Files.exists(settingsGradle) || Files.exists(settingsGradleKts))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Project root not found");
    }

    /**
     * 辅助方法：判断给定 pom.xml 文件中是否存在 <parent> 节点
     */
    private static boolean hasParentPom(Path pomPath) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // 防止XXE漏洞的简单设置（生产环境下请更严格配置）
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(pomPath.toFile());
            NodeList parentList = doc.getElementsByTagName("parent");
            return parentList.getLength() > 0;
        } catch (Exception e) {
            // 若解析出错，则认为没有父项目信息
            return false;
        }
    }

    /**
     * 找到当前项目下所有模块源文件根路径
     *
     * @param projectRoot
     * @return
     */
    private List<File> findModuleSourceDirectories(File projectRoot) {
        List<File> moduleDirectories = new ArrayList<>();
        File[] subdirectories = projectRoot.listFiles(File::isDirectory);
        if (subdirectories != null) {
            for (File subdirectory : subdirectories) {
                File moduleSource = new File(subdirectory, "src/main/java");
                if (moduleSource.exists() && moduleSource.isDirectory()) {
                    moduleDirectories.add(moduleSource);
                } else {
                    moduleDirectories.addAll(findModuleSourceDirectories(subdirectory));
                }
            }
        }
        return moduleDirectories;
    }

    /**
     * 递归找到当前目录下的所有java源文件
     *
     * @param directory
     * @return
     */
    private List<File> findJavaFiles(File directory) {
        List<File> javaFiles = new ArrayList<>();
        if (directory.isDirectory()) {
            File[] files = directory.listFiles((FileFilter) pathname ->
                    pathname.isDirectory() || pathname.getName().endsWith(".java"));
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        javaFiles.addAll(findJavaFiles(file));
                    } else {
                        javaFiles.add(file);
                    }
                }
            }
        }
        return javaFiles;
    }


    /**
     * 递归方式获取指定工程路径下所有的modules
     *
     * @param pomFile
     * @return
     */
    public List<ModuleNode> parsePomForModules(File pomFile) {
        String projectRootPath = "";
        if (pomFile == null) {
            Path projectRoot = PathUtil.findProjectRoot();
            projectRootPath = projectRoot.toString();
            pomFile = new File(projectRootPath + "/pom.xml");
        }
        List<ModuleNode> modules = new ArrayList<>();
        if (pomFile.exists()) {
            try (Scanner scanner = new Scanner(pomFile)) {
                boolean insideModules = false;
                boolean insideDescription = false;
                String description = "";
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.equals("<modules>")) {
                        insideModules = true;
                    } else if (line.equals("</modules>")) {
                        insideModules = false;
                    } else if (insideModules && line.startsWith("<module>")) {
                        String moduleName = line.replace("<module>", "").replace("</module>", "").trim();
                        File modulePomFile = new File(projectRootPath + "/" + moduleName + "/pom.xml");
                        modules.add(new ModuleNode(moduleName, parsePomForModules(modulePomFile), getDescriptionFromPom(modulePomFile)));
                    } else if (line.startsWith("<description>")) {
                        insideDescription = true;
                        description = line.replace("<description>", "").replace("</description>", "").trim();
                    } else if (insideDescription && line.endsWith("</description>")) {
                        insideDescription = false;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return modules;
    }

    private String getDescriptionFromPom(File pomFile) {
        if (!pomFile.exists()) return "";
        try (Scanner scanner = new Scanner(pomFile)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.startsWith("<description>")) {
                    return line.replace("<description>", "").replace("</description>", "").trim();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    /**
     * 递归方式获取指定工程路径下所有的java源文件
     * @param directory
     * @return
     */
    /**
     * 递归列出目录下的文件节点，并对只有一个子目录的情况进行合并：
     * 1. 对于 "src" 开头的链条，使用 "/" 合并；
     * 2. 对于 "com" 开头的链条，使用 "." 合并；
     * 3. 其他情况下，如果目录下只有一个子目录，也进行合并。
     *
     * @param directory 源目录
     * @return 文件节点列表
     */
    public List<FileNode> listFiles(File directory) {
        List<FileNode> fileList = new ArrayList<>();
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                // 忽略 target 和 test 目录
                if (Objects.equals(file.getName(), "target") || Objects.equals(file.getName(), "test")) {
                    continue;
                }
                if (file.isDirectory()) {
                    fileList.add(createFileNode(file));
                } else {
                    fileList.add(new FileNode(file.getName(), null, false));
                }
            }
        }
        return fileList;
    }

    /**
     * 根据目录构造 FileNode，并尝试合并只有一个子目录的情况
     *
     * @param directory 当前目录
     * @return 合并后的 FileNode
     */
    private FileNode createFileNode(File directory) {
        List<FileNode> children = listFiles(directory);
        FileNode node = new FileNode(directory.getName(), children, true);
        return mergeSingleChild(node);
    }

    /**
     * 如果节点只有一个子目录，则合并父子节点，直到遇到多个子节点或没有子节点。
     * 合并时，如果合并链首节点为 "src" 则使用 "/" 连接，
     * 如果为 "com" 则使用 "." 连接，否则默认使用 "/"。
     *
     * @param node 待合并的节点
     * @return 合并后的节点
     */
    private FileNode mergeSingleChild(FileNode node) {
        List<String> names = new ArrayList<>();
        names.add(node.name);
        FileNode current = node;
        // 当当前节点只有一个子目录时，合并其名称
        while (current.children != null
                && current.children.size() == 1
                && current.children.get(0).isDir) {
            current = current.children.get(0);
            names.add(current.name);
        }
        // 根据首个名称确定连接符
        String joiner = ".";
//        if (!names.isEmpty()) {
//            if ("com".equals(names.get(0))) {
//                joiner = ".";
//            } else if ("src".equals(names.get(0))) {
//                joiner = "/";
//            }
//        }
        String mergedName = String.join(joiner, names);
        return new FileNode(mergedName, current.children, true);
    }

    public static class ModuleNode {
        public String name;
        public String description;
        public List<ModuleNode> children;

        public Boolean isModule = true;

        public ModuleNode(String name, List<ModuleNode> children, String description) {
            this.name = name;
            this.children = children;
            this.description = description;
        }
    }

    public static class FileNode {
        public String name;
        public List<FileNode> children;

        public Boolean isDir = false;

        public FileNode(String name, List<FileNode> children, Boolean isDir) {
            this.name = name;
            this.children = children;
            this.isDir = isDir;
        }
    }

}
