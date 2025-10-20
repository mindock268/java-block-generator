package com.veap.block.expr;

import com.github.javaparser.ast.expr.*;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 * - **描述**：表示括号括起来的表达式。
 * - **支持嵌套**：可以括起任何表达式。
 */
public class EnclosedExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(EnclosedExprBlockDef.class);

    public final static String testCode = "int result = ((a + b) * c); // EnclosedExpr 嵌套 BinaryExpr";

    public EnclosedExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("enclosedExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", "inner")

//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(UnaryExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(ArrayAccessExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(CastExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(ConditionalExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(EnclosedExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(AssignExpr.class.getSimpleName(), "inner"),
//
//
//                new AbstractMap.SimpleEntry<>(LiteralExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(LongLiteralExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(LiteralStringValueExpr.class.getSimpleName(), "inner"),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), "inner")
        );
        BindUtil.registerBind(EnclosedExpr.class.getSimpleName(), EnclosedExprBlockDef.class.getName(), null, statementsStream, null);
    }
}
