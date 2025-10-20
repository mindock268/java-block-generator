package com.veap.block.def;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.Node;
import com.veap.block.bind.ActIngore;
import com.veap.block.bind.ActParserBind;
import com.veap.block.bind.BindUtil;
import com.veap.block.build.*;
import com.veap.block.build.BlockField;
import com.veap.block.create.BlocklyMessage;
import com.veap.block.create.ConnectionConstraint;
import com.veap.block.db.CollectionData;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.JSONMergeUtil;
import com.veap.block.utils.NodeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public abstract class BlockNode implements BlockUI, BlockGenerator, ActParserBind, BlockApp, BlockField, BlockStatement, BlockExtra, CollectionData, NodeMatchCondition, ActIngore {

    private static final Logger log = LoggerFactory.getLogger(BlockNode.class);

    /**
     * act节点类映射block积木注册配置
     * ClassOrInterfaceDeclaration映射ClassOrInterfaceBlockDef
     */
//    public final static Map<String, JSONObject> bindMap = new HashMap<>();

    /**
     * 当前act节点属性映射block积木
     * name映射 fields，className
     * annotations映射input_statement，annotations
     */
    public Map<String, String[]> attMap = new HashMap<>();

    private String type;

    private String group;

    private Boolean inputsInline;

    private JSONObject appJson;

    private String blockJsonCode;

    private List<BlocklyMessage> blocklyMessages;

    private ConnectionConstraint topConnection;
    private ConnectionConstraint bottomConnection;
    private ConnectionConstraint leftConnection;
    private ConnectionConstraint rightConnection;

    private String output;


    public BlockNode() {
        this.appJson = new JSONObject();
        this.appJson.put(Contents.BLOCKLY_BLOCKS, new JSONObject());
        this.appJson.getJSONObject(Contents.BLOCKLY_BLOCKS).put(Contents.BLOCKLY_BLOCKS, new JSONArray());
    }

    @Override
    public JSONObject createUI(Node node, BlockNode blockNode) {
        JSONObject blockDataJson = new JSONObject();
        blockDataJson.put(Contents.BLOCKLY_ID, String.valueOf(IdGenerator.getUiid()));
        blockDataJson.put(Contents.BLOCKLY_TYPE, blockNode.getType());
        //获取当前积木的fields属性
        JSONObject blockNodeFields = blockNode.buildFields(node);
        if (!blockNodeFields.isEmpty()) {
            //将fields下的extraState移动到积木目录下
            blockDataJson.put(Contents.BLOCKLY_FIELDS, blockNodeFields);
            if (blockNodeFields.containsKey(Contents.BLOCKLY_EXTRASTATE)) {
                blockDataJson.put(Contents.BLOCKLY_EXTRASTATE, blockNodeFields.get(Contents.BLOCKLY_EXTRASTATE));
                blockNodeFields.remove(Contents.BLOCKLY_EXTRASTATE);
            }
        }
        //获取当前积木的statement子积木
        JSONObject blockNodestatements = blockNode.buildStatements(node);
        if (!blockNodestatements.isEmpty())
            blockDataJson.put(Contents.BLOCKLY_INPUTS, blockNodestatements);
        //初始化默认的extraState参数为false
        JSONObject extraJson = new JSONObject();
        JSONArray statements = BindUtil.findStatement(node.getClass().getSimpleName());
        ListIterator<Object> statementListIterator = statements.listIterator();
        while (statementListIterator.hasNext()) {
            JSONObject next = (JSONObject) statementListIterator.next();
            Iterator<String> iterator = next.keySet().iterator();
            while (iterator.hasNext()) {
                String statementKey = iterator.next();
                Object jsonObject = next.get(statementKey);
                if (jsonObject instanceof String) {
                    continue;
                }
                Boolean extraState = ((JSONObject) jsonObject).getBoolean(Contents.BLOCKLY_EXTRASTATE);
                if (extraState) {
                    extraJson.put(((JSONObject) jsonObject).getString(Contents.BLOCKLY_TYPE), false);
                }
            }
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(Contents.BLOCKLY_EXTRASTATE, extraJson);
        blockDataJson = JSONMergeUtil.merge(jsonObject, blockDataJson);

        JSONObject blockJson = new JSONObject();
        blockJson.put(Contents.BLOCKLY_BLOCK, blockDataJson);
        return blockJson;
    }

    public void addMessage(String message, BlockCom... args) {
        if (null == blocklyMessages) {
            blocklyMessages = new ArrayList<>();
        }
        List<BlockCom> argsTemp = new ArrayList<>();
        for (BlockCom t : args) {
            argsTemp.add(t);
        }
        blocklyMessages.add(new BlocklyMessage(message, argsTemp, blocklyMessages.size()));
    }

    @Override
    public String generator() {
        return null;
    }

    @Override
    public Boolean ingore(String model, Node node, Node child) {
        return false;
    }

    @Override
    public JSONObject addBlock(JSONObject block) {
        JSONArray jsonArray = this.appJson.getJSONObject(Contents.BLOCKLY_BLOCKS).getJSONArray(Contents.BLOCKLY_BLOCKS);
        jsonArray.add(block);
        return this.appJson;
    }

    public String createAppUI() {
        return this.appJson.toJSONString();
    }

    @Override
    public void bind() {
    }

    /**
     * 默认返回当前节点的类名称
     *
     * @param node
     * @return
     */
    @Override
    public Object buildCondition(Node node) {
        if (null == node) {
            return null;
        }
        return node.getClass().getSimpleName();
    }

    /**
     * 创建积木的fields属性
     *
     * @param node
     * @return
     */
    @Override
    public JSONObject buildFields(Node node) {
        String nodeClassName = node.getClass().getSimpleName();
        JSONObject fieldsJson = new JSONObject();
        /**
         * 查询当前节点配置的属性组数据
         */
        JSONArray fieldConfigs = BindUtil.findFields(nodeClassName);

        for (int i = 0; i < fieldConfigs.size(); i++) {
            /**
             * 依次遍历当前节点配置的属性
             */
            JSONObject fieldConfig = fieldConfigs.getJSONObject(i);

            for (String nodeAttrKey : fieldConfig.keySet()) {
                Object fieldConfigObj = fieldConfig.get(nodeAttrKey);
                /**
                 * 仅配置映射的blockly积木参数名称
                 */
                if (fieldConfigObj instanceof String) {
                    /**
                     * 构建积木属性数据，配置的映射规则仅配置了对应积木的属性名称时的处理模式
                     * blockFieldName为配置的积木属性名称
                     */
                    fieldsJson = buildSingleField(node, fieldConfig, nodeAttrKey, nodeClassName, fieldsJson);
                } else {
                    /**
                     * 构建积木属性数据，配置的映射规则配置为了json格式时的处理模式
                     * fieldConfigJsonObj：解析出来的节点配置信息
                     * type=积木的属性名称
                     * extraState为该参数是否为积木的异形参数
                     */
                    fieldsJson = buildMultiField(node, fieldConfig, nodeAttrKey, nodeClassName, fieldsJson);
                }
            }
        }
        return fieldsJson;
    }

    /**
     * 构建积木属性数据，配置的映射规则仅配置了对应积木的属性名称时的处理模式
     * blockFieldName为配置的积木属性名称
     *
     * @param node 当前处理的节点
     * @param fieldConfig 当前处理节点配置的属性映射配置
     * @param nodeAttrKey 当前处理的属性名称
     * @param nodeClassName 当前处理的ACT节点类名称
     * @param fieldsJson 当前处理节点已处理的field参数对象
     */
    private JSONObject buildSingleField(Node node, JSONObject fieldConfig, String nodeAttrKey, String nodeClassName, JSONObject fieldsJson){
        JSONObject fieldsJson2 = new JSONObject();
        String blockFieldName = fieldConfig.getString(nodeAttrKey);
        /**
         * ！！！动态从当前节点中获取到配置属性的值
         * todo 此处兼容性需要不断完善升级，最好通过在提供一个扩展接口获取对应的值；此处值还需要考虑单一值或数组值的情况；
         */
        Object blockFieldValue = NodeUtil.getNodeAttrObj(node, nodeAttrKey);

        if (blockFieldValue == null) {
            log.error(String.format("处理节点属性，节点类型[{}]参数类型【{}】获取异常", nodeClassName, blockFieldName));
            return fieldsJson;
        }
        fieldsJson2.put(blockFieldName, NodeUtil.getNodeValue(blockFieldValue));
        return JSONMergeUtil.merge(fieldsJson, fieldsJson2);
    }

    /**
     * 构建积木属性数据，配置的映射规则配置为了json格式时的处理模式
     * fieldConfigJsonObj：解析出来的节点配置信息
     * type=积木的属性名称
     * extraState为该参数是否为积木的异形参数
     *
     * @param node
     * @param fieldConfig
     * @param nodeAttrKey
     * @param nodeClassName
     * @param fieldsJson
     */
    private JSONObject buildMultiField(Node node, JSONObject fieldConfig, String nodeAttrKey, String nodeClassName, JSONObject fieldsJson){
        JSONObject fieldsJson2 = new JSONObject();
        JSONObject fields = new JSONObject();
        JSONObject fieldConfigJsonObj = fieldConfig.getJSONObject(nodeAttrKey);
        String blockFieldName = fieldConfigJsonObj.getString(Contents.BLOCKLY_TYPE);
        Object blockFieldValue = NodeUtil.getNodeAttrObj(node, nodeAttrKey);
        /**
         * 存在的模式汇总：
         * 1，动态增减单一参数模式，举例：修饰符；数组+数组长度统计；
         * 2，动态显示或隐藏单一参数模式，举例：switchCaseblock的执行语句或语句块切换；单一控制参数真假值切换；
         * 3，
         */
        List<String> modifiersJsonArray = new ArrayList<>();
        int modifierCount = 0;
        // 将修饰符数量和修饰符列表加入 extraState
        JSONObject extraState = new JSONObject();
        if (blockFieldValue instanceof EnumSet) {
            EnumSet<?> enumSet = (EnumSet<?>) blockFieldValue;

            if (!enumSet.isEmpty() && enumSet.iterator().next() instanceof Modifier) {
                EnumSet<Modifier> regularEnumSet = (EnumSet<Modifier>) enumSet;
                Iterator<Modifier> iterator = regularEnumSet.iterator();

                while (iterator.hasNext()) {
                    String fieldObjValue = iterator.next().name();
                    modifiersJsonArray.add(fieldObjValue.toLowerCase());
                    fieldsJson2.put(blockFieldName+modifierCount, fieldObjValue.toLowerCase());
                    modifierCount++;
                }
            }
            extraState.put("modifiersCount", modifierCount);
            extraState.put("modifiersValues", modifiersJsonArray.toArray());
//            if(modifierCount == 0){
//                fields.put("modifiers0", "");
//                fieldsJson = JSONMergeUtil.merge(fieldsJson, fields);
//            }
        } else if (blockFieldValue instanceof Boolean) {
            extraState.put(blockFieldName, blockFieldValue);
        } else {
            log.error(String.format("处理节点属性，节点类型[{}]参数类型【{}】未支持", nodeClassName, blockFieldName));
        }
        fieldsJson2.put(Contents.BLOCKLY_EXTRASTATE, extraState);
        return JSONMergeUtil.merge(fieldsJson, fieldsJson2);
    }

    /**
     * 创建积木的statement子积木
     *
     * @param node
     * @return
     */
    @Override
    public JSONObject buildStatements(Node node) {
        return new JSONObject();
    }

    @Override
    public JSONObject initExtra(String nodeClassName, Object paramConditionData, JSONObject blockTypeJsonBlank, String childBlockKey) {
        Boolean blockExtra = BindUtil.findBlockExtraBindParamName(nodeClassName, paramConditionData);
        if (blockExtra) {
            if (blockTypeJsonBlank.containsKey(Contents.BLOCKLY_EXTRASTATE)) {
                blockTypeJsonBlank.getJSONObject(Contents.BLOCKLY_EXTRASTATE).put(childBlockKey, childBlockKey != null);
            } else {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(childBlockKey, childBlockKey != null);
                blockTypeJsonBlank.put(Contents.BLOCKLY_EXTRASTATE, jsonObject);
            }
        }
        return blockTypeJsonBlank;
    }
    /**
     * 处理积木的异形扩展
     * @param node
     * @return
     */
    @Override
    public JSONObject updateExtra(Node node, JSONObject blockCodeJson) {
        return blockCodeJson;
    }


    @Override
    public JSONObject collection(Node node) {
        return new JSONObject();
    }

    public void addAttForType(String type, String[] att) {
        attMap.put(type, att);
    }

    public String[] findAttByType(String type) {
        return attMap.get(type);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public List<BlocklyMessage> getBlocklyMessages() {
        return blocklyMessages;
    }

    public String getBlockJsonCode() {
        return blockJsonCode;
    }

    public void setBlockJsonCode(String blockJsonCode) {
        this.blockJsonCode = blockJsonCode;
    }

    public void setBlocklyMessages(List<BlocklyMessage> blocklyMessages) {
        this.blocklyMessages = blocklyMessages;
    }

    public ConnectionConstraint getTopConnection() {
        return topConnection;
    }

    public void setTopConnection(ConnectionConstraint topConnection) {
        this.topConnection = topConnection;
    }

    public ConnectionConstraint getBottomConnection() {
        return bottomConnection;
    }

    public void setBottomConnection(ConnectionConstraint bottomConnection) {
        this.bottomConnection = bottomConnection;
    }

    public ConnectionConstraint getLeftConnection() {
        return leftConnection;
    }

    public void setLeftConnection(ConnectionConstraint leftConnection) {
        this.leftConnection = leftConnection;
    }

    public ConnectionConstraint getRightConnection() {
        return rightConnection;
    }

    public void setRightConnection(ConnectionConstraint rightConnection) {
        this.rightConnection = rightConnection;
    }

    public Boolean getInputsInline() {
        return inputsInline;
    }

    public void setInputsInline(Boolean inputsInline) {
        this.inputsInline = inputsInline;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }
}
