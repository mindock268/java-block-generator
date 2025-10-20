package com.veap.block.stmt;

import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.stmt.ThrowStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class ThrowBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ThrowBlockDef.class);

    public ThrowBlockDef() {
        super();
        super.setType("throwBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", "throwBlockExpr")
        );
        BindUtil.registerBind(ThrowStmt.class.getSimpleName(), ThrowBlockDef.class.getName(), null, statementsStream, null);
    }

}
