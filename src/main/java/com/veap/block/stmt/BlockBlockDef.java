package com.veap.block.stmt;

import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 属于容器节点，无需执行绑定
 */
public class BlockBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(BlockBlockDef.class);

    public BlockBlockDef() {
        super();
        super.setType("blockBlock");
        this.setRightConnection(null);
        this.addMessage("程序正文 %1", new BlockCom("blockStmtBlock", "programContent"));
    }

    @Override
    public void bind() {
//        BindUtil.registerBind(BlockStmt.class.getSimpleName(), BlockBlockDef.class.getName(), null, null, null);
    }
}
