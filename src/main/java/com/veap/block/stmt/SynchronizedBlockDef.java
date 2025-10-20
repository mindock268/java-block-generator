package com.veap.block.stmt;

import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.ThisExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.SynchronizedStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class SynchronizedBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(SynchronizedBlockDef.class);

    public SynchronizedBlockDef() {
        super();
        super.setType("synchronizedBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(ThisExpr.class.getSimpleName(), "expreExpr"),
                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "expreExpr"),
                new AbstractMap.SimpleEntry<>(BlockStmt.class.getSimpleName(), "blockStmt"),
                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "blockStmt"));
        BindUtil.registerBind(SynchronizedStmt.class.getSimpleName(), SynchronizedBlockDef.class.getName(), null, statementsStream, null);
    }

}
