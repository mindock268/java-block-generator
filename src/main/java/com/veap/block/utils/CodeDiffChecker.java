package com.veap.block.utils;

import com.github.difflib.DiffUtils;
import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.Patch;
import com.github.difflib.text.DiffRow;
import com.github.difflib.text.DiffRowGenerator;

import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

public class CodeDiffChecker {

    public static String codeDiff(@NotNull String leftCode, @NotNull String rightCode) {
        // 分割代码为行列表
        List<String> leftLines = Arrays.asList(leftCode.split("\\r?\\n"));
        List<String> rightLines = Arrays.asList(rightCode.split("\\r?\\n"));

        // 配置差异生成器
        DiffRowGenerator generator = DiffRowGenerator.create()
                .showInlineDiffs(true)       // 显示行内差异
                .inlineDiffByWord(true)      // 按单词比对
                .ignoreWhiteSpaces(true)     // 忽略空白字符
                .reportLinesUnchanged(false) // 不报告相同行
                .build();

        // 生成差异行列表（设置最大搜索范围10行）
        List<DiffRow> diffRows = generator.generateDiffRows(leftLines, rightLines);

        // 构建差异结果字符串
        StringBuilder result = new StringBuilder();
        for (DiffRow row : diffRows) {
            switch (row.getTag()) {
                case INSERT:
                case DELETE:
                case CHANGE:
                    // 对齐显示差异行
                    String leftLine = String.format("%-80s", row.getOldLine());
                    String rightLine = String.format("%-80s", row.getNewLine());
                    result.append(">> ").append(leftLine).append("\n");
                    result.append("<< ").append(rightLine).append("\n\n");
                    break;
                default:
                    break;
            }
        }
        return result.toString();
    }

    public static String codeDiff1(@NotNull String leftCode, @NotNull String rightCode){
        // 逐行拆分代码
        List<String> original = Arrays.asList(leftCode.split("\n"));
        List<String> revised = Arrays.asList(rightCode.split("\n"));

        // 计算 Diff 差异
        Patch<String> patch = DiffUtils.diff(original, revised);
        // 输出差异
        StringBuilder stringBuilder = new StringBuilder();
        for (AbstractDelta<String> delta : patch.getDeltas()) {
            stringBuilder.append(delta);
        }
        return stringBuilder.toString();
    }

    public static void main(String[] args) {
        // 第一份 Java 代码
        String code1 = "@RestController\n" +
                "@RequestMapping(\"/config\")\n" +
                "public class D<@Brain T extends B & A & @Tripe C> extends BlockNode\n" +
                "    implements BlockUI, BlockGenerator, BindParser, HasParentNode<Node> {}";

        // 第二份 Java 代码
        String code2 = "@RestController\n" +
                "@RequestMapping(\"/config\")\n" +
                "public final class D<@Brain T extends B & A & @Tripe C> extends BlockNode\n" +
                "    implements BlockUI, BlockGenerator, BindParser, HasParentNode<Node> {}";

        String codeDiffAnswer = codeDiff(code1, code2);
        System.out.println("代码差异:\r\n"+codeDiffAnswer);
    }
}

