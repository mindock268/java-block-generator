package com.veap.block.expr.fields;

import com.github.javaparser.ast.expr.CharLiteralExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CharLiteralExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(CharLiteralExprBlockDef.class);

    public CharLiteralExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("charLiteralExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(CharLiteralExpr.class.getSimpleName(), CharLiteralExprBlockDef.class.getName(), null, null, null);
    }


}
