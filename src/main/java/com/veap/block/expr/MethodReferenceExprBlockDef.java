package com.veap.block.expr;

import com.github.javaparser.ast.expr.MethodReferenceExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MethodReferenceExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(MethodReferenceExprBlockDef.class);

    public MethodReferenceExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("methodReferenceExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(MethodReferenceExpr.class.getSimpleName(), MethodReferenceExprBlockDef.class.getName(), null, null, null);
    }


}
