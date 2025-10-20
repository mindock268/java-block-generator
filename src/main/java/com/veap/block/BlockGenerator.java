package com.veap.block;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.def.Contents;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/**
 * 通用情况：
 * 用户动作：添加调用服务积木》下拉搜索选择服务对象》下拉选择服务方法；
 * 【后台动作】：自动刷新积木列表，将当前新增的服务积木相关积木显示到前端，供用户快速选择使用；
 * 用户动作：上下文选择作为调用参数传递的对象或变量；
 * 用户动作：【刷新源码】系统自动完成import依赖引入，系统自动完成@Automated服务引入》生成对应执行代码；
 * <p>
 * 上下文情况：上下文生成快捷积木，原则上属于只读状态，原始解析还是要指向通用积木上；
 * 1，获取上下文服务调用对象列表（主要指service服务对象）；
 * 2，获取上下文变量列表（包括基本类型变量+自定义类型对象）；
 * <p>
 * <p>
 * <p>
 * <p>
 * 难点1：找到ACT节点对应的正确积木；
 * <p>
 * 函数解析情形：
 * 1，调用执行服务的对象，固定值情形（属性硬编码，动态生成积木，解析到通用积木上去）；
 * 2，调用执行服务的对象，为参数情形（可以考虑支持，调用服务得对象，也是一个变量）；
 * 3，调用执行服务的对象，为下拉情形（得由上下文动态构建下拉供选择）；
 * <p>
 * <p>
 * 难点2：解析积木message中参数；
 * <p>
 * 难点3：
 * <p>
 * 1，解析类为json，并存入数据表中；
 * 2，解析函数为API，并存入数据表中；
 * 3，解析函数详情，并存入数据表中；
 */
public class BlockGenerator {
    private static final Logger log = LoggerFactory.getLogger(BlockGenerator.class);


    /**
     * 解析当前源码中的类信息
     *
     * @param file
     * @return
     */
    public static List<JSONObject> parserClassBlock(File file) throws Exception {
        BindUtil.initBinds();
        List<JSONObject> classList = new ArrayList<>();
        CompilationUnit compilationUnit = JavaParser.parse(file);
        List<Node> childNodes = compilationUnit.getChildNodes();
        for (Node node : childNodes) {
            if (node instanceof ClassOrInterfaceDeclaration) {
                JSONObject jsonObject = parserClassToBlock(Contents.MODEL_NULL, node);
                classList.add(jsonObject);
                System.out.println("当前解析类的block源码：\r\n" + sortJSONObject(jsonObject).toJSONString());
            }
        }
        return classList;
    }

    /**
     * 解析当前源码中的类信息
     *
     * @param code
     * @return
     */
    public static List<JSONObject> parserClassBlock(String code) throws Exception {
        BindUtil.initBinds();
        List<JSONObject> classList = new ArrayList<>();
        CompilationUnit compilationUnit = JavaParser.parse(code);
        List<Node> childNodes = compilationUnit.getChildNodes();
        for (Node node : childNodes) {
            if (node instanceof ClassOrInterfaceDeclaration) {
                JSONObject jsonObject = parserClassToBlock(Contents.MODEL_CLASS, node);
                classList.add(jsonObject);
                System.out.println("当前解析类的block源码：\r\n" + sortJSONObject(jsonObject).toJSONString());
            }
        }
        return classList;
    }


    /**
     * 获取package积木列表
     *
     * @param code
     * @return
     * @throws Exception
     */
    public static List<JSONObject> parserPackageBlock(String code) throws Exception {
        BindUtil.initBinds();
        List<JSONObject> packageList = new ArrayList<>();
        CompilationUnit compilationUnit = JavaParser.parse(code);
        List<Node> childNodes = compilationUnit.getChildNodes();
        for (Node node : childNodes) {
            if (node instanceof PackageDeclaration) {
                JSONObject jsonObject = parserClassToBlock(Contents.MODEL_CLASS, node);
                packageList.add(jsonObject);
                log.info(String.format("当前解析package的block源码：{}\r\n", sortJSONObject(jsonObject).toJSONString()));
            }
        }
        return packageList;
    }

