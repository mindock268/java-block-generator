package com.veap.block.stmt;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.ExplicitConstructorInvocationStmt;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.TypeParameter;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.NodeUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class ExplicitConstructorInvocationBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ExplicitConstructorInvocationBlockDef.class);

    public ExplicitConstructorInvocationBlockDef() {
        super();
        super.setType("explicitConstructorInvocationBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("isThis", "thisState")
        );
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(

                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("paramName", false, "param", "*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("typeArguments", false, "arguments", "*"))
        );

        BindUtil.registerBind(ExplicitConstructorInvocationStmt.class.getSimpleName(), ExplicitConstructorInvocationBlockDef.class.getName(), fieldsStream, statementsStream, null);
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
        List<String> nodeAttrListValue1 = NodeUtil.getNodeAttrListValue(parentNode, "typeArguments");
        List<String> nodeAttrListValue = NodeUtil.getNodeAttrListValue(parentNode, "arguments");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (nodeAttrListValue1.contains(nodeStringValue)) {
            fieldsJson.put("arguments", "*");
        }
        if (nodeAttrListValue.contains(nodeStringValue)) {
            fieldsJson.put("param", "*");
        }
        return fieldsJson;
    }

}
