package com.veap.block.expr.absclass;

import com.github.javaparser.ast.expr.AnnotationExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 抽象类
 */
public class AnnotationExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(AnnotationExprBlockDef.class);

    public AnnotationExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("annotationExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        BindUtil.registerBind(AnnotationExpr.class.getSimpleName(), AnnotationExprBlockDef.class.getName(), null, null, null);
    }


}
