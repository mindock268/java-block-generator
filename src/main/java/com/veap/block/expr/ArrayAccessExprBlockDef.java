package com.veap.block.expr;

import com.github.javaparser.ast.expr.ArrayAccessExpr;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 * - **描述**：表示数组元素访问。
 * - **支持嵌套**：数组引用和索引部分可以是任意表达式。
 */
public class ArrayAccessExprBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ArrayAccessExprBlockDef.class);

    public final static String testCode = "int value = array[a + b]; // ArrayAccessExpr 的索引是 BinaryExpr";

    public ArrayAccessExprBlockDef() {
        super();
        super.setInputsInline(true);
        super.setType("arrayAccessExprBlock");
        this.addMessage("定义 %1 类 %2",
                new BlockCom("field_dropdown", "OBJECT_TYPE"),
                new BlockCom("field_input", "OBJECT_NAME"));
    }

    @Override
    public void bind() {
        Stream<AbstractMap.SimpleEntry<String, Object>> fieldsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("name", "arrName"),
                new AbstractMap.SimpleEntry<>("index", "arrIndex")
        );
        BindUtil.registerBind(ArrayAccessExpr.class.getSimpleName(), ArrayAccessExprBlockDef.class.getName(), fieldsStream, null, null);
    }


}
