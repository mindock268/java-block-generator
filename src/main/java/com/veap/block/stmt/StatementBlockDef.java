package com.veap.block.stmt;

import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 属于语句的容器节点，无需绑定
 */
public class StatementBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(StatementBlockDef.class);

    public StatementBlockDef() {
        super();
        super.setType("breakBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
//        BindUtil.registerBind(Statement.class.getSimpleName(), StatementBlockDef.class.getName(), null, null, null);
    }

}
