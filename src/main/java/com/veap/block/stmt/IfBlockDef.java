package com.veap.block.stmt;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.InstanceOfExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.UnaryExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.def.Contents;
import com.veap.block.expr.UnaryExprBlockDef;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.NodeUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;

public class IfBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(UnaryExprBlockDef.class);

    public IfBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("ifBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("ifCondition", false, "condition","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("thenStmt", false, "then","*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("elseStmt", false, "else","*"))
        );
        BindUtil.registerBind(IfStmt.class.getSimpleName(), IfBlockDef.class.getName(), null, statementsStream, null);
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
        String parentNodeConditionValue = NodeUtil.getNodeAttrStringValue(parentNode, "condition");
        String parentNodeThenValue = NodeUtil.getNodeAttrStringValue(parentNode, "thenStmt");
        String parentNodeElseValue = NodeUtil.getNodeAttrStringValue(parentNode, "elseStmt");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(parentNodeConditionValue, nodeStringValue)) {
            fieldsJson.put("condition", "*");
        }
        if (Objects.equals(parentNodeThenValue, nodeStringValue)) {
            fieldsJson.put("then", "*");
        }
        if (Objects.equals(parentNodeElseValue, nodeStringValue)) {
            fieldsJson.put("else", "*");
        }
        return fieldsJson;
    }

    @Override
    public JSONObject updateExtra(Node node, JSONObject blockCodeJson) {
        if(node instanceof IfStmt){
            if(!(node.getParentNode().isPresent() && node.getParentNode().get() instanceof IfStmt)){
                JSONObject topBlock = new JSONObject();
                contactChild(topBlock, 0, blockCodeJson);
                int Index = topBlock.size() / 2;
                JSONObject extraState = new JSONObject();
                extraState.put("elseifCount", Index);
                extraState.put("hasElse", (topBlock.containsKey("elseStmt") && (topBlock.get("elseStmt") != null)));
                blockCodeJson.getJSONObject(Contents.BLOCKLY_BLOCK).put("extraState", extraState);
                for (String next : topBlock.keySet()) {
                    JSONObject inputs = blockCodeJson.getJSONObject(Contents.BLOCKLY_BLOCK).getJSONObject(Contents.BLOCKLY_INPUTS);
                    inputs.put(next, topBlock.getJSONObject(next));
                }
            }
        }
        return blockCodeJson;
    }

    /**
     * ifCondition
     * thenStmt
     * elseifCondition0
     * elseifStmt0
     * elseifCondition1
     * elseifStmt1
     * elseStmt
     *
     * @param topBlock
     * @param block
     * @return
     */
    private void contactChild(JSONObject topBlock, Integer index, JSONObject block){
        JSONObject inputsBlock = block.getJSONObject(Contents.BLOCKLY_BLOCK).getJSONObject(Contents.BLOCKLY_INPUTS);
        if(inputsBlock.containsKey("elseStmt")){
            JSONObject childBlock = inputsBlock.getJSONObject("elseStmt");
            JSONObject childInputs = childBlock.getJSONObject(Contents.BLOCKLY_BLOCK).getJSONObject(Contents.BLOCKLY_INPUTS);
            if(Objects.equals("ifBlock", childBlock.getJSONObject(Contents.BLOCKLY_BLOCK).getString(Contents.BLOCKLY_TYPE))){
                topBlock.put("elseifCondition"+index, childInputs.getJSONObject("ifCondition"));
                index ++;
                if(isHasChild(childBlock)){
                    contactChild(topBlock, index, childBlock);
                }
                JSONObject thenStmt = childInputs.getJSONObject("thenStmt");
                if(null != thenStmt){
                    if(isHasChild(childBlock)){
                        childInputs.remove("elseStmt");
                    }
                    topBlock.put("elseifStmt"+(index-1), thenStmt);
                }else{
                    topBlock.put("elseifStmt"+(index-1), thenStmt);
                }
            }
            if(isHasElse(childBlock)){
                topBlock.put("elseStmt", inputsBlock.getJSONObject("elseStmt"));
            }else{
                if(!(topBlock.containsKey("elseStmt") && null != topBlock.get("elseStmt"))){
                    topBlock.put("elseStmt", null);
                }
            }
        }else{
            if(isHasElse(inputsBlock)){
                topBlock.put("elseStmt", inputsBlock.getJSONObject("thenStmt").getJSONObject(Contents.BLOCKLY_BLOCK));
            }
        }
    }



    /**
     * 判断当前级别ifblock是否还有下级
     * @param block
     * @return
     */
    private static Boolean isHasChild(JSONObject block){
        //block>inputs>ifCondition
        if(!block.isEmpty() && block.containsKey(Contents.BLOCKLY_BLOCK)){
            JSONObject blockObj = block.getJSONObject(Contents.BLOCKLY_BLOCK);
            if(Objects.equals("ifBlock", blockObj.getString(Contents.BLOCKLY_TYPE))){
                return true;
            }
        }
        return false;
    }

    /**
     * 判断当前级别ifblock是否有else
     * @param block
     * @return
     */
    private static Boolean isHasElse(JSONObject block){
        //thenStmt>block>next
        if(!block.isEmpty() && block.containsKey(Contents.BLOCKLY_BLOCK)){
            JSONObject blockObj = block.getJSONObject(Contents.BLOCKLY_BLOCK);
            if(!Objects.equals("ifBlock", blockObj.getString(Contents.BLOCKLY_TYPE))){
                return true;
            }
        }
        return false;
    }
}
