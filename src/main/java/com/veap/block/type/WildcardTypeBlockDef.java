package com.veap.block.type;

import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.WildcardType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class WildcardTypeBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(WildcardTypeBlockDef.class);

    public WildcardTypeBlockDef() {
        super();
        super.setType("wildcardTypeBlock");
        super.setInputsInline(true);
        this.addMessage("获取 %1 类 ",
                new BlockCom("field_input", "classTitle"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(

                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), "extendedType"),

                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", false)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", false)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true))

//                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("superType", false, "typeArgument","*")),
        );
        BindUtil.registerBind(WildcardType.class.getSimpleName(), WildcardTypeBlockDef.class.getName(), null, statementsStream, null);
    }
}
