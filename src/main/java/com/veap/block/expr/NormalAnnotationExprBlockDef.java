package com.veap.block.expr;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.MemberValuePair;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

public class NormalAnnotationExprBlockDef extends AnnotationBlock {
    private static final Logger log = LoggerFactory.getLogger(NormalAnnotationExprBlockDef.class);

    public NormalAnnotationExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("normalAnnotationExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        /**
         * "fields": {
         * 				"annoName": {
         * 					"value": "PostMapping",
         * 					"label": "PostMapping",
         * 					"extValue": "org.springframework.web.bind.annotation"
         *                          }
         *            }
         */
//        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
//                new AbstractMap.SimpleEntry<>("name", "annoName")
//        );

        Stream<AbstractMap.SimpleEntry<String, Object>> statementStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MemberValuePair.class.getSimpleName(), "annoValues")
        );
        BindUtil.registerBind(NormalAnnotationExpr.class.getSimpleName(), NormalAnnotationExprBlockDef.class.getName(), null, statementStream, null);
    }


    @Override
    public Boolean ingore(String model, Node node, Node child) {
        if (child instanceof NameExpr) {
            return true;
        }
        return false;
    }

}
