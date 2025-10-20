package com.veap.block.expr.absclass;

import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 抽象类
 */
public class LiteralBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(LiteralBlockDef.class);

    public LiteralBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("literalBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
//        BindUtil.registerBind(LiteralExpr.class.getSimpleName(), LiteralBlockDef.class.getName(), null, null, null);
    }


}
