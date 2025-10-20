package com.veap.block.body;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.type.*;
import com.veap.block.def.Contents;
import com.veap.block.utils.*;
import com.veap.block.utils.node.AnnotationExprUtil;
import org.codehaus.plexus.util.StringUtils;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Stream;


public class MethodBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(MethodBlockDef.class);

    public MethodBlockDef() {
        super();
        super.setType("methodBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 服务 %2  开启远程调用 %3", new BlockCom("field_input", "methodTitle"), new BlockCom("input_value", "modeluValue"), new BlockCom("field_checkbox", "isMicro"));
        this.addMessage("注解清单 %1", new BlockCom("input_statement", "annotations"));
        this.addMessage("%1 %2 %3 注册服务 %4", new BlockCom("input_value", "modifier"), new BlockCom("input_value", "returnType"), new BlockCom("field_input", "methodName"), new BlockCom("field_checkbox", "isRegister"));
        this.addMessage("入参 %1", new BlockCom("input_statement", "inputParams"));
        this.addMessage("程序正文 %1", new BlockCom("input_statement", "programContent"));
        this.addMessage("返回信息 %1", new BlockCom("input_value", "returnParam"));
        /**
         * field开头的属于属性；
         * input开头的属于子积木；
         * 从如上数据中可以获取到：
         * 1，有哪些属性需要处理；
         * 2，有哪些子积木需要处理；
         * 属性通用处理资料信息：
         * 1，属性通过act节点属性处理方式：属性名称，解析方式；
         * 2，属性通过child节点处理：属性的xpath树结构，解析方式；
         *
         * 子积木通用处理资料：
         * 1，积木所绑定的积木编码；
         * 2，如果属性获取数据，如上；
         * 3，如果child节点处理，如上；
         */

        this.addAttForType("annotations", new String[]{"input_statement", "annotations"});
        this.addAttForType("MarkerAnnotationExpr", new String[]{"input_statement", "annotations"});
    }


    /**
     * 配置函数定义积木的映射
     */
    @Override
    public void bind() {
        /**
         * methodTitle 函数中文标题
         * isMicro 是否启用微服务调用
         * methodName 函数名称
         * isRegister 是否注册为API服务调用
         */
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
//                new AbstractMap.SimpleEntry<>("comment", "methodTitle"),
                new AbstractMap.SimpleEntry<>("modifiers", BindUtil.buildCondition("modifiers", true)),
                new AbstractMap.SimpleEntry<>("name", "methodName"));
        /**
         * modeluValue：所属的类，属于单级积木
         * annotations：注解清单，属于多级并联积木；在MethodDeclaration对象中可直接获取；也可以通过childNodes获取；
         * modifier：修饰符，属于多级嵌套积木；只能通过MethodDeclaration对象中获取；
         * returnType：函数返回值类型，属于多级嵌套积木；只能通过MethodDeclaration对象中获取；
         * inputParams：函数入参集合，属于多级并联积木；只能通过MethodDeclaration对象中获取；
         * programContent：函数正文积木集合；只能通过childNodes获取；
         * returnParam：函数返回语句，属于多级自由编程积木；只能通过childNodes获取；
         */
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),

                new AbstractMap.SimpleEntry<>(Parameter.class.getSimpleName(), "inputParams"),

                new AbstractMap.SimpleEntry<>(TypeParameter.class.getSimpleName(), BindUtil.buildCondition("typeParameter", true)),

                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("thrownExceptions", true, "exception","*")),

                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("returnType", true , "return","*")),
                new AbstractMap.SimpleEntry<>(PrimitiveType.class.getSimpleName(), BindUtil.buildCondition("returnType", true)),
                new AbstractMap.SimpleEntry<>(ArrayType.class.getSimpleName(), BindUtil.buildCondition("returnType", true)),

                new AbstractMap.SimpleEntry<>(BlockStmt.class.getSimpleName(), "blockStmt"),
                new AbstractMap.SimpleEntry<>(VariableDeclarationExpr.class.getSimpleName(), "blockStmt"),
                new AbstractMap.SimpleEntry<>(VariableDeclarator.class.getSimpleName(), "blockStmt"),
                new AbstractMap.SimpleEntry<>(AssignExpr.class.getSimpleName(), "blockStmt")
        );
        BindUtil.registerBind(MethodDeclaration.class.getSimpleName(), MethodBlockDef.class.getName(), fieldsStream, statementsStream, null);
    }


    @Override
    public Object buildCondition(Node node){
        if(null == node){
            return null;
        }
        //如果当前节点不存在父级，直接调用基类实现，返回当前节点的类名称
        if(!node.getParentNode().isPresent()){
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
        String parentNodeTypeValue = NodeUtil.getNodeAttrStringValue(parentNode, "type");
        String parentNodeRightValue = NodeUtil.getNodeAttrStringValue(parentNode, "value");
        List<String> thrownExceptions = NodeUtil.getNodeAttrListValue(parentNode, "thrownExceptions");
        String nodeStringValue = NodeUtil.getNodeStringValue(node);
        if (Objects.equals(parentNodeTypeValue, nodeStringValue)) {
            fieldsJson.put("return", "*");
        }
        if (Objects.equals(parentNodeRightValue, nodeStringValue)) {
            fieldsJson.put("right", "*");
        }
        if(thrownExceptions.contains(nodeStringValue)){
            fieldsJson.put("exception", "*");
        }
        return fieldsJson;
    }


    /**
     * 构建函数积木的fields参数Json
     * 主要包括如下属性：
     * methodTitle 函数中文标题
     * isMicro 是否启用微服务调用
     * methodName 函数名称
     * isRegister 是否注册为API服务调用
     *
     * @param node
     * @return
     */
    @Override
    public JSONObject buildFields(Node node) {
        JSONObject blockNodeFields = super.buildFields(node);
        JSONObject extraState = new JSONObject();
        extraState.put("hasBlockStmt", NodeUtil.childHasTargetNode(node, BlockStmt.class.getSimpleName()));
        blockNodeFields.put(Contents.BLOCKLY_EXTRASTATE, JSONMergeUtil.merge(blockNodeFields.getJSONObject(Contents.BLOCKLY_EXTRASTATE), extraState));
        return blockNodeFields;
    }

    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if ("method".equals(model) && node instanceof MethodDeclaration && child instanceof SimpleName) {
            //函数参数已在函数积木的field中处理，这里无需重复处理，所以忽略
            return true;
        }
        return false;
    }


    /**
     * 从当前节点中，解析当前函数的信息
     *
     * @param node
     */
    @Override
    public JSONObject collection(Node node) {
        JSONObject methodObjData = new JSONObject();
        MethodDeclaration methodDeclaration = (MethodDeclaration) node;
        String methodType = methodDeclaration.getType().asString();//函数返回类型
        EnumSet<Modifier> modifiers = methodDeclaration.getModifiers();//函数修饰符数组
        String methodName = methodDeclaration.getName().asString();//函数名称
        NodeList<TypeParameter> typeParameters = methodDeclaration.getTypeParameters();
        NodeList<Parameter> parameters = methodDeclaration.getParameters();//函数参数
        NodeList<AnnotationExpr> annotations = methodDeclaration.getAnnotations();//函数标注数组
        JSONArray requestMapping = BlockUtil.getAnnationInfo(annotations, "RequestMapping");
        JSONArray RequiresPermissions = BlockUtil.getAnnationInfo(annotations, "RequiresPermissions");
        annotations.forEach(item -> {
            String annotationName = item.getNameAsString().toLowerCase();
            if (annotationName.equals("RequestMapping".toLowerCase()) || annotationName.equals("PostMapping".toLowerCase())) {
                SingleMemberAnnotationExpr singleMemberAnnotationExpr = (SingleMemberAnnotationExpr) item;
                System.out.println("接口请求方式：" + singleMemberAnnotationExpr.getName().toString());
                System.out.println("接口请求地址：" + singleMemberAnnotationExpr.getMemberValue().toString());
            }
        });

        collectionClass(node);

        methodObjData.put("title", methodName);//接口标题
//        methodObjData.put("apiType", className);//列表接口/新增/编辑/新增+编辑/删除/排序/自定义
//        methodObjData.put("apiGroup", className);//controller/service/impl/dao/mapper
        methodObjData.put("programCode", BlockUtil.printSourceCode(node));//程序源码
//        methodObjData.put("programJson", className);//源码json
//        methodObjData.put("cacheType", className);//redis，memcache
//        methodObjData.put("cacheModel", className);//单主键/联合主键/自定义
//        methodObjData.put("logCode", className);//接口标题
        if (!requestMapping.isEmpty()) {
            methodObjData.put("reqUrl", ((JSONObject) requestMapping.get(0)).getString("value"));//请求地址
            methodObjData.put("reqType", ((JSONObject) requestMapping.get(0)).getString("name"));//GetMapping
        }
        if (!RequiresPermissions.isEmpty()) {
            methodObjData.put("permissValue", ((JSONObject) RequiresPermissions.get(0)).getString("value"));//权限字符
        }
//        methodObjData.put("permissLevel", className);//权限等级
//        methodObjData.put("permissScope", className);//DataScope
        methodObjData.put("modifiers", StringUtils.join(modifiers.toArray(), ","));//访问修饰符
        methodObjData.put("returnType", methodType);//AjaxResult
        methodObjData.put("name", methodName);//接口标题
        methodObjData.put("parameters", parameters.toString());//接口参数
        methodObjData.put("staticValue", methodDeclaration.isStatic());//是否为静态函数
//        methodObjData.put("isEncrypt", className);//加密接口
        methodObjData.put("typeArguments", TypeParameterUtil.getStringForTypeParameter(typeParameters));//返回值类
        methodObjData.put("typeParameters", TypeParameterUtil.getStringForTypeParameter(typeParameters));//类型参数
//        methodObjData.put("throwExceptions", className);//异常类型
        methodObjData.put("receiverParameter", parameters.toString());//接收参数
        methodObjData.put("annotations", AnnotationExprUtil.getStringForAnnotationExpr(annotations));//注解参数
        return methodObjData;
    }

    private void collectionClass(Node node) {
        Node topNode = gotoTopNode(node);
        System.out.println("顶级类名称：" + topNode.getClass().getSimpleName());
        {
            // 获取当前类的import数据列表
            List<Node> nodeList = new ArrayList<>();
            collectionTargetInfo(topNode, "ImportDeclaration", nodeList);
            List<JSONObject> jsonObjects = collectionDataInfo(nodeList);
            System.out.println("ImportDeclaration=" + JSON.toJSONString(jsonObjects));
        }
        {
            // 获取当前类中所有需要import才能编译的类型列表，暂不可用
//            List<Node> nodeList = new ArrayList<>();
//            collectionTargetsInfo(topNode, new String[]{"SingleMemberAnnotationExpr", "MarkerAnnotationExpr", "VariableDeclarator", "ClassOrInterfaceType", "FieldDeclaration", "MethodDeclaration"}, nodeList);
//            List<JSONObject> jsonObjects = collectionDataInfo2(nodeList);
//            System.out.println("ClassOrInterfaceType="+JSON.toJSONString(jsonObjects));
//            System.out.println("ClassOrInterfaceType=");
        }
    }

    /**
     * 递归查找当前节点的顶级节点
     *
     * @param node
     * @return
     */
    private Node gotoTopNode(Node node) {
        if (!node.getParentNode().isPresent()) {
            return node;
        }
        return gotoTopNode(node.getParentNode().get());
    }

    /**
     * 从整个ACT树中查找指定类型的节点
     *
     * @param node
     * @param className
     * @param nodeList
     */
    public void collectionTargetInfo(Node node, String className, List<Node> nodeList) {
        String nodeType = node.getClass().getSimpleName();
        if (nodeType.equals(className)) {
            nodeList.add(node);
        }
        for (Node child : node.getChildNodes()) {
            // 递归处理子节点，生成 JSON
            collectionTargetInfo(child, className, nodeList);
        }
    }

    /**
     * 从整个ACT树中查找指定类型数组的节点
     *
     * @param node
     * @param className
     * @param nodeList
     */
    public void collectionTargetsInfo(Node node, String[] className, List<Node> nodeList) {
        String nodeType = node.getClass().getSimpleName();
        for (String str : className) {
            if (nodeType.equals(str)) {
                nodeList.add(node);
            }
        }
        for (Node child : node.getChildNodes()) {
            // 递归处理子节点，生成 JSON
            collectionTargetsInfo(child, className, nodeList);
        }
    }

    /**
     * 获取指定类型ACT节点数组的name值
     *
     * @param nodeList
     * @return
     */
    public List<JSONObject> collectionDataInfo(List<Node> nodeList) {
        List<JSONObject> jsonObjects = new ArrayList<>();
        for (Node node : nodeList) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("name", ((ImportDeclaration) node).getName().asString());
            jsonObjects.add(jsonObject);
        }
        return jsonObjects;
    }

    public List<JSONObject> collectionDataInfo2(List<Node> nodeList) {
        List<JSONObject> jsonObjects = new ArrayList<>();
        for (Node node : nodeList) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("name", ((ClassOrInterfaceType) node).getName().asString());
            jsonObjects.add(jsonObject);
        }
        return jsonObjects;
    }


}
