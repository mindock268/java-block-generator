package com.veap.block.body;

import com.github.javaparser.ast.body.FieldDeclaration;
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

import java.util.AbstractMap;
import java.util.stream.Stream;


public class FieldBlockDef extends BlockNode {

    public FieldBlockDef() {
        super();
        super.setType("fieldBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown","OBJECT_TYPE"),
                new BlockCom("field_input","OBJECT_NAME"));
        this.addAttForType("MarkerAnnotationExpr", new String[]{"input_statement","annotations"});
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
        BindUtil.registerBind(FieldDeclaration.class.getSimpleName(), FieldBlockDef.class.getName(), fieldsStream, statementsStream, null);
    }


}
