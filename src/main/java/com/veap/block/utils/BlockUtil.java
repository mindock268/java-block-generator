package com.veap.block.utils;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.printer.PrettyPrinter;
import com.github.javaparser.printer.PrettyPrinterConfiguration;
import com.veap.block.annotation.ParserMode;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ParserMode
public class BlockUtil {


    /**
     * 获取函数入参数据列表
     *
     * @param parameterNodeList
     * @return
     */
    public static List<JSONObject> getStringForParameters(NodeList<Parameter> parameterNodeList) {
        List<JSONObject> list = new ArrayList<>();
        ListIterator<Parameter> parameterListIterator = parameterNodeList.listIterator();
        while (parameterListIterator.hasNext()) {
            //todo 函数入参依然存在修饰符、注解，暂未处理
            Parameter next = parameterListIterator.next();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("type", next.getType().asString());
            jsonObject.put("name", next.getName().asString());
            list.add(jsonObject);
        }
        return list;
    }

    public static String getStringForAnnotationExpr(NodeList<AnnotationExpr> annotations) {
        List<JSONObject> list = new ArrayList<>();
        ListIterator<AnnotationExpr> typeParameterListIterator = annotations.listIterator();
        while (typeParameterListIterator.hasNext()) {
            AnnotationExpr next = typeParameterListIterator.next();
            SingleMemberAnnotationExpr singleMemberAnnotationExpr = (SingleMemberAnnotationExpr) next;
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("name", singleMemberAnnotationExpr.getNameAsString());
            jsonObject.put("value", singleMemberAnnotationExpr.getMemberValue().toString());
            list.add(jsonObject);
        }
        return JSONObject.toJSONString(list);
    }

    /**
     * 打印当前格式节点的原始源码
     *
     * @param node
     * @return
     */
    public static String printSourceCode(Node node) {
        // 创建PrettyPrinter配置
        PrettyPrinterConfiguration prettyPrinterConfiguration = new PrettyPrinterConfiguration();

        // 启用原始格式打印
        prettyPrinterConfiguration.setPrintComments(true); // 打印注释
        prettyPrinterConfiguration.setIndentType(PrettyPrinterConfiguration.IndentType.SPACES); // 使用空格进行缩进
        prettyPrinterConfiguration.setIndentSize(4); // 设置缩进大小为4个空格

        // 创建PrettyPrinter实例
        PrettyPrinter prettyPrinter = new PrettyPrinter(prettyPrinterConfiguration);

        // 打印原始格式的代码
        String originalFormattedCode = prettyPrinter.print(node);
        System.out.println(originalFormattedCode);
        return originalFormattedCode;
    }

    /**
     * 打印类当前格式节点的原始源码
     * 自动移除变量、函数节点
     *
     * @param node
     * @return
     */
    public static String printClassSourceCode(Node node) {
        Node cloneNode = node.clone();
        List<Node> nodeList = new ArrayList<>();
        for (Node node1 : cloneNode.getChildNodes()) {
            if (node1 instanceof FieldDeclaration || node1 instanceof MethodDeclaration) {
                nodeList.add(node1);
            }
        }
        for (Node node1 : nodeList) {
            node1.removeForced();
        }
        return printSourceCode(cloneNode);
    }

    /**
     * 获取注解上指定类型的信息
     *
     * @param annotations
     * @return
     */
    public static JSONArray getAnnationInfo(NodeList<AnnotationExpr> annotations, String... annotationTypes) {
        JSONArray jsonArray = new JSONArray();
        for (String annotationType : annotationTypes) {
            annotations.forEach(item -> {
                String annotationName = item.getNameAsString().toLowerCase();
                if (annotationName.equals(annotationType)) {
                    SingleMemberAnnotationExpr singleMemberAnnotationExpr = (SingleMemberAnnotationExpr) item;
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("name", singleMemberAnnotationExpr.getName().toString());
                    jsonObject.put("value", singleMemberAnnotationExpr.getMemberValue().toString());
                    jsonArray.add(jsonObject);
                }
            });
        }
        return jsonArray;
    }

    /**
     * 提取注释中的方法描述标题（如 "获取名称"）。
     *
     * @param comment 注释字符串
     * @return 方法描述标题
     */
    public static String extractMethodDescription(String comment) {
        // 正则匹配方法描述标题，例如：`* 获取名称`
        String regex = "\\*\\s+(.*?)\\n";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(comment);
        if (matcher.find()) {
            return matcher.group(1).trim(); // 返回匹配的标题
        }
        return null; // 未找到匹配内容
    }

    /**
     * 提取注释中的 @return 描述内容（如 "名称"）。
     *
     * @param comment 注释字符串
     * @return @return 描述内容
     */
    public static String extractReturnDescription(String comment) {
        // 正则匹配 @return 描述，例如：`@return 名称`
        String regex = "@return\\s+(.*?)\\n";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(comment);
        if (matcher.find()) {
            return matcher.group(1).trim(); // 返回匹配的描述内容
        }
        return null; // 未找到匹配内容
    }

}
