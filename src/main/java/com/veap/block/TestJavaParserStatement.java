package com.veap.block;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.stmt.Statement;

/**
 通用情况：
    用户动作：添加调用服务积木》下拉搜索选择服务对象》下拉选择服务方法；
        【后台动作】：自动刷新积木列表，将当前新增的服务积木相关积木显示到前端，供用户快速选择使用；
    用户动作：上下文选择作为调用参数传递的对象或变量；
    用户动作：【刷新源码】系统自动完成import依赖引入，系统自动完成@Automated服务引入》生成对应执行代码；

 上下文情况：上下文生成快捷积木，原则上属于只读状态，原始解析还是要指向通用积木上；
    1，获取上下文服务调用对象列表（主要指service服务对象）；
    2，获取上下文变量列表（包括基本类型变量+自定义类型对象）；




 难点1：找到ACT节点对应的正确积木；

 函数解析情形：
 1，调用执行服务的对象，固定值情形（属性硬编码，动态生成积木，解析到通用积木上去）；
 2，调用执行服务的对象，为参数情形（可以考虑支持，调用服务得对象，也是一个变量）；
 3，调用执行服务的对象，为下拉情形（得由上下文动态构建下拉供选择）；


难点2：解析积木message中参数；

 难点3：
 */
public class TestJavaParserStatement {

    // 递归方法：将 Node 转换为积木 JSON 对象
    public static JSONObject convertNodeToBlock(Node node, Boolean isTop) throws Exception {
//        String nodeType = node.getClass().getSimpleName();
//        String blockClassName = null;
//        if (node instanceof NameExpr) {
//            Node parentMethodNode = node.getParentNode().get();
//            if (parentMethodNode instanceof MethodCallExpr) {
//                String methodName = ((MethodCallExpr) parentMethodNode).getNameAsString();
//                blockClassName = BlockNode.bindMap.get(nodeType + ":" + methodName); // 根据 Node 类型找到绑定的 BlockDef 类
//            } else {
//                //未知类型，
//            }
//        } else {
//            blockClassName = BlockNode.bindMap.get(nodeType); // 根据 Node 类型找到绑定的 BlockDef 类
//        }
//        if (blockClassName == null) {
//            throw new IllegalArgumentException("No block definition found for node type: " + nodeType);
//        }
//
//        // 动态实例化 BlockDef
//        Class<?> blockClass = Class.forName(blockClassName);
//        Object blockInstance = blockClass.getDeclaredConstructor().newInstance();
//
//        if (!(blockInstance instanceof BlockNode)) {
//            throw new IllegalArgumentException("Class " + blockClassName + " is not a valid BlockDef");
//        }
//        JSONObject uiExtend = new JSONObject();
//
//        BlockNode blockDef = (BlockNode) blockInstance;
//        if (node instanceof MethodCallExpr) {
//            MethodCallExpr methodCallExpr = (MethodCallExpr) node;
//            // 获取调用的对象 scope
//            if (methodCallExpr.getScope().isPresent()) {
//                Expression scope = methodCallExpr.getScope().get();
//                System.out.println(scope); // 输出 sysUserService
//            }
//            // 获取方法名
//            String nameAsString = methodCallExpr.getNameAsString();
//            // 获取参数列表
//            List<String> args = new ArrayList<>();
//            methodCallExpr.getArguments().forEach(arg -> {
//                args.add(arg.toString());
//            }); // sysUserVO
//            JSONObject jsonObject2 = new JSONObject();
//            jsonObject2.put("userObjectName", StringUtils.join(args.toArray(), ","));
//            uiExtend.put("fields", jsonObject2);
//        } else if (node instanceof NameExpr) {
//            Node parentMethodNode = node.getParentNode().get();
//            if (parentMethodNode instanceof MethodCallExpr) {
//                String methodName = ((MethodCallExpr) parentMethodNode).getNameAsString();
//                blockClassName = BlockNode.bindMap.get(nodeType + ":" + methodName); // 根据 Node 类型找到绑定的 BlockDef 类
//                // 获取参数列表
//                List<String> args = new ArrayList<>();
//                ((MethodCallExpr) parentMethodNode).getArguments().forEach(arg -> {
//                    args.add(arg.toString());
//                }); // sysUserVO
//                JSONObject jsonObject2 = new JSONObject();
//                jsonObject2.put("userObjectName", StringUtils.join(args.toArray(), ","));
//                uiExtend.put("fields", jsonObject2);
//            } else {
//                //未知类型，
//            }
//        }
//        // 创建当前节点的 JSON 表示
//        JSONObject blockJson = blockDef.createUI(null,null); // 基础 JSON（如 type, id, x, y 等）
//
//        // 如果当前 Node 有子节点，递归处理
//        if (!node.getChildNodes().isEmpty()) {
//            JSONObject inputs = new JSONObject(); // 用于存储子节点的积木结构
//            Integer paramIndex = 0;
//            for (Node child : node.getChildNodes()) {
//                if (child instanceof SimpleName) {
//                    continue;
//                }
//                if (child instanceof NameExpr) {
//                    Node parentMethodNode = child.getParentNode().get();
//                    if (parentMethodNode instanceof MethodCallExpr) {
//                        MethodCallExpr methodCallExpr = (MethodCallExpr) node;
//                        List<String> args = new ArrayList<>();
//                        methodCallExpr.getArguments().forEach(arg -> {
//                            args.add(arg.toString());
//                        });
//                        if (args.contains(child.toString())) {
//                            BlockNode.bindMap.put("NameExpr:" + ((MethodCallExpr) parentMethodNode).getNameAsString(), VOBlockDef.class.getName());
//                            //bindMap.put("NameExpr:selectUserListServiceBlock", VOBlockDef.class.getName());
//                            JSONObject childBlockJson = convertNodeToBlock(child, false);
//                            // 假设子节点关联到 inputs 中的某个键名
////                            String inputKey = blockDef.getBlockComName(blockDef, 0, paramIndex);
////                            inputs.put(inputKey, childBlockJson);
//                            paramIndex++;
//                            continue;
////                            BlockNode.bindMap.remove("NameExpr:"+((MethodCallExpr) parentMethodNode).getNameAsString());
//                        } else {
//                            continue;
//                        }
//                    } else {
//                        continue;
//                    }
//                }
//                // 递归处理子节点，生成 JSON
//                JSONObject childBlockJson = convertNodeToBlock(child, false);
//
//                // 假设子节点关联到 inputs 中的某个键名
////                String inputKey = blockDef.getBlockComName(blockDef, 0, paramIndex);
////                inputs.put(inputKey, childBlockJson);
//                paramIndex++;
//            }
//            if (!inputs.isEmpty()) {
//                blockJson.put("inputs", inputs);
//            }
//            if (!isTop) {
//                JSONObject jsonObject2 = new JSONObject();
//                jsonObject2.put("block", blockJson);
//                blockJson = jsonObject2;
//            }
//        }
//        if (isTop) {
//            JSONArray jsonArray = new JSONArray();
//            JSONObject initJson2 = new JSONObject();
//            initJson2.put("languageVersion", "0");
//            initJson2.put("blocks", jsonArray);
//            JSONObject initJson = new JSONObject();
//            initJson.put("blocks", initJson2);
//            jsonArray.add(blockJson);
//            return initJson;
//        }
//        return blockJson;
        return null;
    }

