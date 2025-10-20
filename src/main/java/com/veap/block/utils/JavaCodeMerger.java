package com.veap.block.utils;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.stmt.BlockStmt;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class JavaCodeMerger {
    /**
     * 合并源文件与 blockly 生成的更新代码。
     *
     * @param filePath 源文件路径
     * @param code     blockly 生成的更新代码
     * @param mode     更新模式："class" 表示仅更新类级（不更新方法体），"method" 表示更新涉及的方法体
     */
    public static void mergeCode(String filePath, String code, String mode) throws IOException {
        // 解析原始源文件与更新代码
        CompilationUnit originalUnit = JavaParser.parse(new File(filePath));
        CompilationUnit updatedUnit = JavaParser.parse(code);

        Optional<ClassOrInterfaceDeclaration> originalClassOpt = originalUnit.findFirst(ClassOrInterfaceDeclaration.class);
        Optional<ClassOrInterfaceDeclaration> updatedClassOpt = updatedUnit.findFirst(ClassOrInterfaceDeclaration.class);

        if (originalClassOpt.isPresent() && updatedClassOpt.isPresent()) {
            mergeClassDeclaration(originalClassOpt.get(), updatedClassOpt.get(), mode);
        }

        // 将合并后的结果写回文件
        Files.write(Paths.get(filePath), originalUnit.toString().getBytes());
    }

    /**
     * 合并类级别的所有变化，包括修饰符、注解、extends/implements、字段、方法及内部类
     */
    private static void mergeClassDeclaration(ClassOrInterfaceDeclaration originalClass,
                                              ClassOrInterfaceDeclaration updatedClass,
                                              String mode) {
        // 更新类的修饰符、注解、继承和实现关系
        originalClass.setModifiers(updatedClass.getModifiers());
        originalClass.setAnnotations(updatedClass.getAnnotations());
        originalClass.setExtendedTypes(updatedClass.getExtendedTypes());
        originalClass.setImplementedTypes(updatedClass.getImplementedTypes());

        // 合并字段
        mergeFields(originalClass, updatedClass);

        // 合并方法
        mergeMethods(originalClass, updatedClass, mode);

        // 合并内部类（递归处理）
        List<ClassOrInterfaceDeclaration> updatedInnerClasses = updatedClass.getMembers().stream()
                .filter(m -> m instanceof ClassOrInterfaceDeclaration)
                .map(m -> (ClassOrInterfaceDeclaration) m)
                .collect(Collectors.toList());
        for (ClassOrInterfaceDeclaration updatedInner : updatedInnerClasses) {
            Optional<ClassOrInterfaceDeclaration> matchingOriginalInner = originalClass.getMembers().stream()
                    .filter(m -> m instanceof ClassOrInterfaceDeclaration)
                    .map(m -> (ClassOrInterfaceDeclaration) m)
                    .filter(origInner -> origInner.getNameAsString().equals(updatedInner.getNameAsString()))
                    .findFirst();
            if (matchingOriginalInner.isPresent()) {
                mergeClassDeclaration(matchingOriginalInner.get(), updatedInner, mode);
            } else {
                // 新增内部类
                originalClass.addMember(updatedInner.clone());
            }
        }
        // 删除原有但更新中已删除的内部类（此处可按需求添加）
    }

    /**
     * 合并字段：处理新增、删除、更新变量的定义、修饰符、注解以及初始化表达式
     */
    private static void mergeFields(ClassOrInterfaceDeclaration originalClass,
                                    ClassOrInterfaceDeclaration updatedClass) {
        // 构造更新字段映射：变量名 -> FieldDeclaration（更新代码中每个字段可能只声明了一个变量）
        Map<String, FieldDeclaration> updatedFieldMap = new HashMap<>();
        for (FieldDeclaration field : updatedClass.getFields()) {
            for (VariableDeclarator var : field.getVariables()) {
                updatedFieldMap.put(var.getNameAsString(), field);
            }
        }

        // 构造原始字段映射：变量名 -> FieldDeclaration
        Map<String, FieldDeclaration> originalFieldMap = new HashMap<>();
        for (FieldDeclaration field : originalClass.getFields()) {
            for (VariableDeclarator var : field.getVariables()) {
                originalFieldMap.put(var.getNameAsString(), field);
            }
        }

        // 处理更新字段：如果已存在则更新；不存在则新增
        for (Map.Entry<String, FieldDeclaration> entry : updatedFieldMap.entrySet()) {
            String varName = entry.getKey();
            FieldDeclaration updatedField = entry.getValue();
            Optional<VariableDeclarator> updatedVarOpt = getVariableByName(updatedField, varName);
            if (!updatedVarOpt.isPresent()) {
                continue;
            }
            VariableDeclarator updatedVar = updatedVarOpt.get();

            if (originalFieldMap.containsKey(varName)) {
                // 字段存在，更新：初始化表达式、类型、注解、修饰符
                FieldDeclaration originalField = originalFieldMap.get(varName);
                Optional<VariableDeclarator> originalVarOpt = getVariableByName(originalField, varName);
                if (originalVarOpt.isPresent()) {
                    VariableDeclarator originalVar = originalVarOpt.get();
                    // 更新初始化表达式：有则更新，否则移除
                    if (updatedVar.getInitializer().isPresent()) {
                        Expression updatedInit = updatedVar.getInitializer().get().clone();
                        originalVar.setInitializer(updatedInit);
                    } else {
                        originalVar.removeInitializer();
                    }
                    // 更新类型
                    originalVar.setType(updatedVar.getType());
                    // 更新字段上的注解和修饰符（注解与修饰符是作用在 FieldDeclaration 层级的）
                    originalField.setAnnotations(updatedField.getAnnotations());
                    originalField.setModifiers(updatedField.getModifiers());
                }
            } else {
                // 字段在原始代码中不存在，新增整个字段声明
                originalClass.addMember(updatedField.clone());
            }
        }

        // 删除原始中存在但更新中已删除的字段
        List<FieldDeclaration> fieldsToRemove = new ArrayList<>();
        for (FieldDeclaration origField : originalClass.getFields()) {
            // 如果该声明中的所有变量都在更新代码中不存在，则移除整个字段声明
            List<VariableDeclarator> varsToRemove = new ArrayList<>();
            for (VariableDeclarator origVar : origField.getVariables()) {
                if (!updatedFieldMap.containsKey(origVar.getNameAsString())) {
                    varsToRemove.add(origVar);
                }
            }
            if (varsToRemove.size() == origField.getVariables().size()) {
                fieldsToRemove.add(origField);
            } else {
                varsToRemove.forEach(origVar -> origField.getVariables().remove(origVar));
            }
        }
        fieldsToRemove.forEach(field -> originalClass.getMembers().remove(field));
    }

    /**
     * 根据变量名获取 FieldDeclaration 中对应的 VariableDeclarator
     * @param field FieldDeclaration 对象
     * @param varName 变量名称
     * @return 如果找到则返回 Optional 包含 VariableDeclarator，否则返回 Optional.empty()
     */
    public static Optional<VariableDeclarator> getVariableByName(FieldDeclaration field, String varName) {
        return field.getVariables().stream()
                .filter(var -> var.getNameAsString().equals(varName))
                .findFirst();
    }

    /**
     * 合并方法：处理方法签名、修饰符、注解以及根据模式更新方法体（mode=="method"时更新方法体）
     */
    private static void mergeMethods(ClassOrInterfaceDeclaration originalClass,
                                     ClassOrInterfaceDeclaration updatedClass,
                                     String mode) {
        // 构造更新方法映射：方法签名 -> MethodDeclaration
        Map<String, MethodDeclaration> updatedMethodMap = new HashMap<>();
        for (MethodDeclaration method : updatedClass.getMethods()) {
            updatedMethodMap.put(method.getSignature().asString(), method);
        }

        // 构造原始方法映射
        Map<String, MethodDeclaration> originalMethodMap = new HashMap<>();
        for (MethodDeclaration method : originalClass.getMethods()) {
            originalMethodMap.put(method.getSignature().asString(), method);
        }

        // 对于更新中存在的每个方法，若原始中已存在则更新修饰符、注解、参数、返回类型及（在 mode 为 "method"时）方法体；否则新增方法
        for (Map.Entry<String, MethodDeclaration> entry : updatedMethodMap.entrySet()) {
            String signature = entry.getKey();
            MethodDeclaration updatedMethod = entry.getValue();
            if (originalMethodMap.containsKey(signature)) {
                MethodDeclaration originalMethod = originalMethodMap.get(signature);
                originalMethod.setAnnotations(updatedMethod.getAnnotations());
                originalMethod.setModifiers(updatedMethod.getModifiers());
                originalMethod.setType(updatedMethod.getType());
                originalMethod.setParameters(updatedMethod.getParameters());
                // 若 mode 为 "method"，更新方法体；否则保持原有方法体不变
                if ("method".equals(mode)) {
                    if (updatedMethod.getBody().isPresent()) {
                        originalMethod.setBody(updatedMethod.getBody().get().clone());
                    } else {
                        originalMethod.removeBody();
                    }
                }
            } else {
                // 新增方法，根据 mode 决定是否添加完整方法体
                MethodDeclaration newMethod = updatedMethod.clone();
                if ("class".equals(mode)) {
                    newMethod.setBody(new BlockStmt()); // 方法体置空
                }
                originalClass.addMember(newMethod);
            }
        }

        // 删除原始中存在但更新中已删除的方法
        List<MethodDeclaration> methodsToRemove = new ArrayList<>();
        for (MethodDeclaration origMethod : originalClass.getMethods()) {
            if (!updatedMethodMap.containsKey(origMethod.getSignature().asString())) {
                methodsToRemove.add(origMethod);
            }
        }
        methodsToRemove.forEach(method -> originalClass.getMembers().remove(method));
    }


}