    /**
     * 获取源码中所有import导入积木列表
     *
     * @param code
     * @return
     * @throws Exception
     */
    public static List<JSONObject> parserImportBlock(String code) throws Exception {
        BindUtil.initBinds();
        List<JSONObject> importList = new ArrayList<>();
        CompilationUnit compilationUnit = JavaParser.parse(code);
        List<Node> childNodes = compilationUnit.getChildNodes();
        for (Node node : childNodes) {
            if (node instanceof ImportDeclaration) {
                JSONObject jsonObject = parserClassToBlock(Contents.MODEL_CLASS, node);
                importList.add(jsonObject);
                log.info(String.format("当前解析Import的block数据源码：{}\r\n", sortJSONObject(jsonObject).toJSONString()));
            }
        }
        return importList;
    }

    /**
     * 获取源码中所有import导入积木列表
     *
     * @param code
     * @return
     * @throws Exception
     */
    public static JSONObject parserImportList(String code) throws Exception {
        BindUtil.initBinds();
        JSONObject importList = new JSONObject();
        CompilationUnit compilationUnit = JavaParser.parse(code);
        List<Node> childNodes = compilationUnit.getChildNodes();
        for (Node node : childNodes) {
            if (node instanceof ImportDeclaration) {
                ImportDeclaration importDeclaration = (ImportDeclaration) node;
                String string = importDeclaration.getName().asString();
                importList.put(string.substring(string.lastIndexOf(".") + 1, string.length()), string);
            }
        }
        log.info(String.format("当前解析Import的列表数据源码：{}\r\n", importList.toJSONString()));
        return importList;
    }

    /**
     * 解析当前源码中的函数信息
     *
     * @param code
     */
    public static List<JSONObject> parserMethodBlock(String code) throws Exception {
        List<JSONObject> classList = new ArrayList<>();
        CompilationUnit compilationUnit = JavaParser.parse(code);
        List<Node> childNodes = compilationUnit.getChildNodes();
        for (Node node : childNodes) {
            if (node instanceof ClassOrInterfaceDeclaration) {
                List<Node> childNodes1 = node.getChildNodes();
                for (Node node2 : childNodes1) {
                    if (node2 instanceof MethodDeclaration) {
                        JSONObject jsonObject = parserClassToBlock(Contents.MODEL_METHOD, node2);
                        classList.add(jsonObject);
                        System.out.println("当前解析函数的block源码：\r\n" + sortJSONObject(jsonObject).toJSONString());
                    }
                }
            }
        }
        return classList;
    }

    /**
     * 解析当前源码中的
     *
     * @param code
     */
    public static List<JSONObject> parserCodeBlock(String code) {
        return null;
    }

    public static String parserFileToBlock(String model, String filePath) throws Exception {
        String code = new String(Files.readAllBytes(new File(filePath).toPath()), StandardCharsets.UTF_8);
        List<JSONObject> jsonObjects = BlockGenerator.parserCodeToBlock(model, code);
        for (JSONObject jsonObject : jsonObjects) {
            /**
             * "type": "methodBlock",
             * inputs  blockStmt
             *
             "extraState": {
             "hasBlockStmt": true,
             "modifiersCount": 1,
             "modifiersValues": ["public"],
             "annotations": "true"
             },
             */
            removeMethodContent(jsonObject);
            log.debug("当前解析类的block源码：\r\n" + jsonObject.getJSONObject("programJson").toJSONString());
            JSONObject codeJsonObject = jsonObject.getJSONObject("programJson");
            return JSONObject.toJSONString(codeJsonObject);
        }
        return null;
    }

