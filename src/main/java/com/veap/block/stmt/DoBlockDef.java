package com.veap.block.stmt;

import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.BooleanLiteralExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.DoStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.expr.UnaryExprBlockDef;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class DoBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(UnaryExprBlockDef.class);

    public DoBlockDef() {
        super();
        super.setType("doBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), "doCondition"),
                new AbstractMap.SimpleEntry<>(BooleanLiteralExpr.class.getSimpleName(), "doCondition"),
                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "doCondition"),
                new AbstractMap.SimpleEntry<>(BlockStmt.class.getSimpleName(), "blockStmt"));
        BindUtil.registerBind(DoStmt.class.getSimpleName(), DoBlockDef.class.getName(), null, statementsStream, null);
    }

}
