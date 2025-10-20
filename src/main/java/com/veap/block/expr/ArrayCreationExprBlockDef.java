package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.ArrayCreationLevel;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.expr.ArrayCreationExpr;
import com.github.javaparser.ast.expr.ArrayInitializerExpr;
import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.def.Contents;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.JSONMergeUtil;
import com.veap.block.utils.NodeUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.lang.model.type.PrimitiveType;
import java.util.AbstractMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class ArrayCreationExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ArrayCreationExprBlockDef.class);

    public ArrayCreationExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("arrayCreationExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    /**
     * todo 次积木未开发完成
     * @param node
     * @return
     */
    @Override
    public JSONObject buildFields(Node node) {
        JSONObject blockNodeFields = super.buildFields(node);
        ArrayCreationExpr arrayCreationExpr = (ArrayCreationExpr) node;
        for (ArrayCreationLevel next : arrayCreationExpr.getLevels()) {
            if (next.getDimension().isPresent()) {
                blockNodeFields.put("levels", next.getDimension().get().toString());
            }
        }
        return blockNodeFields;
    }
    /**
     * todo 待开发
     * int[] arr = new int[5];
     */
    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("arrType", false, "arrType", "*")),
                new AbstractMap.SimpleEntry<>(ArrayInitializerExpr.class.getSimpleName(), "initStmt"));

//        ArrayCreationLevel

        BindUtil.registerBind(ArrayCreationExpr.class.getSimpleName(), ArrayCreationExprBlockDef.class.getName(), null, statementsStream, null);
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
        String arrType = NodeUtil.getNodeAttrStringValue(parentNode, "elementType");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(arrType, nodeStringValue)) {
            fieldsJson.put("arrType", "*");
        }
        return fieldsJson;
    }


}