    private static void removeMethodContent(JSONObject jsonObject){
        if(null == jsonObject || jsonObject.isEmpty()){
            return;
        }
        if(jsonObject.containsKey(Contents.BLOCKLY_TYPE) && Objects.equals("methodBlock", jsonObject.getString(Contents.BLOCKLY_TYPE))){
            if(jsonObject.containsKey(Contents.BLOCKLY_INPUTS)){
                jsonObject.getJSONObject(Contents.BLOCKLY_INPUTS).remove("blockStmt");
            }
            if(jsonObject.containsKey(Contents.BLOCKLY_EXTRASTATE)){
                JSONObject jsonObject1 = jsonObject.getJSONObject(Contents.BLOCKLY_EXTRASTATE);
                jsonObject1.put("hasBlockStmt", false);
                jsonObject.put(Contents.BLOCKLY_EXTRASTATE, jsonObject1);
            }
        }
        for (String jsonKey : jsonObject.keySet()) {
            if(jsonObject.get(jsonKey) instanceof JSONObject){
                JSONObject childJson = jsonObject.getJSONObject(jsonKey);
                removeMethodContent(childJson);
            }else if(jsonObject.get(jsonKey) instanceof JSONArray){
                JSONArray jsonArray = jsonObject.getJSONArray(jsonKey);
                for (Object item: jsonArray) {
                    if(item instanceof JSONObject){
                        removeMethodContent((JSONObject) item);
                    }
                }
            }
        }
    }

    /**
     * 解析类文件源码中的类信息
     *
     * @param code
     * @throws Exception
     */
    public static List<JSONObject> parserCodeToBlock(String model, String code) throws Exception {
        BindUtil.initBinds();
        List<JSONObject> jsonObjectList = new ArrayList<>();
        CompilationUnit compilationUnit = JavaParser.parse(code);
        List<Node> childNodes = compilationUnit.getChildNodes();
        for (Node node : childNodes) {
            if (node instanceof ClassOrInterfaceDeclaration) {
                if (Contents.MODEL_CLASS.equals(model) || StringUtils.isEmpty(model)) {
                    JSONObject jsonObject = parserClassToBlock(model, node);
                    log.debug("当前解析类的json数据：\r\n" + sortJSONObject(jsonObject).toJSONString());
                    log.debug("当前解析类的block源码：\r\n" + jsonObject.getJSONObject("programJson").toJSONString());
                    jsonObjectList.add(jsonObject);
                } else if (Contents.MODEL_METHOD.equals(model)) {
                    List<Node> childNodes1 = node.getChildNodes();
                    for (Node node2 : childNodes1) {
                        if (node2 instanceof MethodDeclaration) {
                            JSONObject jsonObject = parserClassToBlock(model, node2);
                            jsonObjectList.add(jsonObject);
                            log.debug("当前解析函数的block源码：\r\n" + sortJSONObject(jsonObject).toJSONString());
                        }
                    }
                } else {

                }
            }
        }
        return jsonObjectList;
    }

