package com.veap.block.body;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.type.ArrayType;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.PrimitiveType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.BlockUtil;
import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class ParameterBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ParameterBlockDef.class);

    public ParameterBlockDef() {
        super();
        super.setType("parameterBlock");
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

                new AbstractMap.SimpleEntry<>("isVarArgs", BindUtil.buildCondition("varArgs", true)),
//                new AbstractMap.SimpleEntry<>("varArgsAnnotations", "varArgsAnnotations"),
                new AbstractMap.SimpleEntry<>("name", "paramName"));


        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(

                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),

                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), "paramType"),
                new AbstractMap.SimpleEntry<>(PrimitiveType.class.getSimpleName(), "paramType"),
                new AbstractMap.SimpleEntry<>(Byte.class.getSimpleName(), "paramType"),
                new AbstractMap.SimpleEntry<>(ArrayType.class.getSimpleName(), "paramType")
        );
        BindUtil.registerBind(Parameter.class.getSimpleName(), ParameterBlockDef.class.getName(),fieldsStream, statementsStream, null);
    }


    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if (node instanceof Parameter && (child instanceof SimpleName)) {
            return true;
        }
        return false;
    }

}
