package com.veap.block.expr;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.SimpleName;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class NameExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(NameExprBlockDef.class);

    public NameExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("nameExprBlock");
        this.addMessage(" %1 ",
                new BlockCom("field_input", "name"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("name", "name"));

        BindUtil.registerBind(NameExpr.class.getSimpleName(), NameExprBlockDef.class.getName(), fieldsStream, null, null);
    }


    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if (child instanceof SimpleName) {
            return true;
        }
        return false;
    }

}
