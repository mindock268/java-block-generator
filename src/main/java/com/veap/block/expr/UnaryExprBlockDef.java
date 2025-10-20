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
 * 类型: UnaryExpr
 * 识别方式: Detect UnaryExpr with operators like ++ or --.
 */

/**
 * 类型: AssignExpr
 * 识别方式: Check for AssignExpr node type in the AST.
 * - **描述**：表示一元运算符（如取反、递增等）。
 * - **支持嵌套**：操作数可以是任意表达式。
 */
public class UnaryExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(UnaryExprBlockDef.class);

    public UnaryExprBlockDef() {
        super();
        super.setType("unaryExprBlock");
        this.setRightConnection(null);
        this.addMessage("返回对象 %1", new BlockCom("assignmentBlock", "returnObj"));
    }

    /**
     * 处理的表达式：
     * a++
     * b--
     * 等java语句
     * 解析结构：
     * ExpressionStmt
     * >>UnaryExpr
     * >>>>NameExpr
     * 注册映射为：UnaryExpr
     */
    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("operator", "operator"),
                new AbstractMap.SimpleEntry<>("isPostfix", BindUtil.buildCondition("postfix", true))
        );
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", "variableName")
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(LongLiteralExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(UnaryExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(ArrayAccessExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(CastExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(EnclosedExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), "variableName"),
//                new AbstractMap.SimpleEntry<>(Name.class.getSimpleName(), "variableName")
        );
        BindUtil.registerBind(UnaryExpr.class.getSimpleName(), UnaryExprBlockDef.class.getName(), fieldsStream, statementsStream, null);
    }
}
