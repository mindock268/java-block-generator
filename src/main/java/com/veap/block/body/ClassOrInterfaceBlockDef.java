package com.veap.block.body;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.TypeParameter;
import com.veap.block.utils.*;
import com.veap.block.utils.node.AnnotationExprUtil;
import org.codehaus.plexus.util.StringUtils;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Stream;

/**
 *
 */
public class ClassOrInterfaceBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ClassOrInterfaceBlockDef.class);

    public ClassOrInterfaceBlockDef() {
        super();
        super.setType("classBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_input", "classTitle"),
                new BlockCom("field_dropdown", "modeluValue"));
        this.addMessage("注解清单 %1",
                new BlockCom("input_statement", "annotations"));
        this.addMessage("%1 %2 %3 继承类 %4",
                new BlockCom("field_dropdown", "modifier"),
                new BlockCom("field_dropdown", "classType"),
                new BlockCom("field_input", "className"),
                new BlockCom("input_value", "inheritClass"));
        this.addMessage("实现API类 %1",
                new BlockCom("input_statement", "apiClasses"));
        this.addMessage("注解清单 %1",
                new BlockCom("input_statement", "annotations"));
        this.addMessage("程序正文 %1",
                new BlockCom("input_statement", "programContent"));

//        this.addAttForType("", "classTitle");
//        this.addAttForType("", "modeluValue");
        this.addAttForType("annotations", new String[]{"input_statement", "annotations"});
        this.addAttForType("MarkerAnnotationExpr", new String[]{"input_statement", "annotations"});
        this.addAttForType("modifiers", new String[]{"fields", "modifier"});
        this.addAttForType("isInterface", new String[]{"fields", "classType"});
        this.addAttForType("isInte1rface", new String[]{"fields", "inheritClass"});
        this.addAttForType("name", new String[]{"fields", "className"});
        this.addAttForType("implementedTypes", new String[]{"input_statement", "apiClasses"});
        this.addAttForType("MethodDeclaration", new String[]{"input_statement", "methods"});
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("modifiers", BindUtil.buildCondition("modifiers", true)),
                new AbstractMap.SimpleEntry<>("isInterface", "classType"),
                new AbstractMap.SimpleEntry<>("name", "className"));
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("typeParameter", false, "typeParameters", "*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("blockStmt", false, "members", "*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("extendedTypes", false, "extendedTypes", "*")),
                new AbstractMap.SimpleEntry<>("*", BindUtil.buildCondition("implementedTypes", false, "implementedTypes", "*")));
        BindUtil.registerBind(ClassOrInterfaceDeclaration.class.getSimpleName(), ClassOrInterfaceBlockDef.class.getName(), fieldsStream, statementsStream, null);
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
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        List<String> extendedTypes = NodeUtil.getNodeAttrListValue(parentNode, "extendedTypes");
        if(extendedTypes.contains(nodeStringValue)){
            fieldsJson.put("extendedTypes", "*");
        }
        List<String> implementedTypes = NodeUtil.getNodeAttrListValue(parentNode, "implementedTypes");
        if(implementedTypes.contains(nodeStringValue)){
            fieldsJson.put("implementedTypes", "*");
        }
        List<String> typeParameters = NodeUtil.getNodeAttrListValue(parentNode, "typeParameters");
        if(typeParameters.contains(nodeStringValue)){
            fieldsJson.put("typeParameters", "*");
        }
        List<String> members = NodeUtil.getNodeAttrListValue(parentNode, "members");
        if(members.contains(nodeStringValue)){
            fieldsJson.put("members", "*");
        }
        return fieldsJson;
