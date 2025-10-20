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
 * - **描述**：表示赋值表达式。
 * - **支持嵌套**：左值和右值可以是任意表达式。
 */
public class AssignExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(AssignExprBlockDef.class);

    public final static String testCode = "int x = (a + b); // AssignExpr 的右值是 BinaryExpr";

    public AssignExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("assignExprBlock");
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
//                new AbstractMap.SimpleEntry<>(ArrayAccessExpr.class.getSimpleName(), "left"),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), "left"),
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), BindUtil.buildCondition("left", false, "left", "*")),
//
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), BindUtil.buildCondition("right", false, "right", "*")),
//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), "right"),
//
//                new AbstractMap.SimpleEntry<>(LiteralExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(LongLiteralExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(LiteralStringValueExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), "right"),
//
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "right"),
//                new AbstractMap.SimpleEntry<>(EnclosedExpr.class.getSimpleName(), "right")
        );

        BindUtil.registerBind(AssignExpr.class.getSimpleName(), AssignExprBlockDef.class.getName(), fieldsStream, statementsStream, null);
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
        AssignExpr binaryExpr = (AssignExpr) node;
        fields.put("operator", binaryExpr.getOperator().asString());
        return JSONMergeUtil.merge(fields, blockNodeFields);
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
        String parentNodeTargetValue = NodeUtil.getNodeAttrStringValue(parentNode, "target");
        String parentNodeRightValue = NodeUtil.getNodeAttrStringValue(parentNode, "value");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(parentNodeTargetValue, nodeStringValue)) {
            fieldsJson.put("left", "*");
        }
        if (Objects.equals(parentNodeRightValue, nodeStringValue)) {
            fieldsJson.put("right", "*");
        }
        return fieldsJson;
    }

}
