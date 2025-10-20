package com.veap.block.stmt;

import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.stmt.AssertStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class AssertBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(AssertBlockDef.class);

    public AssertBlockDef() {
        super();
        super.setType("assertBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), "assertExpr"));
        BindUtil.registerBind(AssertStmt.class.getSimpleName(), AssertBlockDef.class.getName(), null, statementsStream, null);
    }

}