    // 主方法
    public static JSONObject processStatement(String code) throws Exception {
        Statement statement = JavaParser.parseStatement(code);

        JSONObject jsonObject = convertNodeToBlock(statement, true);
        System.out.println(jsonObject.toJSONString());
        return jsonObject;
    }

//    public static void convertBlockJson(String code) throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
//        init();
//        Statement statement = JavaParser.parseStatement(code);
//        if (statement instanceof ReturnStmt) {
//            String blockClassName = bindMap.get("ReturnStmt");
//            Class<?> aClass = Class.forName(blockClassName);
//            Object instance = aClass.getDeclaredConstructor().newInstance();
//            if (instance instanceof ReturnBlockDef) {
//                ReturnBlockDef instance1 = (ReturnBlockDef) instance;
//                System.out.println(instance1.createAppUI());//简单得return积木应用
//                if (statement.getChildNodes().size() == 0) {
//                    //已转换完成
//                } else {
//                    List<Node> childNodes = statement.getChildNodes();
//                    for (Node node : childNodes) {
//                        if (node instanceof MethodCallExpr) {
//                            MethodCallExpr methodCallExpr = (MethodCallExpr) node;
//                            String blockClassName2 = bindMap.get("MethodCallExpr");
//                            Class<?> aClass2 = Class.forName(blockClassName2);
//                            Object instance2 = aClass2.getDeclaredConstructor().newInstance();
//                            if (instance2 instanceof MethodCallBlockDef) {
//                                MethodCallBlockDef instance3 = (MethodCallBlockDef) instance2;
//                                // 获取调用的对象 scope
//                                if (methodCallExpr.getScope().isPresent()) {
//                                    Expression scope = methodCallExpr.getScope().get();
//                                    System.out.println(scope); // 输出 sysUserService
//                                }
//                                // 获取方法名
//                                String nameAsString = methodCallExpr.getNameAsString();
//                                // 获取参数列表
//                                List<String> args = new ArrayList<>();
//                                methodCallExpr.getArguments().forEach(arg -> {
//                                    args.add(arg.toString());
//                                }); // sysUserVO
//
//
//                            }
//
//                        }
//                    }
//                }
//                instance1.addAppBlock(String.valueOf(IdGenerator.getUiid()), null);
//            }
//
//        }
////        System.out.println(jsonObject.toJSONString());
//
//
//        System.out.println("111111111");
//
//    }


}
