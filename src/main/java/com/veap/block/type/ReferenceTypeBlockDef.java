package com.veap.block.type;

import com.github.javaparser.ast.type.ReferenceType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 */
public class ReferenceTypeBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ReferenceTypeBlockDef.class);

    public ReferenceTypeBlockDef() {
        super();
        super.setType("referenceTypeBlock");
        super.setInputsInline(true);
        this.addMessage("获取 %1 类 ",
                new BlockCom("field_input", "classTitle"));
    }

    @Override
    public void bind(){
        BindUtil.registerBind(ReferenceType.class.getSimpleName(), ReferenceTypeBlockDef.class.getName());
    }
}
