package com.veap.block.expr.fields;

import com.github.javaparser.ast.expr.TypeExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TypeExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(TypeExprBlockDef.class);

    public TypeExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("typeExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(TypeExpr.class.getSimpleName(), TypeExprBlockDef.class.getName(), null, null, null);
    }


}
