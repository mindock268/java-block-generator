package com.veap.block.expr;

import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.ExpressionStmt;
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
 * - **描述**：表示 Lambda 表达式。
 * - **支持嵌套**：Lambda 体可以包含任意表达式。
 */
public class LambdaExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(LambdaExprBlockDef.class);

    public final static String testCode = "Runnable r = () -> System.out.println(a + b); // LambdaExpr 中包含 MethodCallExpr 和 BinaryExpr";

    public LambdaExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("lambdaExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {

        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(Parameter.class.getSimpleName(), "lamParam"),
                new AbstractMap.SimpleEntry<>(BlockStmt.class.getSimpleName(), "blockStmt"),
                new AbstractMap.SimpleEntry<>(ExpressionStmt.class.getSimpleName(), "blockStmt"),
                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "blockStmt"));

        BindUtil.registerBind(LambdaExpr.class.getSimpleName(), LambdaExprBlockDef.class.getName(), null, statementsStream, null);
    }


}
