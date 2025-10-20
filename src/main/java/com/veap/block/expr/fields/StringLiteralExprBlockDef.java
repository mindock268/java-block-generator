package com.veap.block.expr.fields;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StringLiteralExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(StringLiteralExprBlockDef.class);

    public StringLiteralExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("stringLiteralExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public JSONObject buildFields(Node node) {
        if (node instanceof StringLiteralExpr) {
            StringLiteralExpr stringLiteralExpr = (StringLiteralExpr) node;
            JSONObject jsonObject2 = new JSONObject();
            jsonObject2.put("value", "\""+stringLiteralExpr.asString()+"\"");
            return jsonObject2;
        } else {
            return super.buildFields(node);
        }
    }

    @Override
    public void bind() {
//        Stream<AbstractMap.SimpleEntry<String, String>> fieldsStream = Stream.of(
//                new AbstractMap.SimpleEntry<>("value", "value"));

        BindUtil.registerBind(StringLiteralExpr.class.getSimpleName(), StringLiteralExprBlockDef.class.getName(), null, null, null);
    }


}
