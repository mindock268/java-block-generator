package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.*;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.def.Contents;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.ClassNameResolver;
import com.veap.block.utils.JSONMergeUtil;
import com.veap.block.utils.java.AnnotationInspectorUtil;
import com.veap.block.utils.java.AnnotationVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class MemberValuePairBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(MemberValuePairBlockDef.class);

    public MemberValuePairBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("memberValuePairBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        /**
         * "fields": {
         * 							"pairName": {
         * 								"value": "value",
         * 								"label": "value",
         * 								"extValue": "String[]"
         *                                      },
         * 							"pairValue": "ssss"
         *                }
         */
//        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
//                new AbstractMap.SimpleEntry<>("name", "pairName"));

        Stream<AbstractMap.SimpleEntry<String, Object>> statementStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", "pairValue")
        );
        BindUtil.registerBind(MemberValuePair.class.getSimpleName(), MemberValuePairBlockDef.class.getName(), null, statementStream, null);
    }

    @Override
    public JSONObject buildFields(Node node) {
        JSONObject blockNodeFields = super.buildFields(node);
        if (node instanceof MemberValuePair) {
            MemberValuePair memberValuePair = (MemberValuePair) node;

            String paramName = memberValuePair.getName().asString();
            JSONObject annoNameJson = new JSONObject();
            annoNameJson.put("value", paramName);
            annoNameJson.put("label", paramName);
            if(memberValuePair.getValue().isStringLiteralExpr()){
                annoNameJson.put("extValue", "String");
            }else{
                annoNameJson.put("extValue", "Input");
            }
            blockNodeFields.put("pairName", annoNameJson);

            JSONObject extraState = new JSONObject();
            if (node.getParentNode().isPresent()) {
                NormalAnnotationExpr normalAnnotationExpr = (NormalAnnotationExpr) node.getParentNode().get();
                String annoClassName = normalAnnotationExpr.getName().asString();
                String packagePath = ClassNameResolver.findClassPackage(node, annoClassName);
                List<AnnotationVO> annotationAttrArrPackage1 = AnnotationInspectorUtil.getAnnotationAttrArrPackage1(packagePath, annoClassName);
                for (AnnotationVO annotation : annotationAttrArrPackage1) {
                    if (Objects.equals(annotation.getValue(), paramName)) {
                        extraState.put("currentNameType", annotation.getStype());
                    }
                }
            }
            if(memberValuePair.getValue().isStringLiteralExpr()){
                extraState.put("currentValueType", "String");
                extraState.put("pairValueCount", 1);
            }else{
                extraState.put("currentValueType", "Input");
                extraState.put("pairValueCount", 0);
            }
            Expression value = memberValuePair.getValue();
            if(value.isStringLiteralExpr()){
                blockNodeFields.put("pairValue", memberValuePair.getValue().toStringLiteralExpr().get().toString());
            }
            blockNodeFields.put(Contents.BLOCKLY_EXTRASTATE, JSONMergeUtil.merge(extraState, blockNodeFields.getJSONObject(Contents.BLOCKLY_EXTRASTATE)));
        }
        return blockNodeFields;
    }

    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if (child instanceof SimpleName || child instanceof StringLiteralExpr) {
            return true;
        }
        return false;
    }

}
