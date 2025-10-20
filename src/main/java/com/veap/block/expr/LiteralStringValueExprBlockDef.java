package com.veap.block.expr;

import com.github.javaparser.ast.expr.LiteralStringValueExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LiteralStringValueExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(LiteralStringValueExprBlockDef.class);

    public LiteralStringValueExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("literalStringValueExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(LiteralStringValueExpr.class.getSimpleName(), LiteralStringValueExprBlockDef.class.getName(), null, null, null);
    }


}
