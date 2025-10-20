package com.veap.block;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import org.codehaus.plexus.util.StringUtils;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;

import java.util.Map;
import java.util.TreeMap;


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
public class TestJavaParserClass {

    /**
     * 递归原则：
     * 1，未找到，忽略当前节点的处理，但不影响继续往下递归调用；
     * 2，先获取到act节点的全部属性数据、获取到对应的block实例类；
     * 3，完成
     */
    public static JSONObject convertNodeToBlock(Node node, Boolean isTop, Integer level) throws Exception {
        String nodeType = node.getClass().getSimpleName();
        if ("PackageDeclaration".equals(nodeType) || "ImportDeclaration".equals(nodeType)) {
            return new JSONObject();
        }
        Boolean isIngoreChild = false;
        String blockClassName = BindUtil.findBlockClass(nodeType);
        BlockNode blockNode = null;
        JSONObject blockJson = new JSONObject();
        JSONObject uiExtend = new JSONObject();
        StringBuffer stringBuffer = new StringBuffer();
        for (int index = 0; index < level; index++) {
            stringBuffer.append("----");
        }
//        System.out.println(stringBuffer.toString()+" ="+nodeType +" ="+blockClassName);
        if (blockClassName != null) {
            // 动态实例化 BlockDef
            Class<?> blockClass = Class.forName(blockClassName);
            Object blockObject = blockClass.getDeclaredConstructor().newInstance();
            blockNode = (BlockNode) blockObject;
            JSONObject blockNodeFields = blockNode.buildFields(node);
            uiExtend.put("fields", blockNodeFields);
            if (blockNodeFields.containsKey("ingoreChild")) {
                isIngoreChild = blockNodeFields.getBoolean("ingoreChild");
            }
            // 创建当前节点的 JSON 表示
//            blockJson = blockNode.createUI(uiExtend); // 基础 JSON（如 type, id, x, y 等）
//            System.out.println("当前节点："+nodeType+"="+blockJson.toJSONString());
        }
        if (isIngoreChild || node.getChildNodes().isEmpty()) {
            return blockJson;
        }
        for (Node child : node.getChildNodes()) {
            // 递归处理子节点，生成 JSON
            JSONObject childJson = convertNodeToBlock(child, false, (level + 1));
            if (childJson.isEmpty()) {
                continue;
            }
            if ("MethodDeclaration".equals(child.getClass().getSimpleName())) {
                System.out.println("111");
            }
//            System.out.println("子节点的："+child.getClass().getSimpleName()+"="+childJson.toJSONString());
            if (null == blockNode && isTop) {
                JSONArray jsonArray = new JSONArray();
                jsonArray.add(childJson);
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("blocks", jsonArray);
                jsonObject.put("languageVersion", "0");
                blockJson.put("blocks", jsonObject);
            } else {
                String childClassName = child.getClass().getSimpleName();
                if ("FieldDeclaration".equals(nodeType)) {
//                    System.out.println("FieldDeclaration");
                }
                String childBlockKey = BindUtil.findBlockStatementBindParamName(nodeType, childClassName);
                if (childBlockKey != null) {
                    JSONObject blockInputsJson = blockJson.getJSONObject("inputs");
                    if (null == blockInputsJson) {
                        blockInputsJson = new JSONObject();
                        blockJson.put("inputs", blockInputsJson);
                    }
                    JSONObject blockTypeJson = blockInputsJson.getJSONObject(childBlockKey);
                    if (null == blockTypeJson) {
                        blockTypeJson = new JSONObject();
                        blockInputsJson.put(childBlockKey, blockTypeJson);
                    }

                    JSONObject blockDataJson = blockTypeJson.getJSONObject("block");
                    if (null == blockDataJson) {
                        blockDataJson = childJson;
                        blockTypeJson.put("block", blockDataJson);
                    } else {
                        //进入next递归调用
                        JSONObject next = blockDataJson.getJSONObject("next");
                        if (null == next || next.isEmpty()) {
                            next = childJson;
                            blockDataJson.put("next", next);
                        } else {
                            JSONObject next1 = next.getJSONObject("next");
                            if (null == next1 || next1.isEmpty()) {
                                next1 = childJson;
                                next.put("next", next1);
                            } else {
                                JSONObject next2 = next1.getJSONObject("next");
                                if (null == next2 || next2.isEmpty()) {
                                    next2 = childJson;
                                    next1.put("next", next2);
                                } else {

                                }
                            }
                        }
                    }
                    blockInputsJson.put("block", blockDataJson);

                } else {
                    System.out.println(String.format("未找到映射关系：{} {}", nodeType, childClassName));
                }
            }
        }
        if (null != blockNode) {
            blockNode.setBlockJsonCode(JSONObject.toJSONString(blockJson));
            blockNode.collection(node);
        }
        return blockJson;
    }

    // 主方法
    public static JSONObject processStatement(String code) throws Exception {
        CompilationUnit compilationUnit = JavaParser.parse(code);
        Integer level = 0;
        JSONObject jsonObject = convertNodeToBlock(compilationUnit, true, level);
        System.out.println(sortJSONObject(jsonObject).toJSONString());
        return jsonObject;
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
