package com.veap.block.expr;

import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.InstanceOfExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 * - **描述**：表示 `instanceof` 运算符。
 * - **支持嵌套**：左操作数可以是任意表达式。
 */
public class InstanceOfExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(InstanceOfExprBlockDef.class);

    public final static String testCode = "if (obj instanceof List) { // InstanceOfExpr 的左操作数是对象引用\n" +
            "    // ...\n" +
            "}\n";

    public InstanceOfExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("instanceOfExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "left"),
                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), "left"),
                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), "right"));

        BindUtil.registerBind(InstanceOfExpr.class.getSimpleName(), InstanceOfExprBlockDef.class.getName(), null, statementsStream, null);
    }


}
