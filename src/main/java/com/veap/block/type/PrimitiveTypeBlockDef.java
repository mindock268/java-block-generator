package com.veap.block.type;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.PrimitiveType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.def.Contents;
import com.veap.block.field.BlockCom;
import com.veap.block.utils.JSONMergeUtil;
import com.veap.block.utils.NodeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 *
 */
public class PrimitiveTypeBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(PrimitiveTypeBlockDef.class);

    public PrimitiveTypeBlockDef() {
        super();
        super.setType("primitiveTypeBlock");
        super.setInputsInline(true);
        this.addMessage("获取 %1 类 ",
                new BlockCom("field_input", "classTitle"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("type", "variableType"));

        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)));

        BindUtil.registerBind(PrimitiveType.class.getSimpleName(), PrimitiveTypeBlockDef.class.getName(), fieldsStream, statementsStream, null);
    }

    @Override
    public JSONObject buildFields(Node node) {
        JSONObject blockNodeFields = super.buildFields(node);
        Object nodeValue = NodeUtil.getNodeValue(node);
        return blockNodeFields;
    }
}
