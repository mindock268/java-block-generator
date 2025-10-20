package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.veap.block.def.BlockNode;
import com.veap.block.utils.ClassNameResolver;

public abstract class AnnotationBlock extends BlockNode {

    @Override
    public JSONObject buildFields(Node node) {
        JSONObject blockNodeFields = super.buildFields(node);
        JSONObject annoNameJson = new JSONObject();
        if (node instanceof AnnotationExpr) {
            String claName = ((AnnotationExpr) node).getName().asString();
            annoNameJson.put("value", claName);
            annoNameJson.put("label", claName);
            annoNameJson.put("extValue", ClassNameResolver.findClassPackage(node, claName));
            blockNodeFields.put("annoName", annoNameJson);
        }
        return blockNodeFields;
    }

//    @Override
//    public JSONObject updateExtra(Node node, JSONObject blockCodeJson) {
//        if(node instanceof AnnotationExpr){
//            Name name = ((AnnotationExpr) node).asAnnotationExpr().getName();
//            String classPackage = ClassNameResolver.findClassPackage(node, name.asString());
//            blockCodeJson.getJSONObject(Contents.BLOCKLY_BLOCK).getJSONObject(Contents.BLOCKLY_EXTRASTATE).put("className", classPackage);
//            try {
//                Class aClass = Class.forName(classPackage);
//
//                List<Map<String, Object>> annotationAttributes = AnnotationInspector.getAnnotationAttributes(aClass);
//                String string[][] = new String[annotationAttributes.size()][2];
//                for(int i = 0 ; i< annotationAttributes.size() ; i ++){
//                    Map<String, Object> map = annotationAttributes.get(i);
//                    String namess = map.get("name").toString();
//                    string[i] = new String[]{namess, namess};
//                }
//                blockCodeJson.getJSONObject(Contents.BLOCKLY_BLOCK).getJSONObject(Contents.BLOCKLY_EXTRASTATE).put("attrs", string);
//            } catch (ClassNotFoundException e) {
//                throw new RuntimeException(e);
//            }
//        }
//        return blockCodeJson;
//    }


}
