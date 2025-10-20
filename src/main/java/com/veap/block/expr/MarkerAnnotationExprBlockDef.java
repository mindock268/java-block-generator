package com.veap.block.expr;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.Name;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 * javaparser体系中，注解的解析主要包括2个body类及三个expr表达式类：
 * final class AnnotationMemberDeclaration
 * final class AnnotationDeclaration
 *
 * abstract class AnnotationExpr extends Expression
 * final class MarkerAnnotationExpr extends AnnotationExpr  注解仅有名称的解析表达式
 * final class SingleMemberAnnotationExpr extends AnnotationExpr  注解仅包含一个value值的解析表达式
 * final class NormalAnnotationExpr extends AnnotationExpr  注解包含多键值对数据的解析表达式
 */
public class MarkerAnnotationExprBlockDef extends AnnotationBlock {
    private static final Logger log = LoggerFactory.getLogger(MarkerAnnotationExprBlockDef.class);

    public MarkerAnnotationExprBlockDef() {
        super();
        super.setType("markerAnnotationExprBlock");
        super.setInputsInline(true);
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
//        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
//                new AbstractMap.SimpleEntry<>("name", "name"));

        BindUtil.registerBind(MarkerAnnotationExpr.class.getSimpleName(), MarkerAnnotationExprBlockDef.class.getName(), null, null, null);
    }


    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if (child instanceof Name) {
            //函数参数已在函数积木的field中处理，这里无需重复处理，所以忽略
            return true;
        }
        return false;
    }

}
