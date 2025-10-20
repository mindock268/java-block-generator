package com.veap.block.utils;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class JavaFileCompiler {

    /**
     * 编译指定文件路径的 Java 源文件
     * @param filePath Java 源文件的绝对路径
     * @return 编译成功返回 "Compilation succeeded!"，否则返回编译错误信息
     * @throws IOException 编译期间可能抛出 IO 异常
     */
    public static String compileFile(String filePath) throws IOException {
        // 1. 获取系统 Java 编译器
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            return "Error: No system Java compiler available. 请确保使用 JDK 而非 JRE 运行。";
        }

        // 2. 创建 DiagnosticCollector 用于收集编译期间的诊断信息
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

        // 3. 创建文件管理器，管理编译过程中的文件
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null);

        // 4. 将待编译的文件转换为 JavaFileObject 集合
        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromStrings(Arrays.asList(filePath));

        // 5. 设置编译选项，如当前工程的类路径
        //    这里通过 System.getProperty("java.class.path") 获取当前运行环境的类路径
        List<String> options = Arrays.asList("-classpath", System.getProperty("java.class.path"), "-d", getOutputDirectory(filePath));

        // 6. 创建编译任务
        JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, diagnostics, options, null, compilationUnits);

        // 7. 执行编译任务
        boolean success = task.call();

        // 关闭文件管理器
        fileManager.close();

        // 8. 返回编译结果
        if (success) {
            return "OK";
        } else {
            StringBuilder errorMsg = new StringBuilder("Compilation failed with following errors:\n");
            for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
                errorMsg.append(diagnostic.getKind())
                        .append(" at line ")
                        .append(diagnostic.getLineNumber())
                        .append(": ")
                        .append(diagnostic.getMessage(null))
                        .append("\n");
            }
            return errorMsg.toString();
        }
    }

    /**
     * 根据源文件路径获取编译输出目录（-d 参数值）。
     * 思路：
     * 1. 从源文件所在目录向上查找，直到找到同时存在 pom.xml 和 src/main/java 的目录，认为该目录为模块根目录。
     * 2. 模块根目录下默认输出目录为 target/classes。
     * 3. 若未找到，则尝试替换路径中的 "src/main/java" 部分；否则返回默认 target/classes 的绝对路径。
     *
     * @param sourceFilePath 源文件绝对路径
     * @return 编译输出目录的绝对路径
     */
    public static String getOutputDirectory(String sourceFilePath) {
        File sourceFile = new File(sourceFilePath);
        File parent = sourceFile.getParentFile();
        File moduleRoot = null;

        // 向上遍历，查找同时含有 pom.xml 和 src/main/java 的目录
        while (parent != null) {
            File pom = new File(parent, "pom.xml");
            File srcMainJava = new File(parent, "src" + File.separator + "main" + File.separator + "java");
            if (pom.exists() && srcMainJava.exists()) {
                moduleRoot = parent;
                break;
            }
            parent = parent.getParentFile();
        }

        if (moduleRoot != null) {
            // 返回当前模块的 target/classes 目录
            File targetDir = new File(moduleRoot, "target" + File.separator + "classes");
            return targetDir.getAbsolutePath();
        }

        // 如果未找到符合条件的模块根目录，尝试通过替换 "src/main/java" 来生成输出目录
        String normalizedPath = sourceFilePath.replace("\\", File.separator).replace("/", File.separator);
        String key = File.separator + "src" + File.separator + "main" + File.separator + "java";
        if (normalizedPath.contains(key)) {
            String outPath = normalizedPath.replace(key, File.separator + "target" + File.separator + "classes");
            return new File(outPath).getAbsolutePath();
        }

        // 否则返回默认值（以当前工作目录为基础）
        return new File("target" + File.separator + "classes").getAbsolutePath();
    }

    // 示例入口：直接传入文件路径参数进行编译验证
    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.err.println("Usage: JavaFileCompiler <filePath>");
            System.exit(1);
        }
        String result = compileFile(args[0]);
        System.out.println(result);
    }
}

