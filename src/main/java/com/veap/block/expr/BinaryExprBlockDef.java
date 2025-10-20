package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.*;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.JSONMergeUtil;
import com.veap.block.utils.NodeUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * - **描述**：表示二元运算符（如加法、减法、逻辑与或等）。
 * - **支持嵌套**：左操作数和右操作数可以是任意表达式。
 */
public class BinaryExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(UnaryExprBlockDef.class);

    public final static String testCode = "int result = (a + b) * (c - d); // BinaryExpr 嵌套 BinaryExpr";

    public BinaryExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("binaryExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("operator", "operator"));

        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("left", false, "left","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("right", false, "right","*"))

//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(UnaryExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(CastExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(ThisExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(TypeExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(EnclosedExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(ArrayAccessExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(ConditionalExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(UnaryExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(CastExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(ThisExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(TypeExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(EnclosedExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(ArrayAccessExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(ConditionalExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*"))
        );
        BindUtil.registerBind(BinaryExpr.class.getSimpleName(), BinaryExprBlockDef.class.getName(), fieldsStream, statementsStream, null);
    }


    @Override
    public Object buildCondition(Node node) {
        if (null == node) {
            return null;
        }
        //如果当前节点不存在父级，直接调用基类实现，返回当前节点的类名称
        if (!node.getParentNode().isPresent()) {
            return super.buildCondition(node);
        }
        Node parentNode = node.getParentNode().get();
        JSONObject fieldsJson = new JSONObject();
        /**
         * 添加当前节点的类型到动态构建的匹配条件中
         */
        {
            String type = node.getClass().getSimpleName();
            if (StringUtils.isNotEmpty(type)) {
                fieldsJson.put("type", type);
            }
        }
        String parentNodeLeftValue = NodeUtil.getNodeAttrStringValue(parentNode, "left");
        String parentNodeRightValue = NodeUtil.getNodeAttrStringValue(parentNode, "right");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(parentNodeLeftValue, nodeStringValue)) {
            fieldsJson.put("left", "*");
        }
        if (Objects.equals(parentNodeRightValue, nodeStringValue)) {
            fieldsJson.put("right", "*");
        }
        return fieldsJson;
    }

    /**
     * 处理当前表达式的运算符，举例：++，--等
     *
     * @param node
     * @return
     */
    @Override
    public JSONObject buildFields(Node node) {
        JSONObject blockNodeFields = super.buildFields(node);
        JSONObject fields = new JSONObject();
        BinaryExpr binaryExpr = (BinaryExpr) node;
        fields.put("operator", binaryExpr.getOperator().asString());
        return JSONMergeUtil.merge(fields, blockNodeFields);
    }


}
