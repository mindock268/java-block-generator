package com.veap.block.stmt;

import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.UnaryExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.expr.UnaryExprBlockDef;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 "       for (int i = 0; i < 5; i++) {\n" +
 "            System.out.println(\"Iteration \" + i);\n" +
 "        }\n" +
 "       for (;;) {\n" +
 "            System.out.println(\"This loop runs forever.\");\n" +
 "        }\n" +
 "       for (Iterator<String> iterator = list.iterator(); iterator.hasNext(); ) {\n" +
 "            String element = iterator.next();\n" +
 "            System.out.println(\"Element: \" + element);\n" +
 "        }\n" +
 */
public class ForBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(UnaryExprBlockDef.class);

    public ForBlockDef() {
        super();
        super.setType("forBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(VariableDeclarationExpr.class.getSimpleName(), "forInitialization"),
                new AbstractMap.SimpleEntry<>(BinaryExpr.class.getSimpleName(), "forCompare"),
                new AbstractMap.SimpleEntry<>(MethodCallExpr.class.getSimpleName(), "forCompare"),
                new AbstractMap.SimpleEntry<>(UnaryExpr.class.getSimpleName(), "forUpdate"),
                new AbstractMap.SimpleEntry<>(BlockStmt.class.getSimpleName(), "blockStmt"));
        BindUtil.registerBind(ForStmt.class.getSimpleName(), ForBlockDef.class.getName(), null, statementsStream, null);
    }

}
