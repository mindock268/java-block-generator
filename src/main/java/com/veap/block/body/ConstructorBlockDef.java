package com.veap.block.body;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.ExplicitConstructorInvocationStmt;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.TypeParameter;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class ConstructorBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ConstructorBlockDef.class);

    public ConstructorBlockDef() {
        super();
        super.setType("constructorBlock");
        super.setLeftConnection(null);
        super.setRightConnection(null);
        this.addMessage("类注解 %1 %2",
                new BlockCom("field_dropdown","annotationCode"),
                new BlockCom("field_input","annotationValue"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("modifiers", BindUtil.buildCondition("modifiers", true)),
                new AbstractMap.SimpleEntry<>("name", "methodName"),
                new AbstractMap.SimpleEntry<>("thrownExceptions", "throws"),
                new AbstractMap.SimpleEntry<>("parameters", "inputParams"));
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(TypeParameter.class.getSimpleName(), "typeParameter"),
                new AbstractMap.SimpleEntry<>(Parameter.class.getSimpleName(), "inputParams"),
                new AbstractMap.SimpleEntry<>(ExplicitConstructorInvocationStmt.class.getSimpleName(), "blockStmt"),
                new AbstractMap.SimpleEntry<>(BlockStmt.class.getSimpleName(), "blockStmt")

        );
        BindUtil.registerBind(ConstructorDeclaration.class.getSimpleName(), ConstructorBlockDef.class.getName(),fieldsStream, statementsStream, null);
    }

}
