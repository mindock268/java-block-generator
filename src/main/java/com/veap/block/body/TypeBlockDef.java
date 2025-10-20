package com.veap.block.body;

import com.github.javaparser.ast.body.TypeDeclaration;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TypeBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(TypeBlockDef.class);

    public TypeBlockDef() {
        super();
        super.setType("typeBlock");
        super.setLeftConnection(null);
        super.setRightConnection(null);
        this.addMessage("类注解 %1 %2",
                new BlockCom("field_dropdown","annotationCode"),
                new BlockCom("field_input","annotationValue"));
    }

    @Override
    public void bind(){
        BindUtil.registerBind(TypeDeclaration.class.getSimpleName(), TypeBlockDef.class.getName(),null, null, null);

    }
}
