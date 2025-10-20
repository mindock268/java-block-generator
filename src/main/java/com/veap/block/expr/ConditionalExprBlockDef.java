package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.*;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.NodeUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.Objects;
import java.util.stream.Stream;
/**
 类型: ConditionalExpr
 识别方式: Identify ConditionalExpr nodes.
 */
/**
 * - **描述**：表示三元条件表达式。
 * - **支持嵌套**：条件、真值和假值部分可以是任意表达式。
 */
public class ConditionalExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ConditionalExprBlockDef.class);

    public final static String testCode = "int result = (a > b) ? (b + c) : (c - d); // ConditionalExpr 嵌套 BinaryExpr";

    public ConditionalExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("conditionalExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("condExpr", false, "condition","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("thenExpr", false, "then","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("elseExpr", false, "else","*"))

//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(EnclosedExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(UnaryExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(LiteralExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(LongLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(LiteralStringValueExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), BindUtil.buildCondition("condExpr", false, "condition","*")),
//
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(LiteralExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(LongLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(LiteralStringValueExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(UnaryExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//                new AbstractMap.SimpleEntry<>(EnclosedExpr.class.getSimpleName(), BindUtil.buildCondition("thenExpr", false, "then","*")),
//
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(LiteralExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(LongLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(LiteralStringValueExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(UnaryExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*")),
//                new AbstractMap.SimpleEntry<>(EnclosedExpr.class.getSimpleName(), BindUtil.buildCondition("elseExpr", false, "else","*"))

        );
        BindUtil.registerBind(ConditionalExpr.class.getSimpleName(), ConditionalExprBlockDef.class.getName(), null, statementsStream, null);
    }


    @Override
    public Object buildCondition(Node node){
        if(null == node){
            return null;
        }
        //如果当前节点不存在父级，直接调用基类实现，返回当前节点的类名称
        if(!node.getParentNode().isPresent()){
            return super.buildCondition(node);
        }
        Node parentNode = node.getParentNode().get();
        if(parentNode instanceof ConditionalExpr){
            JSONObject fieldsJson = new JSONObject();
            /**
             * 添加当前节点的类型到动态构建的匹配条件中
             */
            {
                String type = node.getClass().getSimpleName();
                if(StringUtils.isNotEmpty(type)){
                    fieldsJson.put("type", type);
                }
            }
            String parentNodeConditionValue = NodeUtil.getNodeAttrStringValue(parentNode, "condition");
            String parentNodeThenValue = NodeUtil.getNodeAttrStringValue(parentNode, "thenExpr");
            String parentNodeElseValue = NodeUtil.getNodeAttrStringValue(parentNode, "elseExpr");
            String nodeStringValue = NodeUtil.getNodeStringValue(node);
            if(Objects.equals(parentNodeConditionValue, nodeStringValue)){
                fieldsJson.put("condition", "*");
            }
            if(Objects.equals(parentNodeThenValue, nodeStringValue)){
                fieldsJson.put("then", "*");
            }
            if(Objects.equals(parentNodeElseValue, nodeStringValue)){
                fieldsJson.put("else", "*");
            }
            return fieldsJson;
        }
        return super.buildCondition(node);
    }

}
