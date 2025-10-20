package com.veap.block.stmt;

import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.stmt.LocalClassDeclarationStmt;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.lang.model.type.PrimitiveType;
import java.util.AbstractMap;
import java.util.stream.Stream;

public class LocalClassDeclarationBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(LocalClassDeclarationBlockDef.class);

    public LocalClassDeclarationBlockDef() {
        super();
        super.setType("breakBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("modifiers", BindUtil.buildCondition("modifiers", false)),
                new AbstractMap.SimpleEntry<>("name", "annoName"));

        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(PrimitiveType.class.getSimpleName(), "annoType"),
                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), "annoType"));
        BindUtil.registerBind(LocalClassDeclarationStmt.class.getSimpleName(), LocalClassDeclarationBlockDef.class.getName(), fieldsStream, statementsStream, null);
    }

}
