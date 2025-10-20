package com.veap.block.expr.fields;

import com.github.javaparser.ast.expr.DoubleLiteralExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DoubleLiteralExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(DoubleLiteralExprBlockDef.class);

    public DoubleLiteralExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("doubleLiteralExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(DoubleLiteralExpr.class.getSimpleName(), DoubleLiteralExprBlockDef.class.getName(), null, null, null);
    }


}
