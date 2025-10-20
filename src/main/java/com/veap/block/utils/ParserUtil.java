package com.veap.block.utils;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.*;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.comments.Comment;
import com.google.googlejavaformat.java.FormatterException;
import com.veap.block.BlockGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ParserUtil {
    private static final Logger log = LoggerFactory.getLogger(ParserUtil.class);

    /**
     * 移除当前源文件中的注释
     *
     * @param file
     * @return
     * @throws IOException
     */
    public static String format(File file) throws IOException, FormatterException {
        // 读取文件内容
        String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        return format(content);
    }

    /**
     * 移除当前源代码中的注释并重新格式化
     *
     * @param code
     * @return
     */
    public static String format(String code) throws FormatterException {
        // 解析源码
        JavaParser javaParser = new JavaParser();
        CompilationUnit compilationUnit = javaParser.parse(code);

        // 移除所有注释（先复制，再删除以防止 ConcurrentModificationException）
        new ArrayList<>(compilationUnit.getAllContainedComments()).forEach(Comment::remove);

        // 移除所有导入语句
        new ArrayList<>(compilationUnit.getImports()).forEach(ImportDeclaration::remove);

        // 移除包声明（如果存在）
        compilationUnit.getPackageDeclaration().ifPresent(PackageDeclaration::remove);

        // 获取移除注释、导入和包声明后的源码
        String newCode = compilationUnit.toString();

        // 完成代码格式化
        String formatCode = GoogleJavaFormatter.formatCode(newCode);
        return formatCode;
    }

    /**
     * 解析当前文件源码为积木，并调用前端积木生成代码，在完成格式化
     *
     * @param file
     * @return
     * @throws Exception
     */
    public static String parser(File file) throws Exception {
        // 读取文件内容
        String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        return parser(content);
    }

    /**
     * 解析当前文件源码为积木，并调用前端积木生成代码，在完成格式化
     *
     * @param code
     * @return
     * @throws Exception
     */
    public static String parser(String code) throws Exception {
        StringBuilder stringBuffer = new StringBuilder();
        List<JSONObject> jsonObjects = BlockGenerator.parserCodeToBlock(null, code);
        for (JSONObject jsonObject : jsonObjects) {
            JSONObject codeJsonObject = jsonObject.getJSONObject("programJson");
            String formatCode = BlocklyGenerator.blockToCode(codeJsonObject);
            String removeCommentsCode = format(formatCode);
            stringBuffer.append(removeCommentsCode);
        }
        return stringBuffer.toString();
    }

    public static String getClassName(String code) {
        CompilationUnit compilationUnit = JavaParser.parse(code);
        List<Node> childNodes = compilationUnit.getChildNodes();
        for (Node node : childNodes) {
            if (node instanceof ClassOrInterfaceDeclaration) {
                ClassOrInterfaceDeclaration classOrInterfaceDeclaration = (ClassOrInterfaceDeclaration) node;
                return classOrInterfaceDeclaration.getName().toString();
            }
        }
        return null;
    }

    public static String getPackage(String code) {
        CompilationUnit compilationUnit = JavaParser.parse(code);
        if (compilationUnit.getPackageDeclaration().isPresent()) {
            return compilationUnit.getPackageDeclaration().get().getName().asString();
        }
        return null;
    }

    public static String getImports(String code) {
        CompilationUnit compilationUnit = JavaParser.parse(code);
        NodeList<ImportDeclaration> imports = compilationUnit.getImports();
        if (compilationUnit.getPackageDeclaration().isPresent()) {
            return compilationUnit.getPackageDeclaration().get().getName().asString();
        }
        return null;
    }

}
