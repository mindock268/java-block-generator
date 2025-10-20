package com.veap.block.expr;

import com.github.javaparser.ast.expr.ArrayInitializerExpr;
import com.github.javaparser.ast.expr.CastExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.lang.model.type.PrimitiveType;
import java.util.AbstractMap;
import java.util.stream.Stream;

public class ArrayInitializerExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ArrayInitializerExprBlockDef.class);

    public ArrayInitializerExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("arrayInitializerExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", "initValue")
        );

        BindUtil.registerBind(ArrayInitializerExpr.class.getSimpleName(), ArrayInitializerExprBlockDef.class.getName(), null, statementsStream, null);
    }


}
