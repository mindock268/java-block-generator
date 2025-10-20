package com.veap.block.type;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.TokenRange;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.Type;
import com.github.javaparser.ast.type.WildcardType;
import com.veap.block.def.Contents;
import com.veap.block.utils.*;
import org.codehaus.plexus.util.StringUtils;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Stream;

/**
 *
 */
public class ClassOrInterfaceTypeBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ClassOrInterfaceTypeBlockDef.class);

    public ClassOrInterfaceTypeBlockDef() {
        super();
        super.setType("classOrInterfaceTypeBlock");
        super.setInputsInline(true);
        this.addMessage("获取 %1 类 ",
                new BlockCom("field_input", "classTitle"));
    }

    @Override
    public void bind(){
//        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
//                new AbstractMap.SimpleEntry<>("name", "typeName"));
        /**
         * ClassOrInterfaceType Map.Entry<String,Integer>  解析为ClassOrInterfaceTypeBlockDef积木
         *     scope=Map
         *     name=Entry                                  解析为fields的typeName属性
         *     typeArguments=[String,Integer]
         * >>>>ClassOrInterfaceType                        解析为ClassOrInterfaceTypeBlockDef积木，且注入到上级的scopeName参数中，scopeName为ClassOrInterfaceTypeBlockDef积木的参数名称
         *         name=Map
         * >>>>ClassOrInterfaceType                        解析为ClassOrInterfaceTypeBlockDef积木，fields属性typeName=String
         *         name=String
         * >>>>ClassOrInterfaceType                        解析为ClassOrInterfaceTypeBlockDef积木，fields属性typeName=Integer
         *         name=Integer
         * 上述结构解析说明：
         * ClassOrInterfaceType：
         */
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(

                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("scopeName", true, "scope","*")),

                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),

                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("typeArguments", true, "typeArgument","*")),
                new AbstractMap.SimpleEntry<>(WildcardType.class.getSimpleName(), BindUtil.buildCondition("typeArguments", true, "typeArgument","*"))
        );

        BindUtil.registerBind(ClassOrInterfaceType.class.getSimpleName(), ClassOrInterfaceTypeBlockDef.class.getName(), null, statementsStream, null);
    }

    @Override
    public JSONObject buildFields(Node node){
        JSONObject blockNodeFields = super.buildFields(node);
        JSONObject typeNameJson = new JSONObject();
        if(node instanceof ClassOrInterfaceType){
            String claName = ((ClassOrInterfaceType) node).getName().asString();
            typeNameJson.put("value", claName);
            typeNameJson.put("label", claName);
            typeNameJson.put("extValue", ClassNameResolver.findClassPackage(node, claName));
            blockNodeFields.put("typeName", typeNameJson);
        }

        if(node.getTokenRange().isPresent()){
            TokenRange javaTokens = node.getTokenRange().get();
            String text = javaTokens.getEnd().getText();
            if(Objects.equals(text, ">")){
                JSONObject extraState = new JSONObject();
                extraState.put("hasArgument", String.valueOf(true));
                blockNodeFields.put(Contents.BLOCKLY_EXTRASTATE, JSONMergeUtil.merge(blockNodeFields.getJSONObject(Contents.BLOCKLY_EXTRASTATE), extraState));
                return blockNodeFields;
            }else{
                JSONObject extraState = new JSONObject();
                extraState.put("hasArgument", String.valueOf(false));
                blockNodeFields.put(Contents.BLOCKLY_EXTRASTATE, JSONMergeUtil.merge(blockNodeFields.getJSONObject(Contents.BLOCKLY_EXTRASTATE), extraState));
                return blockNodeFields;
            }
        }
        return blockNodeFields;
    }

    /**
     * 构建javaparser的act节点解析同类型节点需要的条件
     * @param node 当前处理的act节点对象
     * @return 返回值值对象类型可能为字符串或JSONOBJECT类型，值类型分为如下三种情况：
     * 1，node为null，返回null；
     * 2，node的父节点不存在、解析异常，返回当前节点的类名称；
     * 3，node的父节点存在且解析成功，返回当前节点的json结构：
     * {type:节点类名称,key:value}
     */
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
        //针对ClassOrInterfaceType下包含多个ClassOrInterfaceType情况进行扩展条件处理
        if (node instanceof ClassOrInterfaceType && parentNode instanceof ClassOrInterfaceType) {
            try{
                ClassOrInterfaceType classOrInterfaceType = (ClassOrInterfaceType) node;
                // 添加当前操作运算符到积木的fields中
                JSONObject fieldsJson = new JSONObject();
                /**
                 * 添加当前节点的类型到动态构建的匹配条件中
                 */
                {
                    String type = node.getClass().getSimpleName();
                    if(StringUtils.isNotEmpty(type)){
                        fieldsJson.put("type", type);
                    }
                }
                //根据上级act节点中scope属性值比对判断，当前子ClassOrInterfaceType属于scope，构建将当前节点添加到积木scopeName参数中的判定条件
                Object scope = ScopeUtil.getScopeValue((ClassOrInterfaceType) parentNode);
                if(scope instanceof String){
                    if(scope.toString().equals(classOrInterfaceType.getName().asString())){
                        fieldsJson.put("scope", "*");
                    }
                }
                //根据上级act节点中typeArguments属性值比对判断，当前子ClassOrInterfaceType属于typeArgument，构建将当前节点添加到积木typeArgument参数中的判定条件
                List<String> nodeAttrListValue = NodeUtil.getNodeAttrListValue(parentNode, "typeArguments");
                if(nodeAttrListValue.contains(classOrInterfaceType.asString())){
                    fieldsJson.put("typeArgument", "*");
                }
//                Object typeArgumentValues = TypeArgumentUtil.getTypeArgumentValue((ClassOrInterfaceType) parentNode);
//                if(typeArgumentValues instanceof Object[]){
//                    Object[] typeArgumentValuesData = (Object[]) typeArgumentValues;
//                    for(int i = 0 ; i < typeArgumentValuesData.length ; i ++){
//                        String typeArgumentValue = typeArgumentValuesData[i].toString();
//                        String classValue = classOrInterfaceType.asString();
//                        if(StringUtils.isNotEmpty(typeArgumentValue) && typeArgumentValue.equals(classValue)){
//
//                        }
//                    }
//                }
                return fieldsJson;
            }catch (Exception e){
                log.error("构建javaparser的act节点解析同类型节点需要的条件异常", e);
            }
        }
        return super.buildCondition(node);
    }
}
