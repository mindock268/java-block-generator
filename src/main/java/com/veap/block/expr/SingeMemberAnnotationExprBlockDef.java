package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class SingeMemberAnnotationExprBlockDef extends AnnotationBlock {
    private static final Logger log = LoggerFactory.getLogger(SingeMemberAnnotationExprBlockDef.class);

    public SingeMemberAnnotationExprBlockDef() {
        super();
        super.setType("singeMemberAnnotationExprBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
//                new AbstractMap.SimpleEntry<>("name", "name"),
                new AbstractMap.SimpleEntry<>("memberValue", "value")
        );

        BindUtil.registerBind(SingleMemberAnnotationExpr.class.getSimpleName(), SingeMemberAnnotationExprBlockDef.class.getName(), fieldsStream, null, null);
    }

    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if (child instanceof Name || child instanceof StringLiteralExpr) {
            return true;
        }
        return false;
    }
}
