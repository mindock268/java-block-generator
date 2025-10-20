package com.veap.block.type;

import com.github.javaparser.ast.type.VarType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 */
public class VarTypeBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(VarTypeBlockDef.class);

    public VarTypeBlockDef() {
        super();
        super.setType("varTypeBlock");
        super.setInputsInline(true);
        this.addMessage("获取 %1 类 ",
                new BlockCom("field_input", "classTitle"));
    }

    @Override
    public void bind(){
        BindUtil.registerBind(VarType.class.getSimpleName(), VarTypeBlockDef.class.getName());
    }
}