    /**
     * 递归原则：
     * 1，未找到，忽略当前节点的处理，但不影响继续往下递归调用；
     * 2，先获取到act节点的全部属性数据、获取到对应的block实例类；
     * 3，完成
     * <p>
     * 1，如果当前节点为虚拟节点，未映射积木（blockClassName、blockNode、blockJson为空，），递归处理当前节点的子节点，
     * a，如果子节点不存在，直接返回空上上级；
     * b，如子节点返回积木json，封装为积木的input参数后返回到上一级，需要完成next级联封装；
     * <p>
     * 2，如果当前节点为积木节点（blockClassName不为空），则创建积木，并返回当前积木的json，如果存在子节点，则递归处理；
     * a，如果子节点不存在，直接返回当前积木的json到上级；
     * b，如果子节点返回积木json，封装为积木的input参数后返回到上一级，需要完成next级联封装；
     * <p>
     * 3，如果当前节点有多个子节点，依次对子节点遍历，子节点合并原则：
     * a，如果只有一个子节点，直接封装子节点的积木json到inputs中；
     * b，如果存在多个子节点，逐步添加子节点到当前子节点最后一个子节点的next中；
     */
    private static JSONObject parserClassToBlock(String model, Node node) throws Exception {
        String nodeClassName = node.getClass().getSimpleName();
        String blockClassName = BindUtil.findBlockClass(nodeClassName);
        BlockNode blockNode = null;
        JSONObject blockCodeJson = new JSONObject();
        if (blockClassName != null) {
            //动态实例化积木实例
            blockNode = (BlockNode) Class.forName(blockClassName).getDeclaredConstructor().newInstance();
            //创建积木的标准JSON结构
            blockCodeJson = blockNode.createUI(node, blockNode);
        }
        if (node.getChildNodes().isEmpty()) {
            return blockCodeJson;
        }
        JSONObject blockTypeJsonBlank = new JSONObject();
        for (Node child : node.getChildNodes()) {
            // 执行递归忽略规则，如发现应该调用的确忽略了，请前往修改规则
            if (null != blockNode && blockNode.ingore(model, node, child)) {
                continue;
            }
            // 递归处理子节点，生成 JSON
            JSONObject childJson = parserClassToBlock(model, child);
            if (null == childJson || childJson.isEmpty()) {
                continue;
            }
            //获取子节点的ACT类型
            String childClassName = child.getClass().getSimpleName();
            Object paramConditionData;
            if (null == blockNode) {
                paramConditionData = childClassName;
            } else {
                paramConditionData = blockNode.buildCondition(child);
            }
            /**
             * 处理node下子node生成积木的关联链接
             */
            String childBlockKey = BindUtil.findBlockStatementBindParamName(nodeClassName, paramConditionData);
            Boolean blockExtra = BindUtil.findBlockExtraBindParamName(nodeClassName, paramConditionData);
            if (childBlockKey != null) {
                /**
                 * 存在配置的映射key，添加到当前积木的inputs参数列表中
                 */
                addToBlock(blockTypeJsonBlank, childJson, childBlockKey);
            } else {
                if (blockTypeJsonBlank.isEmpty()) {
                    /**
                     * 当前为node节点下第一个有效处理的节点，直接初始化赋值
                     */
                    blockTypeJsonBlank = childJson;
                } else if (blockTypeJsonBlank.containsKey(Contents.BLOCKLY_INPUTS) && !blockTypeJsonBlank.containsKey(Contents.BLOCKLY_BLOCK)) {
                    /**
                     * node下第一个处理的节点，不属于积木，已构造inputs参数；需将inputs参数合并到后续处理的block积木中；
                     */
                    JSONObject inputs = blockTypeJsonBlank.getJSONObject(Contents.BLOCKLY_INPUTS);
                    Iterator<String> iterator = inputs.keySet().iterator();
                    if(childJson.containsKey(Contents.BLOCKLY_INPUTS)){
                        while (iterator.hasNext()) {
                            String key = iterator.next();
                            childJson.getJSONObject(Contents.BLOCKLY_INPUTS).put(key, inputs.getJSONObject(key));
                        }
                    }else{
                        JSONObject inputss = new JSONObject();
                        while (iterator.hasNext()) {
                            String key = iterator.next();
                            inputss.put(key, inputs.getJSONObject(key));
                        }
                        childJson.put(Contents.BLOCKLY_INPUTS, inputss);
                    }
                    blockTypeJsonBlank = childJson;
                } else {
                    /**
                     * 当前node节点下存在相同的子节点，递归添加当前积木的next属性下，实现积木的无线级链接
                     */
                    addToBlock(blockTypeJsonBlank.getJSONObject(Contents.BLOCKLY_BLOCK), childJson, Contents.BLOCKLY_NEXT);
                }
            }
            /**
             * 初始化所有extraState参数为true的节点属性为默认false
             */
            if(null != blockNode)
                blockNode.initExtra(nodeClassName, paramConditionData, blockTypeJsonBlank, childBlockKey);
            if (blockExtra) {
                if (blockTypeJsonBlank.containsKey(Contents.BLOCKLY_EXTRASTATE)) {
                    blockTypeJsonBlank.getJSONObject(Contents.BLOCKLY_EXTRASTATE).put(childBlockKey, String.valueOf(childBlockKey != null));
                } else {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put(childBlockKey, String.valueOf(childBlockKey != null));
                    blockTypeJsonBlank.put(Contents.BLOCKLY_EXTRASTATE, jsonObject);
                }
            }
        }

        if (StringUtils.isEmpty(blockClassName)) {
            return blockTypeJsonBlank;
        }
        if (null == blockCodeJson || blockCodeJson.isEmpty()) {
            return blockTypeJsonBlank;
        }
        if (!blockTypeJsonBlank.isEmpty()) {
            /**
             * 更新下extraState下的参数值，
             */
            JSONObject jsonObject = blockCodeJson.getJSONObject(Contents.BLOCKLY_BLOCK);
            if (jsonObject.containsKey(Contents.BLOCKLY_INPUTS)) {
                JSONObject inputsJsonObj = jsonObject.getJSONObject(Contents.BLOCKLY_INPUTS);
                JSONObject childInputsJsonObj = blockTypeJsonBlank.getJSONObject(Contents.BLOCKLY_INPUTS);
                Iterator<String> iterator = childInputsJsonObj.keySet().iterator();
                while (iterator.hasNext()) {
                    String key = iterator.next();
                    inputsJsonObj.put(key, childInputsJsonObj.getJSONObject(key));
                }
            } else {
                jsonObject.put(Contents.BLOCKLY_INPUTS, blockTypeJsonBlank.getJSONObject(Contents.BLOCKLY_INPUTS));
            }
            if (jsonObject.containsKey(Contents.BLOCKLY_EXTRASTATE)) {
                JSONObject extraStateJsonObject_ = jsonObject.getJSONObject(Contents.BLOCKLY_EXTRASTATE);
                JSONObject extraStateJsonObject = blockTypeJsonBlank.getJSONObject(Contents.BLOCKLY_EXTRASTATE);
                if (null != extraStateJsonObject && !extraStateJsonObject.isEmpty()) {
                    for (String extraStateKey : extraStateJsonObject.keySet()) {
                        extraStateJsonObject_.put(extraStateKey, extraStateJsonObject.get(extraStateKey));
                    }
                }
            } else {
                jsonObject.put(Contents.BLOCKLY_EXTRASTATE, blockTypeJsonBlank.getJSONObject(Contents.BLOCKLY_EXTRASTATE));
            }
        }
        if (node instanceof ClassOrInterfaceDeclaration || (node instanceof MethodDeclaration && Contents.MODEL_METHOD.equals(model))) {
            return addBlockContructors(node, blockNode, blockCodeJson);
        }
        if(null != blockNode){
            /**
             * 将属于extraState参数的递归层积木抽取到inputs参数层
             * 目前好像只有ifBlock积木就elseif存在实际实现
             */
            blockCodeJson = blockNode.updateExtra(node, blockCodeJson);
        }
        return blockCodeJson;
    }



