package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.*;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.NodeUtil;
import com.veap.block.utils.ScopeUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
/**
 类型: MethodCallExpr
 识别方式: Look for MethodCallExpr node type.
 */
/**
 类型: MethodCallExpr with nested scopes
 识别方式: Recursively analyze MethodCallExpr.
 */
/**
 * - **描述**：表示方法调用。
 * - **支持嵌套**：方法参数可以是任意表达式。
 */
public class MethodCallExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(MethodCallExprBlockDef.class);

    public final static String testCode = "int result = Math.max(a + b, c - d); // MethodCallExpr 的参数是 BinaryExpr";

    public MethodCallExprBlockDef() {
        super();
        super.setType("methodCallExprBlock");
        this.setRightConnection(null);
        this.addMessage("查询列表 %1", new BlockCom("selectUserListServiceBlock", "sysUser"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("name", "methodName")
        );

        Stream<AbstractMap.SimpleEntry<String, Object>> statementStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("scopeName", false, "scope","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("paramName", false, "param","*"))

//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(ArrayAccessExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(SuperExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(ThisExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(TypeExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(ClassExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(LiteralExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(LongLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(LiteralStringValueExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(ArrayAccessExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(SuperExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(ThisExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(TypeExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(ClassExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(LiteralExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(LongLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(LiteralStringValueExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*")),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), BindUtil.buildCondition("paramName", false, "param","*"))

        );

        BindUtil.registerBind(MethodCallExpr.class.getSimpleName(), MethodCallExprBlockDef.class.getName(), fieldsStream, statementStream, null);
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
        String parentNodeScopeValue = NodeUtil.getNodeAttrStringValue(parentNode, "scope");
//        String parentNodeRightValue = NodeUtil.getNodeAttrStringValue(parentNode, BindUtil.buildCondition("paramName", false, "param","*"));
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(parentNodeScopeValue, nodeStringValue)) {
            fieldsJson.put("scope", "*");
        }else{
            fieldsJson.put("param", "*");
        }
        return fieldsJson;
    }
}
