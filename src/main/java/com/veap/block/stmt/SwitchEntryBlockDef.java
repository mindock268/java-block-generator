package com.veap.block.stmt;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.BreakStmt;
import com.github.javaparser.ast.stmt.SwitchEntryStmt;
import com.github.javaparser.ast.stmt.SwitchStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.expr.UnaryExprBlockDef;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.NodeUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class SwitchEntryBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(SwitchEntryBlockDef.class);

    public SwitchEntryBlockDef() {
        super();
        super.setType("switchCaseBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
    }


    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("switchValue", false, "value","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("switchStmt", true, "switchStmt","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("blockStmt", true, "blockStmt","*")));
        BindUtil.registerBind(SwitchEntryStmt.class.getSimpleName(), SwitchEntryBlockDef.class.getName(), null, statementsStream, null);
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
        String parentNodeLabelValue = NodeUtil.getNodeAttrStringValue(parentNode, "label");
        List<String> nodeAttrListValue = NodeUtil.getNodeAttrListValue(parentNode, "statements");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(parentNodeLabelValue, nodeStringValue)) {
            fieldsJson.put("value", "*");
        }
        if (nodeAttrListValue.contains(nodeStringValue)) {
            if(Objects.equals("BlockStmt", node.getClass().getSimpleName())){
                fieldsJson.put("blockStmt", "*");
            }else{
                fieldsJson.put("switchStmt", "*");
            }
        }
        return fieldsJson;
    }
}
