package com.veap.block.expr;

import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.type.ArrayType;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.lang.model.type.PrimitiveType;
import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 类型: ObjectCreationExpr
 识别方式: Identify ObjectCreationExpr nodes.
 */
public class VariabeDeclarationExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(VariabeDeclarationExprBlockDef.class);

    public VariabeDeclarationExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("variabeDeclarationExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    /**
     * boolean a = true;
     * VariableDeclarationExpr  boolean a = true;
     * >>VariableDeclarator  a = true;
     * >>>>PrimitiveType  boolean；这里为类型定义积木；
     * >>>>SimpleName  s；这里创建为input_field积木；
     * >>>>BooleanLiteralExpr  true；这里创建为boolean值输入积木；
     *
     * VariableDeclarationExpr
     *
     * 作用： 局部变量声明表达式中也包含了类型信息。
     * 情况： 如果局部变量的类型为基本类型（例如 int x = 10;），则在其 childNodes 中能找到 PrimitiveType。
     */
    @Override
    public void bind() {
        /**
         * 变量名称：name
         */
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("modifiers", BindUtil.buildCondition("modifiers", true)));
        /**
         * 变量类型：type PrimitiveType
         * 赋值语句：initializer IntegerLiteralExpr
         */
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(VariableDeclarator.class.getSimpleName(), "variableValue"),
                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "variableValue"));
        BindUtil.registerBind(VariableDeclarationExpr.class.getSimpleName(), VariabeDeclarationExprBlockDef.class.getName(), fieldsStream, statementsStream, null);
    }


}
