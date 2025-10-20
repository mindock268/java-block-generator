package com.veap.block.stmt;

import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.CatchClause;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.expr.UnaryExprBlockDef;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.lang.model.type.UnionType;
import java.util.AbstractMap;
import java.util.stream.Stream;

public class CatchClauseBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(UnaryExprBlockDef.class);

    public CatchClauseBlockDef() {
        super();
        super.setType("catchClauseBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(Parameter.class.getSimpleName(), "inputParams"),
                new AbstractMap.SimpleEntry<>(UnionType.class.getSimpleName(), "inputParams"),
                new AbstractMap.SimpleEntry<>(BlockStmt.class.getSimpleName(), "blockStmt"));
        BindUtil.registerBind(CatchClause.class.getSimpleName(), CatchClauseBlockDef.class.getName(), null, statementsStream, null);
    }

}
