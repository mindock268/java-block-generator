package com.veap.block.expr.fields;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.BooleanLiteralExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BooleanLiteraLExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(BooleanLiteraLExprBlockDef.class);

    public BooleanLiteraLExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("booleanLiteralExprBlock");
        this.addMessage("真假值 %1",
                new BlockCom("field_dropdown", "booleanLiteral"));
    }

    @Override
    public JSONObject buildFields(Node node) {
        if (node instanceof BooleanLiteralExpr) {
            BooleanLiteralExpr booleanLiteralExpr = (BooleanLiteralExpr) node;
            JSONObject jsonObject2 = new JSONObject();
            jsonObject2.put("value", String.valueOf(booleanLiteralExpr.getValue()));
            return jsonObject2;
        } else {
            return super.buildFields(node);
        }
    }

    @Override
    public void bind() {
//        Stream<AbstractMap.SimpleEntry<String, String>> fieldsStream = Stream.of(
//                new AbstractMap.SimpleEntry<>("value", "value"));

        BindUtil.registerBind(BooleanLiteralExpr.class.getSimpleName(), BooleanLiteraLExprBlockDef.class.getName(), null, null, null);
    }


}
