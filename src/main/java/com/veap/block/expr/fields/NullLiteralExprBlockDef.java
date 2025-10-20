package com.veap.block.expr.fields;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.BooleanLiteralExpr;
import com.github.javaparser.ast.expr.NullLiteralExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NullLiteralExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(NullLiteralExprBlockDef.class);

    public NullLiteralExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("nullLiteralExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(NullLiteralExpr.class.getSimpleName(), NullLiteralExprBlockDef.class.getName(), null, null, null);
    }

//
//    @Override
//    public JSONObject buildFields(Node node) {
//        if (node instanceof NullLiteralExpr) {
//            NullLiteralExpr nullLiteralExpr = (NullLiteralExpr) node;
//            JSONObject jsonObject2 = new JSONObject();
//            jsonObject2.put("value", nullLiteralExpr.);
//            return jsonObject2;
//        } else {
//            return super.buildFields(node);
//        }
//    }

}
