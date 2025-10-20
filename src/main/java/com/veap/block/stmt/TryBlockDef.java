package com.veap.block.stmt;

import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.TryStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.expr.UnaryExprBlockDef;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class TryBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(UnaryExprBlockDef.class);

    public TryBlockDef() {
        super();
        super.setType("tryBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
    }


    /**
     * 处理的java语句：int a = 10；在该语句场景下ExpressionStmt为空容器，需要递归处理下级的VariableDeclarationExpr节点类；
     * 解析结构：
     * TryStmt
     * >>BlockStmt
     * >>CatchClause
     * >>>>Parameter 分2种类型：UnionType（ArithmeticException | IOException e），ClassOrInterfaceType（GitAPIException e）
     * >>>>BlockStmt
     */
    @Override
    public void bind(){
        //todo 晚点在完善
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(VariableDeclarationExpr.class.getSimpleName(), "paramName"),
                new AbstractMap.SimpleEntry<>(CatchClause.class.getSimpleName(), "catchClause"),
                new AbstractMap.SimpleEntry<>(BlockStmt.class.getSimpleName(), "blockStmt"));
        BindUtil.registerBind(TryStmt.class.getSimpleName(), TryBlockDef.class.getName(), null, statementsStream, null);
    }

}