    /**
     * 为当前积木添加渲染解析的结构层
     * @param node
     * @param blockNode
     * @param blockCodeJson
     * @return
     */
    private static JSONObject addBlockContructors(Node node, BlockNode blockNode, JSONObject blockCodeJson){
        JSONArray jsonArray = new JSONArray();
        jsonArray.add(blockCodeJson.getJSONObject(Contents.BLOCKLY_BLOCK));
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(Contents.BLOCKLY_BLOCKS, jsonArray);
        jsonObject.put(Contents.BLOCKLY_LANGUAGE_VERSION, Contents.BLOCKLY_DEFAULT_VERSION);
        JSONObject jsonObjects = new JSONObject();
        jsonObjects.put(Contents.BLOCKLY_BLOCKS, jsonObject);
        if (null != blockNode) {
            JSONObject collection = blockNode.collection(node);
            collection.put("programJson", jsonObjects);
            return collection;
        }
        return jsonObjects;
    }



    /**
     * 递归处理act节点映射积木代码转block格式及合并
     * 合并规则：
     * 1，积木的子节点首次调用，blockJson不包含任何东西，结论：会将当前子节点直接添加到inputs中；
     * 2，积木的子节点二次调用，blockJson包含inputs，结论：需要将当前子节点添加到最后节点的next下；
     * 3，block为积木根标识；
     * 4，嵌套积木直接体现在依次包含的next标识下；
     *
     * @param blockJson     当前准备待合并积木的json
     * @param childJson     当前准备被合并的子积木json
     * @param childBlockKey 当前被合并的积木映射的参数key；该参数为积木block定义中的参数，需通过积木bind函数初始化配置；
     */
    private static void addToBlock(JSONObject blockJson, JSONObject childJson, String childBlockKey) {
        if (null == blockJson) {
            log.error(String.format("积木json往上层注入失败，请复核绑定关系，子积木key：{}，子积木json：{}", childBlockKey, childJson.toString()));
            throw new RuntimeException("积木json往上层注入失败，请复核绑定关系");
        }
        if (Contents.BLOCKLY_NEXT.equals(childBlockKey)) {
            //此处需要先获取到block，在判断next存在性；
            if (blockJson.containsKey(Contents.BLOCKLY_NEXT)) {
                JSONObject next = blockJson.getJSONObject(Contents.BLOCKLY_NEXT);
                if (next.containsKey(Contents.BLOCKLY_BLOCK)) {
                    JSONObject blockJsonJSONObject = next.getJSONObject(Contents.BLOCKLY_BLOCK);
                    addToBlock(blockJsonJSONObject, childJson, Contents.BLOCKLY_NEXT);
                } else {
                    //todo 如果走入这里，说明数据不对
                    log.error(String.format("递归添加积木异常{}", childBlockKey));
                    blockJson.put(Contents.BLOCKLY_NEXT, childJson);
                }
            } else {
                blockJson.put(Contents.BLOCKLY_NEXT, childJson);
            }
        } else {
            if (blockJson.containsKey(Contents.BLOCKLY_INPUTS)) {
                JSONObject inputs = blockJson.getJSONObject(Contents.BLOCKLY_INPUTS);
                if (inputs.containsKey(childBlockKey)) {
                    JSONObject blockJsonJSONObject = inputs.getJSONObject(childBlockKey).getJSONObject(Contents.BLOCKLY_BLOCK);
                    addToBlock(blockJsonJSONObject, childJson, Contents.BLOCKLY_NEXT);
                } else {
                    inputs.put(childBlockKey, childJson);
                }
            } else {
                JSONObject blockCodeJson = new JSONObject();
                blockCodeJson.put(childBlockKey, childJson);
                blockJson.put(Contents.BLOCKLY_INPUTS, blockCodeJson);
            }
        }

    }

