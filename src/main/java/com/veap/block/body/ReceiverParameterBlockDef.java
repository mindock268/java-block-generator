package com.veap.block.body;

import com.github.javaparser.ast.body.ReceiverParameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.type.ArrayType;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.PrimitiveType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class ReceiverParameterBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ReceiverParameterBlockDef.class);

    public ReceiverParameterBlockDef() {
        super();
        super.setType("receiverParameterBlock");
        super.setLeftConnection(null);
        super.setRightConnection(null);
        this.addMessage("类注解 %1 %2",
                new BlockCom("field_dropdown","annotationCode"),
                new BlockCom("field_input","annotationValue"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("modifiers", BindUtil.buildCondition("modifiers", true)));
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(PrimitiveType.class.getSimpleName(), "variable"),
                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), "variable"),
                new AbstractMap.SimpleEntry<>(ArrayType.class.getSimpleName(), "variable"),
                new AbstractMap.SimpleEntry<>(VariableDeclarator.class.getSimpleName(), "variable"));
        BindUtil.registerBind(ReceiverParameter.class.getSimpleName(), ReceiverParameterBlockDef.class.getName(),fieldsStream, statementsStream, null);

    }
}
