package com.veap.block.expr;

import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class ClassExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ClassExprBlockDef.class);

    public ClassExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("classExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementStream = Stream.of(
                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), "className"));

        BindUtil.registerBind(ClassExpr.class.getSimpleName(), ClassExprBlockDef.class.getName(), null, statementStream, null);
    }


}