    public static JSONObject sortJSONObject(JSONObject input) {
        // 用于存储简单类型，按字母升序排序
        Map<String, Object> primitiveMap = new TreeMap<>();
        // 用于存储子对象
        Map<String, Object> objectMap = new TreeMap<>();

        // 遍历原始 JSONObject
        for (String key : input.keySet()) {
            Object value = input.get(key);

            // 如果是 JSONObject 或 JSONArray，则递归排序
            if (value instanceof JSONObject) {
                objectMap.put(key, sortJSONObject((JSONObject) value));
            } else if (value instanceof JSONArray) {
                objectMap.put(key, sortJSONArray((JSONArray) value));
            } else {
                primitiveMap.put(key, value); // 简单类型
            }
        }

        // 创建排序后的 JSONObject
        JSONObject sortedJSONObject = new JSONObject();
        // 添加简单类型的键值对
        for (Map.Entry<String, Object> entry : primitiveMap.entrySet()) {
            sortedJSONObject.put(entry.getKey(), entry.getValue());
        }
        // 添加子对象的键值对
        for (Map.Entry<String, Object> entry : objectMap.entrySet()) {
            sortedJSONObject.put(entry.getKey(), entry.getValue());
        }

        return sortedJSONObject;
    }

    public static JSONArray sortJSONArray(JSONArray array) {
        JSONArray sortedArray = new JSONArray();

        for (Object element : array) {
            if (element instanceof JSONObject) {
                sortedArray.add(sortJSONObject((JSONObject) element));
            } else if (element instanceof JSONArray) {
                sortedArray.add(sortJSONArray((JSONArray) element));
            } else {
                sortedArray.add(element);
            }
        }

        return sortedArray;
    }


}