//
//        Node parentNode = node.getParentNode().get();
//        //针对ClassOrInterfaceType下包含多个ClassOrInterfaceType情况进行扩展条件处理
//        if (node instanceof ClassOrInterfaceType && parentNode instanceof ClassOrInterfaceDeclaration) {
//            try {
//                ClassOrInterfaceType classOrInterfaceType = (ClassOrInterfaceType) node;
//                ClassOrInterfaceDeclaration classOrInterfaceDeclaration = (ClassOrInterfaceDeclaration) parentNode;
//                // 添加当前操作运算符到积木的fields中
//                JSONObject fieldsJson = new JSONObject();
//                //添加当前节点的类型到动态构建的匹配条件中
//                {
//                    String type = node.getClass().getSimpleName();
//                    if (StringUtils.isNotEmpty(type)) {
//                        fieldsJson.put("type", type);
//                    }
//                }
//                //添加当前extendedTypes到扩展条件中
//                {
//                    Object extendedTypesValue = ClassOrInterfaceTypeUtil.getExtendedTypesValue(classOrInterfaceDeclaration.getExtendedTypes());
//                    if (extendedTypesValue instanceof Object[]) {
//                        Object[] typeArgumentValuesData = (Object[]) extendedTypesValue;
//                        for (int i = 0; i < typeArgumentValuesData.length; i++) {
//                            String typeArgumentValue = typeArgumentValuesData[i].toString();
//                            if (StringUtils.isNotEmpty(typeArgumentValue) && typeArgumentValue.equals(classOrInterfaceType.getName().asString())) {
//                                fieldsJson.put("extendedTypes", "*");
//                            }
//                        }
//                    }
//                }
//                //添加当前implementedTypes到扩展条件中
//                {
//                    Object implementedTypes = ClassOrInterfaceTypeUtil.getExtendedTypesValue(classOrInterfaceDeclaration.getImplementedTypes());
//                    if (implementedTypes instanceof Object[]) {
//                        Object[] typeArgumentValuesData = (Object[]) implementedTypes;
//                        for (int i = 0; i < typeArgumentValuesData.length; i++) {
//                            String typeArgumentValue = typeArgumentValuesData[i].toString();
//                            if (StringUtils.isNotEmpty(typeArgumentValue) && typeArgumentValue.equals(classOrInterfaceType.getName().asString())) {
//                                fieldsJson.put("implementedTypes", "*");
//                            }
//                        }
//                    }
//                }
//                return fieldsJson;
//            } catch (Exception e) {
//                log.error("", e);
//            }
//        }
//        return super.buildCondition(node);
    }

    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if(StringUtils.isEmpty(model)){
            return false;
        }
        if ("class".equals(model) && node instanceof ClassOrInterfaceDeclaration && (child instanceof FieldDeclaration || child instanceof MethodDeclaration || child instanceof ConstructorDeclaration)) {
            return true;
        }
        return false;
    }


    /**
     * 从当前节点中，解析当前类的信息
     *
     * @param node
     */
    @Override
    public JSONObject collection(Node node) {
        JSONObject classObjData = new JSONObject();
        ClassOrInterfaceDeclaration classOrInterfaceDeclaration = (ClassOrInterfaceDeclaration) node;
        boolean anInterface = classOrInterfaceDeclaration.isInterface();
        NodeList<TypeParameter> typeParameters = classOrInterfaceDeclaration.getTypeParameters();                        //类型参数是 <T extends Comparable<T>>
        NodeList<ClassOrInterfaceType> extendedTypes = classOrInterfaceDeclaration.getExtendedTypes();                   //扩展的类是 BaseClass。
        NodeList<ClassOrInterfaceType> implementedTypes = classOrInterfaceDeclaration.getImplementedTypes();             //实现的接口是 ExampleInterface 和 AnotherInterface。
        String className = classOrInterfaceDeclaration.getName().asString();                                             //类名是 ExampleClass。
        EnumSet<Modifier> modifiers = classOrInterfaceDeclaration.getModifiers();                                        //修饰符是 public。
        NodeList<AnnotationExpr> annotations = classOrInterfaceDeclaration.getAnnotations();                             //注解有 @RestController 和 @RequestMapping("/example")。
        JSONArray requestMapping = BlockUtil.getAnnationInfo(annotations, "RequestMapping");
        NodeList<BodyDeclaration<?>> members = classOrInterfaceDeclaration.getMembers();//包含FieldDeclaration，MethodDeclaration
        List<MethodDeclaration> methods = classOrInterfaceDeclaration.getMethods();

        classObjData.put("className", className);//类名称
        classObjData.put("comment", null);//文件注释
        classObjData.put("programCode", null);//程序源码
        classObjData.put("programJson", null);//源码json
        classObjData.put("isInterface", anInterface);//是否接口
        classObjData.put("typeParameters", TypeParameterUtil.getStringForTypeParameter(typeParameters));//类型参数
        classObjData.put("extendTypes", ClassOrInterfaceTypeUtil.getStringForExtendedTypesValue(extendedTypes));//继承类
        classObjData.put("implementedTypes", ClassOrInterfaceTypeUtil.getStringForExtendedTypesValue(implementedTypes));//接口类
        classObjData.put("modifiers", StringUtils.join(modifiers.toArray(), ","));//修饰符
        classObjData.put("annotations", AnnotationExprUtil.getStringForAnnotationExpr(annotations));//注解清单
        if (!requestMapping.isEmpty()) {
            classObjData.put("baseReqUrl", ((JSONObject) requestMapping.get(0)).getString("value"));//请求地址
        }
        return classObjData;
    }

}
