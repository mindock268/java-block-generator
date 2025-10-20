package com.veap.block.expr;

import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 * - **描述**：表示字段访问。
 * - **支持嵌套**：字段所属对象可以是任意表达式。
 */
public class FieldAccessExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(FieldAccessExprBlockDef.class);

    public final static String testCode = "int value = obj.getChild().value; // FieldAccessExpr 的对象是 MethodCallExpr";

    public FieldAccessExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("fieldAccessExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {

        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("scope", "scopeName"),
                new AbstractMap.SimpleEntry<>("name", "fieldName"));

        Stream<AbstractMap.SimpleEntry<String, Object>> statementStream = Stream.of(
                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("scopeName", false, "scope", "*")),
                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), BindUtil.buildCondition("typeArguments", false, "typeArgument", "*")));

        BindUtil.registerBind(FieldAccessExpr.class.getSimpleName(), FieldAccessExprBlockDef.class.getName(), fieldsStream, statementStream, null);
    }


}
