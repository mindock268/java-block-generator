package com.veap.block.bind;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.reflections.Reflections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.validation.constraints.NotNull;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public class BindUtil {
    private static final Logger log = LoggerFactory.getLogger(BindUtil.class);

    /**
     * act节点类映射block积木注册配置
     * ClassOrInterfaceDeclaration映射ClassOrInterfaceBlockDef
     */
    public final static Map<String, JSONArray> bindMap = new HashMap<>();

    /**
     * 项目启动，预初始化所有的绑定关系
     */
    public void startBinds() {
//        BindUtil.initBinds();
        BindUtil.initBinds("com.veap.block");
    }

    public static void initBinds() {
        ServiceLoader<ActParserBind> load = ServiceLoader.load(ActParserBind.class);
        for (ActParserBind actParserBind : load) {
            actParserBind.bind();
        }
    }

    /**
     * 手动强制初始化所有act节点绑定积木类关系
     * 仅扫描实现了BindParser的实现类
     *
     * @param basePackage 扫描的包路径
     */
    public static void initBinds(String basePackage) {
        Reflections reflections = new Reflections(basePackage);
        Set<Class<? extends ActParserBind>> classes = reflections.getSubTypesOf(ActParserBind.class);
        for (Class<? extends ActParserBind> clazz : classes) {
            if (clazz.isInterface()) {
                continue;
            }
            if (Modifier.isAbstract(clazz.getModifiers())) {
                continue;
            }
            try {
                ActParserBind instance = clazz.getDeclaredConstructor().newInstance();
                instance.bind();
            } catch (Exception e) {
                System.out.println(clazz.getName());
                e.printStackTrace();
            }
        }
    }

    /**
     * javaparser节点映射block积木绑定注册
     *
     * @param actClassName act节点类名称
     * @param blockClass   block类全路径名称，用于Class.forName动态实例化积木
     */
    public static void registerBind(@NotNull String actClassName, @NotNull String blockClass) {
        registerBind(actClassName, blockClass, null, null, null);
    }

    /**
     * javaparser节点映射block积木绑定注册
     *
     * @param actClassName act节点类名称
     * @param blockClass   block类全路径名称，用于Class.forName动态实例化积木
     * @param condition    act节点映射多积木的匹配条件
     */
    public static void registerBind(@NotNull String actClassName, @NotNull String blockClass, JSONObject condition) {
        registerBind(actClassName, blockClass, null, null, condition);
    }

    /**
     * javaparser节点映射block积木绑定注册
     *
     * @param actClassName act节点类名称
     * @param blockClass   block类全路径名称，用于Class.forName动态实例化积木
     * @param fieldsStream act节点属性映射block属性清单
     * @param condition    act节点映射多积木的匹配条件
     */
    public static void registerBind(@NotNull String actClassName, @NotNull String blockClass, Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream, JSONObject condition) {
        registerBind(actClassName, blockClass, fieldsStream, null, condition);
    }

    /**
     * javaparser节点映射block积木绑定注册
     *
     * @param actClassName     act节点类名称
     * @param blockClass       block类全路径名称，用于Class.forName动态实例化积木
     * @param fieldsStream     act节点属性映射block属性清单
     * @param statementsStream act节点属性映射block的statement子积木参数清单
     * @param condition        act节点映射多积木的匹配条件
     */
    public static void registerBind(@NotNull String actClassName, @NotNull Object blockClass, Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream, Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream, JSONObject condition) {
        //重复注册日志提醒
        if (bindMap.containsKey(actClassName)) {
            log.info(String.format("重复注册的ACT节点类：{}", actClassName));
        }
        //重复注册，错误返回
        if (bindMap.containsKey(actClassName)) {
            JSONArray jsonArray = bindMap.get(actClassName);
            Iterator<Object> iterator = jsonArray.iterator();
            while (iterator.hasNext()) {
                Object next = iterator.next();
                if (next instanceof JSONObject) {
                    JSONObject jsonObject = (JSONObject) next;
                    if (blockClass instanceof String) {
                        if (blockClass.equals(jsonObject.getString("value"))) {
                            log.error(String.format("ACT节点类【{}】重复注册，积木类【{}】", actClassName, blockClass));
                        }
                    } else {
                        JSONObject blockClassJsonObject = (JSONObject) blockClass;
                        String blockClassValue = blockClassJsonObject.getString("type");
                        //todo 需要补充进一步条件判断
                        if (blockClassValue.equals(jsonObject.getString("value"))) {
                            log.error(String.format("ACT节点类【{}】重复注册，积木类【{}】", actClassName, blockClass));
                        }
                    }
                } else {
                    log.error(String.format("ACT节点类【{}】存在错误注册数据", actClassName));
                }
            }
        }
        JSONArray bindArray = new JSONArray();
        JSONObject bindJsonObj = new JSONObject();
        bindJsonObj.put("value", blockClass);
        if (null != fieldsStream) {
            JSONArray fields = fieldsStream.map(entry -> {
                JSONObject field = new JSONObject();
                field.put(entry.getKey(), entry.getValue());
                return field;
            }).collect(Collectors.toCollection(JSONArray::new));
            bindJsonObj.put("field", fields);
        }
        if (null != statementsStream) {
            JSONArray statements = statementsStream.map(entry -> {
                JSONObject field = new JSONObject();
                field.put(entry.getKey(), entry.getValue());
                return field;
            }).collect(Collectors.toCollection(JSONArray::new));
            bindJsonObj.put("statement", statements);
        }
        if (null != condition) {
            bindJsonObj.put("condition", condition);
        }
        bindArray.add(bindJsonObj);
        bindMap.put(actClassName, bindArray);
    }


    /**
     * 获取当前act节点类映射的block积木的完整对象
     *
     * @param actClassName 当前act节点的类名称
     * @return 返回结构说明：
     * 1，JsonObject对象包含value、param参数：
     * value=实例化积木类的名称；
     * param=积木作为参数注入上级的参数名称；
     * 2，包含fields的JsonArray的数组参数：
     * fields=act节点类属性名称  =  block积木的参数名称；
     * 3，包含statements的JsonArray的数组参数：
     * statements=act节点类名称  =  block积木的参数名称；
     */
    public static JSONObject findBlock(String actClassName) {
        if (!bindMap.containsKey(actClassName)) {
            return new JSONObject();
        }
        JSONArray jsonArray = bindMap.get(actClassName);
        if (null == jsonArray || jsonArray.isEmpty()) {
            return new JSONObject();
        }
        if (jsonArray.size() != 1) {
            log.warn(String.format("异常匹配警告：act节点类【{}】下面存在多条积木映射配置，可能存在数据错误或未知风险，请切换为findBlockByCondition调用", actClassName));
        }
        return jsonArray.getJSONObject(0);
    }

    /**
     * 通过限定条件匹配当前act节点映射的积木
     *
     * @param actClassName
     * @param inputCondition
     * @return
     */
    public static JSONObject findBlockByCondition(String actClassName, JSONObject inputCondition) {
        if (null == inputCondition || inputCondition.isEmpty()) {
            return findBlock(actClassName);
        }
        JSONArray jsonArray = bindMap.get(actClassName);
        Iterator<Object> iterator = jsonArray.iterator();
        while (iterator.hasNext()) {
            JSONObject blockJson = (JSONObject) iterator.next();
            JSONObject defCondition = blockJson.getJSONObject("conditions");
            if (matchesCondition(defCondition, inputCondition)) {
                return blockJson;
            }
        }
        return new JSONObject();
    }

    /**
     * 以配置的条件参数为准，比对当前传入的条件参数
     * 1，存在任何一项不满足，返回false，表示匹配失败；
     * 2，全部条件满足，返回true，表示匹配成功
     *
     * @param defCondition   预定义的匹配条件
     * @param inputCondition 当前传入的节点信息
     * @return
     */
    private static boolean matchesCondition(JSONObject defCondition, JSONObject inputCondition) {
        for (String key : defCondition.keySet()) {
            if ("type".equals(key)) {
                continue;
            }
            if ("extraState".equals(key)) {
                continue;
            }
            if (!defCondition.getString(key).equals(inputCondition.getString(key))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 预设javaparser的act节点映射积木关系初始化构建
     *
     * @param paramName  注入上级积木节点中的参数名称，该参数来源于积木结构定义中预设；
     * @param conditions 同一个act节点下多个相同的act节点类映射到同一个积木下不同参数的限定条件规则，规则参数以key，value的格式动态传入；
     *                   即：一个键后面跟一个值参数，数据举例：scope,*,arguments,*；
     *                   其中scope，arguments均为当前处理act节点的属性
     * @return
     */
    public static JSONObject buildCondition(String paramName, Boolean extraState, String... conditions) {
        if (conditions.length % 2 != 0) {
            log.error("预设javaparser的act节点映射积木条件参数格式不匹配，原因：长度非偶数");
        }
        JSONObject condition = new JSONObject();
        condition.put("type", paramName);
        condition.put("extraState", extraState);
        for (int i = 0; i < conditions.length / 2; i++) {
            condition.put(conditions[i], conditions[i + 1]);
        }
        return condition;
    }


    /**
     * 获取当前act节点类映射的block积木编码
     *
     * @param actClassName 当前act节点的类名称
     * @return
     */
    public static String findBlockClass(String actClassName) {
        JSONObject block = findBlock(actClassName);
        if (null == block || block.isEmpty()) {
            return null;
        }
        return block.getString("value");
    }

    public static String findBlockClass(String actClassName, JSONObject inputCondition) {
        JSONObject blockByCondition = findBlockByCondition(actClassName, inputCondition);
        if (null == blockByCondition || blockByCondition.isEmpty()) {
            return null;
        }
        return blockByCondition.getString("value");
    }

    /**
     * 获取当前act节点类映射的block积木的所有input_statement的参数集合
     *
     * @param actClassName 当前act节点的类名称
     * @return
     */
    public static JSONArray findFields(String actClassName) {
        JSONObject block = findBlock(actClassName);
        if (null == block || block.isEmpty()) {
            return new JSONArray();
        }
        JSONArray fields = block.getJSONArray("field");
        return null == fields ? new JSONArray() : fields;
    }

    /**
     * 获取当前act节点类映射的block积木的所有input_statement的参数集合
     *
     * @param actClassName 当前act节点的类名称
     * @return
     */
    public static JSONArray findStatement(String actClassName) {
        JSONObject block = findBlock(actClassName);
        if (null == block || block.isEmpty() || !block.containsKey("statement")) {
            return new JSONArray();
        }
        return block.getJSONArray("statement");
    }

    /**
     * 获取当前节点映射的积木与子节点映射积木的绑定参数名称
     *
     * @param actClassName
     * @param actChildClassName
     * @return
     */
    public static String findBlockFieldBindParamName(String actClassName, String actChildClassName) {
        JSONArray fields = findFields(actClassName);
        for (int index = 0; index < fields.size(); index++) {
            Object object = fields.get(index);
            if (null == object) {
                continue;
            }
            if (!(object instanceof JSONObject)) {
                continue;
            }
            JSONObject o1 = (JSONObject) object;
            if (o1.isEmpty()) {
                continue;
            }
            if (o1.containsKey(actChildClassName)) {
                return o1.getString(actChildClassName);
            }
        }
        return null;
    }


    public static Boolean findBlockExtraBindParamName(String nodeClassName, Object actChildClass) {
        JSONArray statements = findStatement(nodeClassName);
        if (null == statements || statements.isEmpty()) {
            log.debug(String.format("查找节点下子积木参数失败，节点类：【{}】，子节点类：【{}】", nodeClassName, actChildClass));
            return false;
        }
        for (int index = 0; index < statements.size(); index++) {
            Object statementObj = statements.get(index);
            if (null == statementObj) {
                continue;
            }
            if (!(statementObj instanceof JSONObject)) {
                continue;
            }
            //预配置的act节点映射参数
            JSONObject statementJson = (JSONObject) statementObj;
            if (statementJson.isEmpty()) {
                continue;
            }
            if (actChildClass instanceof String) {
                if (statementJson.containsKey(actChildClass)) {
                    Object object = statementJson.get(actChildClass.toString());
                    if (object instanceof JSONObject) {
                        JSONObject statementJsons = (JSONObject) object;
                        if (statementJsons.containsKey("extraState")) {
                            return statementJsons.getBoolean("extraState");
                        }
                    }
                    return false;
                }
            } else if (actChildClass instanceof JSONObject) {
                JSONObject actChildClassJson = (JSONObject) actChildClass;
                //获取当前执行处理中的ACT节点类型
                String actChildClassName = actChildClassJson.getString("type");
                if (statementJson.containsKey(actChildClassName)) {
                    if (statementJson.get(actChildClassName) instanceof JSONObject && matchesCondition(statementJson.getJSONObject(actChildClassName), actChildClassJson)) {
                        return statementJson.getJSONObject(actChildClassName).getBoolean("extraState");
                    }
                }
            } else {
                log.error(String.format("参数{}类型不正确，参数详情：{}", actChildClass.getClass().getSimpleName(), JSONObject.toJSONString(actChildClass)));
            }
        }
        return false;
    }


    /**
     * 获取当前节点映射的积木与子节点映射积木的绑定参数名称
     *
     * @param nodeClassName act的当前节点类名称
     * @param actChildClass act子节点的类名称
     * @return
     */
    public static String findBlockStatementBindParamName(String nodeClassName, Object actChildClass) {
        JSONArray statements = findStatement(nodeClassName);
        if (null == statements || statements.isEmpty()) {
            log.debug(String.format("查找节点下子积木参数失败，节点类：【{}】，子节点类：【{}】", nodeClassName, actChildClass));
            return null;
        }
        if(statements.size() == 1 && statements.getJSONObject(0).containsKey("*")){
            return statements.getJSONObject(0).getString("*");
        }
        for (int index = 0; index < statements.size(); index++) {
            Object statementObj = statements.get(index);
            if (null == statementObj) {
                continue;
            }
            if (!(statementObj instanceof JSONObject)) {
                continue;
            }
            //预配置的act节点映射参数
            JSONObject statementJson = (JSONObject) statementObj;
            if (statementJson.isEmpty()) {
                continue;
            }
            if (actChildClass instanceof String) {
                if (statementJson.containsKey(actChildClass)) {
                    Object object = statementJson.get(actChildClass);
                    if (object instanceof JSONObject) {
                        return ((JSONObject) object).getString("type");
                    }
                    return statementJson.getString(actChildClass.toString());
                }
            } else if (actChildClass instanceof JSONObject) {
                JSONObject actChildClassJson = (JSONObject) actChildClass;
                //获取当前执行处理中的ACT节点类型
                String actChildClassName = actChildClassJson.getString("type");
                if (statementJson.containsKey(actChildClassName)) {
                    if (statementJson.get(actChildClassName) instanceof JSONObject && matchesCondition(statementJson.getJSONObject(actChildClassName), actChildClassJson)) {
                        return statementJson.getJSONObject(actChildClassName).getString("type");
                    } else if(statementJson.get(actChildClassName) instanceof String){
                        return statementJson.getString(actChildClassName);
                    }
                }else if(statementJson.containsKey("*")){
                    if (statementJson.get("*") instanceof JSONObject && matchesCondition(statementJson.getJSONObject("*"), actChildClassJson)) {
                        return statementJson.getJSONObject("*").getString("type");
                    } else if(statementJson.get("*") instanceof String){
                        return statementJson.getString("*");
                    }
                }
            } else {
                log.error(String.format("参数{}类型不正确，参数详情：{}", actChildClass.getClass().getSimpleName(), JSONObject.toJSONString(actChildClass)));
            }
        }
        return null;
    }


}
