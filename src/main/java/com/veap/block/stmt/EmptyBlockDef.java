package com.veap.block.stmt;

import com.github.javaparser.ast.stmt.EmptyStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmptyBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(EmptyBlockDef.class);

    public EmptyBlockDef() {
        super();
        super.setType("emptyBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(EmptyStmt.class.getSimpleName(), EmptyBlockDef.class.getName(), null, null, null);
    }

}
