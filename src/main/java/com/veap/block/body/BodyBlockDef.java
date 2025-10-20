package com.veap.block.body;

import com.github.javaparser.ast.body.AnnotationMemberDeclaration;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BodyBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(BodyBlockDef.class);

    public BodyBlockDef() {
        super();
        super.setType("annotationMemberBlock");
        super.setLeftConnection(null);
        super.setRightConnection(null);
        this.addMessage("类注解 %1 %2",
                new BlockCom("field_dropdown","annotationCode"),
                new BlockCom("field_input","annotationValue"));
    }

    @Override
    public void bind(){
//        BindUtil.registerBind(AnnotationMemberDeclaration.class.getSimpleName(), BodyBlockDef.class.getName(),null, null, null);

    }
}
