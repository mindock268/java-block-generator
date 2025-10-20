package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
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
 * - **描述**：表示类型转换。
 * - **支持嵌套**：目标对象可以是任意表达式。
 */
public class CastExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(CastExprBlockDef.class);

    public final static String testCode = "double result = (double) (a + b); // CastExpr 的目标是 BinaryExpr";

    public CastExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("castExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    /**
     * double d = (double)local;
     */
    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("castType", false, "castType","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("castValue", false, "castValue","*"))
        );

        BindUtil.registerBind(CastExpr.class.getSimpleName(), CastExprBlockDef.class.getName(), null, statementsStream, null);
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
        String parentNodeExpressionValue = NodeUtil.getNodeAttrStringValue(parentNode, "expression");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(parentNodeTypeValue, nodeStringValue)) {
            fieldsJson.put("castType", "*");
        }
        if (Objects.equals(parentNodeExpressionValue, nodeStringValue)) {
            fieldsJson.put("castValue", "*");
        }
        return fieldsJson;
    }

}
