package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.NodeUtil;
import com.veap.block.utils.TypeArgumentUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * - **描述**：表示对象创建。
 * - **支持嵌套**：构造函数参数可以是任意表达式。
 */
public class ObjectCreationExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ObjectCreationExprBlockDef.class);

    public final static String testCode = "Example obj = new Example(a + b, c - d); // ObjectCreationExpr 的参数是 BinaryExpr";

    public ObjectCreationExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("objectCreationExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("scopeName", false, "scope", "*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("typeArguments", false, "typeArgument", "*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("typeName", false, "!type", "*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("paramName", false, "param", "*")),
                new AbstractMap.SimpleEntry<>(MethodDeclaration.class.getSimpleName(), "blockStmt")

//                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope","*")),
//                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("typeArguments", false, "typeArgument","*")),
//                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("typeName", false, "!type","*")),
//                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(StringLiteralExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(CharLiteralExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(DoubleLiteralExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(IntegerLiteralExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(NullLiteralExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(SuperExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(ThisExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(ClassExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(FieldAccessExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(TypeExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(ObjectCreationExpr.class.getSimpleName(), "paramName"),
//                new AbstractMap.SimpleEntry<>(MethodDeclaration.class.getSimpleName(), "blockStmt")
        );
        BindUtil.registerBind(ObjectCreationExpr.class.getSimpleName(), ObjectCreationExprBlockDef.class.getName(), null, statementStream, null);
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
        String parentNodeScopeValue = NodeUtil.getNodeAttrStringValue(parentNode, "scope");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(parentNodeTypeValue, nodeStringValue)) {
            fieldsJson.put("!type", "*");
        }
        if (Objects.equals(parentNodeScopeValue, nodeStringValue)) {
            fieldsJson.put("scope", "*");
        }
        List<String> typeArgumentsListValue = NodeUtil.getNodeAttrListValue(parentNode, "typeArguments");
        if(typeArgumentsListValue.contains(nodeStringValue)){
            fieldsJson.put("typeArgument", "*");
        }
        List<String> argumentsListValue = NodeUtil.getNodeAttrListValue(parentNode, "arguments");
        if(argumentsListValue.contains(nodeStringValue)){
            fieldsJson.put("param", "*");
        }
        return fieldsJson;
//        //针对ClassOrInterfaceType下包含多个ClassOrInterfaceType情况进行扩展条件处理
//        if (node instanceof ClassOrInterfaceType && parentNode instanceof ObjectCreationExpr) {
//            try{
//                ClassOrInterfaceType classOrInterfaceType = (ClassOrInterfaceType) node;
//                // 添加当前操作运算符到积木的fields中
//                JSONObject fieldsJson = new JSONObject();
//                /**
//                 * 添加当前节点的类型到动态构建的匹配条件中
//                 */
//                {
//                    String type = node.getClass().getSimpleName();
//                    if(StringUtils.isNotEmpty(type)){
//                        fieldsJson.put("type", type);
//                    }
//                }
//                //根据上级act节点中scope属性值比对判断，当前子ClassOrInterfaceType属于scope，构建将当前节点添加到积木scopeName参数中的判定条件
//                Object scope = ScopeUtil.getScopeValue((ObjectCreationExpr) parentNode);
//                if(scope instanceof String){
//                    if(scope.toString().equals(classOrInterfaceType.getName().asString())){
//                        fieldsJson.put("scope", "*");
//                    }
//                }
//                ClassOrInterfaceType type = ((ObjectCreationExpr) parentNode).getType();
//                if(type.getName().asString().equals(classOrInterfaceType.getName().asString())){
//                    fieldsJson.put("!type", "*");
//                }
//
//
//                //根据上级act节点中typeArguments属性值比对判断，当前子ClassOrInterfaceType属于typeArgument，构建将当前节点添加到积木typeArgument参数中的判定条件
//                Object typeArgumentValues = TypeArgumentUtil.getTypeArgumentValue((ObjectCreationExpr) parentNode);
//                if(typeArgumentValues instanceof Object[]){
//                    Object[] typeArgumentValuesData = (Object[]) typeArgumentValues;
//                    for(int i = 0 ; i < typeArgumentValuesData.length ; i ++){
//                        String typeArgumentValue = typeArgumentValuesData[i].toString();
//                        if(StringUtils.isNotEmpty(typeArgumentValue) && typeArgumentValue.equals(classOrInterfaceType.getName().asString())){
//                            fieldsJson.put("typeArgument", "*");
//                        }
//                    }
//                }
//                return fieldsJson;
//            }catch (Exception e){
//                log.error("构建javaparser的act节点解析同类型节点需要的条件异常", e);
//            }
//        }
//        return super.buildCondition(node);
    }
}
