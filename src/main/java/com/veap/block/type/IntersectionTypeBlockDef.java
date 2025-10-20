package com.veap.block.type;

import com.github.javaparser.ast.type.IntersectionType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 */
public class IntersectionTypeBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(IntersectionTypeBlockDef.class);

    public IntersectionTypeBlockDef() {
        super();
        super.setType("intersectionTypeBlock");
        super.setInputsInline(true);
        this.addMessage("获取 %1 类 ",
                new BlockCom("field_input", "classTitle"));
    }

    @Override
    public void bind(){
        BindUtil.registerBind(IntersectionType.class.getSimpleName(), IntersectionTypeBlockDef.class.getName());
    }
}
