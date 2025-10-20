package com.veap.block.expr;

import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 这属于抽象类
 */
public class ExpressionBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ExpressionBlockDef.class);

    public ExpressionBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("expressionBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
//        BindUtil.registerBind(Expression.class.getSimpleName(), ExpressionBlockDef.class.getName(), null, null, null);
    }


}
