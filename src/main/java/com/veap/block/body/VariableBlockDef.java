package com.veap.block.body;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.type.ArrayType;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.NodeUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.lang.model.type.PrimitiveType;
import java.util.AbstractMap;
import java.util.Objects;
import java.util.stream.Stream;

/**
 类型: AssignExpr with operators like +=, -=, *=, /=
 识别方式: Look for specific AssignExpr.Operator.
 */
public class VariableBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(VariableBlockDef.class);

    public VariableBlockDef() {
        super();
        super.setType("variableBlock");
        this.setRightConnection(null);
        this.addMessage("返回对象 %1", new BlockCom("compoundAssignmentBlock","returnObj"));
    }

    @Override
    public JSONObject buildFields(Node node) {
        if (node instanceof VariableDeclarator) {
            VariableDeclarator variableDeclarator = (VariableDeclarator) node;
            // 添加当前操作运算符到积木的fields中
            JSONObject jsonObject2 = new JSONObject();
            jsonObject2.put("variableName", variableDeclarator.getName().asString());
            return jsonObject2;
        } else {
            return super.buildFields(node);
        }
    }

    /**
     * 处理的java语句：int a = 10；在该语句场景下ExpressionStmt为空容器，需要递归处理下级的VariableDeclarationExpr节点类；
     * 解析结构：
     * ExpressionStmt
     * >>VariableDeclarationExpr
     * >>>>VariableDeclarator
     * >>>>>>PrimitiveType  变量类型，解析为input_statement，支持拖拽填充的积木的类型定义
     * >>>>>>SimpleName  变量名称，解析为input_field，支持输入的积木
     * >>>>>>IntegerLiteraExpr  初始化赋值语句，解析为input_statement，支持右侧赋值的积木类型定义
     * 注册映射为：VariableDeclarator
     *
     */
    @Override
    public void bind(){
        /**
         * 变量名称：name
         */
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("name", "variableName")
        );
        /**
         * 变量类型：type PrimitiveType
         * 赋值语句：initializer IntegerLiteralExpr
         */
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(

                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("variableType", false, "!type","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("variableValue", false, "value","*"))

//                new AbstractMap.SimpleEntry<>(PrimitiveType.class.getSimpleName(), "variableType"),
//                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), "variableType"),
//                new AbstractMap.SimpleEntry<>(ArrayType.class.getSimpleName(), "variableType"),
//
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(ConditionalExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(CastExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(ArrayCreationExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(LongLiteralExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(ArrayInitializerExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(LambdaExpr.class.getSimpleName(), "variableValue"),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), "variableValue")
        );
        JSONObject coditation = new JSONObject();
        coditation.put("operator", "POSTFIX_INCREMENT");

        BindUtil.registerBind(VariableDeclarator.class.getSimpleName(), VariableBlockDef.class.getName(), fieldsStream, statementsStream, coditation);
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
        String parentNodeTypeValue = NodeUtil.getNodeAttrStringValue(parentNode, "type");
        String parentNodeInitValue = NodeUtil.getNodeAttrStringValue(parentNode, "initializer");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(parentNodeTypeValue, nodeStringValue)) {
            fieldsJson.put("!type", "*");
        }
        if (Objects.equals(parentNodeInitValue, nodeStringValue)) {
            fieldsJson.put("value", "*");
        }
        return fieldsJson;
    }
}
