package com.veap.block.type;

import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.type.ArrayType;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.lang.model.type.PrimitiveType;
import java.util.AbstractMap;
import java.util.stream.Stream;

/**
 * 一、基础数组类型
 * ‌一维基础类型数组 int[] arr;
 * ‌多维基础类型数组 int[][] arr;
 * 二、对象数组类型
 * 一维对象数组 String[] arr;
 * ‌多维对象数组 Object[][] arr;
 * 三、泛型数组类型
 * 泛型类型的一维数组 List<String>[] arr;
 * ‌泛型类型的多维数组 Map.Entry<String, Integer>[][] arr;
 * 四、带注解的数组类型
 * 类型注解的数组 @Nonnull String[] arr;
 * ‌数组维度的独立注解 String @Nullable [] arr;
 * 五、变量参数（Varargs）
 * ‌方法参数中的可变参数 void method(String... args) {}
 * 六、特殊声明形式
 * ‌旧式C风格数组声明 int arr[];
 * ‌动态初始化数组 int[] arr = new int‌:ml-citation{ref="4" data="citationList"};  // 类型部分解析为ArrayType(int)‌:ml-citation{ref="2,3" data="citationList"}
 * 七、复杂嵌套类型
 * ‌泛型与数组的混合使用 List<byte[]>[] listArray;
 * 多维数组作为泛型参数 Map<String[], Integer[][]> map;
 * 八、代码结构中的数组类型
 * ‌方法的返回类型为数组 public int[] getData() { ... }
 * ‌字段的多维数组声明 private static final String[][] CONSTANT_ARRAY;
 */
public class ArrayTypeBlockDef extends BlockNode {
    private static final Logger log = LoggerFactory.getLogger(ArrayTypeBlockDef.class);

    public ArrayTypeBlockDef() {
        super();
        super.setType("arrayTypeBlock");
        super.setInputsInline(true);
        this.addMessage("获取 %1 类 ",
                new BlockCom("field_input", "classTitle"));
    }

    /**
     * int[] arr = new int[5];
     */
    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>(MarkerAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(SingleMemberAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(NormalAnnotationExpr.class.getSimpleName(), BindUtil.buildCondition("annotations", true)),
                new AbstractMap.SimpleEntry<>(PrimitiveType.class.getSimpleName(), "comType"),
                new AbstractMap.SimpleEntry<>(Byte.class.getSimpleName(), "comType"),
                new AbstractMap.SimpleEntry<>(ClassOrInterfaceType.class.getSimpleName(), "comType"));

        BindUtil.registerBind(ArrayType.class.getSimpleName(), ArrayTypeBlockDef.class.getName(), null, statementsStream, null);
    }
}
