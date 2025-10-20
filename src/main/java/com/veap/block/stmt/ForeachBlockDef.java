package com.veap.block.stmt;

import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.ForeachStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.expr.UnaryExprBlockDef;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 *

 "       for (Map.Entry<String, Integer> entry : map.entrySet()) {\n" +
 "            System.out.println(entry.getKey() + \" = \" + entry.getValue());\n" +
 "        }\n" +
 */
public class ForeachBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(UnaryExprBlockDef.class);

    public ForeachBlockDef() {
        super();
        super.setType("foreachBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(VariableDeclarationExpr.class.getSimpleName(), "foreachInitialization"),
                new AbstractMap.SimpleEntry<>(NameExpr.class.getSimpleName(), "foreachIterable"),
                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "foreachIterable"),
                new AbstractMap.SimpleEntry<>(BlockStmt.class.getSimpleName(), "blockStmt"));
        BindUtil.registerBind(ForeachStmt.class.getSimpleName(), ForeachBlockDef.class.getName(), null, statementsStream, null);
    }

}
