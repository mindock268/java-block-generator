package com.veap.block.expr.fields;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class IntegerLiteralExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(IntegerLiteralExprBlockDef.class);

    public IntegerLiteralExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("integerLiteralExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public JSONObject buildFields(Node node) {
        if (node instanceof IntegerLiteralExpr) {
            IntegerLiteralExpr integerLiteralExpr = (IntegerLiteralExpr) node;
            JSONObject jsonObject2 = new JSONObject();
            jsonObject2.put("value", integerLiteralExpr.getValue());
            return jsonObject2;
        } else {
            return super.buildFields(node);
        }
    }

    @Override
    public void bind() {
//        Stream<AbstractMap.SimpleEntry<String, String>> fieldsStream = Stream.of(
//                new AbstractMap.SimpleEntry<>("value", "value"));

        BindUtil.registerBind(IntegerLiteralExpr.class.getSimpleName(), IntegerLiteralExprBlockDef.class.getName(), null, null, null);
    }


}
