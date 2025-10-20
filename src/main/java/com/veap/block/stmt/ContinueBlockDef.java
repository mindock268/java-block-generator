package com.veap.block.stmt;

import com.github.javaparser.ast.stmt.ContinueStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ContinueBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ContinueBlockDef.class);

    public ContinueBlockDef() {
        super();
        super.setType("continueBlock");
        this.addMessage("执行跳过");
    }

    @Override
    public void bind(){
        BindUtil.registerBind(ContinueStmt.class.getSimpleName(), ContinueBlockDef.class.getName(), null, null, null);
    }

}
