package com.veap.block.body;

import com.github.javaparser.ast.body.AnnotationMemberDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.LocalClassDeclarationStmt;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.PrimitiveType;
import com.github.javaparser.ast.type.TypeParameter;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class AnnotationMemberBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(AnnotationMemberBlockDef.class);

    public AnnotationMemberBlockDef() {
        super();
        super.setType("annotationMemberBlock");
        super.setLeftConnection(null);
        super.setRightConnection(null);
        this.addMessage("类注解 %1 %2",
                new BlockCom("field_dropdown","annotationCode"),
                new BlockCom("field_input","annotationValue"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("comment", "methodTitle"),
                new AbstractMap.SimpleEntry<>("modifiers", BindUtil.buildCondition("modifiers", true)),
                new AbstractMap.SimpleEntry<>("name", "methodName"));

        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("returnType", false, "return","*")),
                new AbstractMap.SimpleEntry<>(PrimitiveType.class.getSimpleName(), "returnType")
        );

        BindUtil.registerBind(AnnotationMemberDeclaration.class.getSimpleName(), AnnotationMemberBlockDef.class.getName(),fieldsStream, statementsStream, null);

    }
}
