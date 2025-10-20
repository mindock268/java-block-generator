package com.veap.block.stmt;

import com.github.javaparser.ast.stmt.BreakStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BreakBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(BreakBlockDef.class);

    public BreakBlockDef() {
        super();
        super.setType("breakBlock");
        this.addMessage("强制中断");
    }

    @Override
    public void bind() {
        BindUtil.registerBind(BreakStmt.class.getSimpleName(), BreakBlockDef.class.getName(), null, null, null);
    }

}
