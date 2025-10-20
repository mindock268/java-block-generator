package com.veap.block.utils;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.type.PrimitiveType;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

public class NodeUtil {
    private static final Logger log = LoggerFactory.getLogger(NodeUtil.class);

    /**
     * 从node中动态获取执行属性名称的扩展服务注册中心
     */
    public final static Map<String, String> bindMap = new HashMap<>();

    public static String getNodeAttrStringValue(Object nodeObj, String propertyName) {
        Object nodeAttrValue = getNodeValue(getNodeAttrObj(nodeObj, propertyName));
        if (null == nodeAttrValue) {
            return null;
        }
        if (nodeAttrValue instanceof String) {
            return nodeAttrValue.toString();
        }
        log.error(String.format("获取node节点【{}】指定属性值【{}】字符串数据类型异常", nodeObj.getClass().getSimpleName(), propertyName));
        return null;
    }

    public static List<String> getNodeAttrListValue(Object nodeObj, String propertyName) {
        Object nodeAttrValue = getNodeValue(getNodeAttrObj(nodeObj, propertyName));
        if (null == nodeAttrValue) {
            return new ArrayList<>();
        }
        if (nodeAttrValue instanceof List) {
            return (List<String>) nodeAttrValue;
        }
        log.error(String.format("获取node节点【{}】指定属性值【{}】数组数据类型异常", nodeObj.getClass().getSimpleName(), propertyName));
        return new ArrayList<>();
    }

    public static Object getNodeAttrValue(Object nodeObj, String propertyName) {
        return getNodeValue(getNodeAttrObj(nodeObj, propertyName));
    }


    /**
     * 从当期node节点中动态获取指定属性的值
     * todo 此处兼容性风险较大，最好可以提供下扩展
     *
     * @param nodeObj      node节点对象
     * @param propertyName 准备获取值的属性名称
     * @return
     */
    public static Object getNodeAttrObj(Object nodeObj, String propertyName) {
        try {
            String serverKey = nodeObj.getClass().getSimpleName() + ":" + propertyName;
            if (bindMap.containsKey(serverKey)) {
                bindMap.get(serverKey);
//                return Class.forName(serverKey);
            }

            // 1.根据属性名称就可以获取其get方法 例如：getAge
            String getMethodName = "get" + propertyName.substring(0, 1).toUpperCase() + propertyName.substring(1);
            //2.获取方法对象
            Class nodeObjClass = nodeObj.getClass();
            //get方法都是public的且无参数
            //根据方法名称getAge获取类中指定方法.可以带参数
            Method propertyMethod = null;
            if (MethodUtil.hasMethod(nodeObjClass, getMethodName)) {
                propertyMethod = MethodUtil.getMethod(nodeObjClass, getMethodName);
            }
            if (MethodUtil.hasMethod(nodeObjClass, propertyName)) {
                propertyMethod = MethodUtil.getMethod(nodeObjClass, propertyName);
            }
            if (null != propertyMethod) {
                //3 通过方法的反射操作方法 相当于：User.getAge()方法
                Object value = propertyMethod.invoke(nodeObj);
                if (value instanceof Optional && ((Optional<?>) value).isPresent()) {
                    return ((Optional) value).get();
                } else {
                    return value;
                }

            }
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            log.error(String.format("类：{}，找不到属性：{}的get方法", nodeObj.getClass().getSimpleName(), propertyName), e);
        }
        return null;
    }

    public static String getNodeStringValue(Object fieldObj) {
        Object nodeValue = getNodeValue(fieldObj);
        if (null == nodeValue) {
            return null;
        }
        if (nodeValue instanceof String) {
            return nodeValue.toString();
        }
        log.error(String.format("获取node节点【{}】字符串数据类型异常", fieldObj.getClass().getSimpleName()));
        return null;
    }

    /**
     * 将当前节点的值，从node对象转换为基础类型
     * todo 此处兼容性风险较大，最好可以提供下扩展
     *
     * @param fieldObj
     * @return
     */
    public static Object getNodeValue(Object fieldObj) {
        if (null == fieldObj) {
            return null;
        }
        try {
            if (fieldObj instanceof Optional && !((Optional<?>) fieldObj).isPresent()) {
                return null;
            } else if (fieldObj instanceof SimpleName) {
                return ((SimpleName) fieldObj).asString();
            } else if (fieldObj instanceof StringLiteralExpr) {
                return ((StringLiteralExpr) fieldObj).getValue();
            } else if (fieldObj instanceof NameExpr) {
                return ((NameExpr) fieldObj).getName().asString();
            } else if (fieldObj instanceof Boolean) {
                return fieldObj;
            } else if (fieldObj instanceof NodeList) {
                NodeList nodeList = (NodeList) fieldObj;
                if (nodeList.isEmpty()) {
                    return new ArrayList<String>();
                } else {
                    List<String> nodeValuesList = new ArrayList<>();
                    ListIterator listIterator = nodeList.listIterator();
                    while (listIterator.hasNext()) {
                        Object value = getNodeValue(listIterator.next());
                        if (null == value) {
                            continue;
                        }
                        nodeValuesList.add(value.toString());
                    }
                    return nodeValuesList;
                }
            } else if (fieldObj instanceof PrimitiveType.Primitive) {
                PrimitiveType.Primitive fieldObj1 = (PrimitiveType.Primitive) fieldObj;
                return fieldObj1.name().toLowerCase();
            } else if (fieldObj instanceof Name) {
                log.warn(String.format("此处node要升级为对象，节点类型[{}]参数类型，强制生成的值：【{}】", fieldObj.getClass().getSimpleName()), ((Name) fieldObj).getIdentifier().toString());
                return ((Name) fieldObj).getIdentifier().toString();
            } else if (fieldObj instanceof UnaryExpr.Operator) {
                return ((UnaryExpr.Operator) fieldObj).asString();
            } else {
                log.warn(String.format("获取node节点值失败，节点类型[{}]参数类型，强制生成的值：【{}】", fieldObj.getClass().getSimpleName()), fieldObj.toString());
                return fieldObj.toString();
            }
        } catch (Exception e) {
            log.error(String.format("类：{}，取值异常", fieldObj.getClass().getSimpleName()), e);
        }
        return null;
    }


    /**
     * 判断当前节点的子节点中是否包含指定类型节点
     * @param node
     * @param propertyName
     * @return
     */
    public static Boolean childHasTargetNode(Node node, String propertyName) {
        List<Node> childNodes = node.getChildNodes();
        for (Node node1 : childNodes){
            if(node1.getClass().getSimpleName().equals(propertyName)){
                return true;
            }
        }
        return false;
    }



}
