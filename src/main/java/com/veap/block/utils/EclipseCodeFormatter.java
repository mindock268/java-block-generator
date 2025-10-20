package com.veap.block.utils;

import org.codehaus.plexus.util.StringUtils;
import org.eclipse.jdt.core.ToolFactory;
import org.eclipse.jdt.core.formatter.CodeFormatter;
import org.eclipse.jface.text.IDocument;
import org.eclipse.text.edits.TextEdit;
import org.eclipse.jface.text.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EclipseCodeFormatter {
    private static final Logger log = LoggerFactory.getLogger(EclipseCodeFormatter.class);

    public static String formatCode(String code){
        CodeFormatter formatter = ToolFactory.createCodeFormatter(null);
        TextEdit edit = formatter.format(CodeFormatter.K_COMPILATION_UNIT, code, 0, code.length(), 0, null);
        if (edit != null) {
            IDocument doc = new Document(code);
            try {
                edit.apply(doc);
                return doc.get();
            } catch (Exception e) {
                log.error(String.format("源代码：{} 格式化失败", code), e);
            }
        }
        return null;
    }


    public static void main(String[] args) {
        {
            String code = "    @RestController\n" +
                    "@RequestMapping(\"/config\")\n" +
                    "public class D <    @Brain T extends B & A & @Tripe C>extends BlockNode , BlockUI, BlockGenerator, BindParser, HasParentNode<Node>{\n" +
                    "}"; // 你的代码
            CodeFormatter formatter = ToolFactory.createCodeFormatter(null);
            TextEdit edit = formatter.format(CodeFormatter.K_COMPILATION_UNIT, code, 0, code.length(), 0, null);
            if (edit != null) {
                IDocument doc = new Document(code);
                try {
                    edit.apply(doc);
                    System.out.println(doc.get());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        {
            String code = "@RestController\n" +
                    "            @RequestMapping(\"/config\")\n" +
                    "            public final class D <@Brain T extends B & A & @Tripe C> extends BlockNode implements BlockUI, BlockGenerator, BindParser, HasParentNode<Node>{\n" +
                    "\t\t\t}"; // 你的代码
            CodeFormatter formatter = ToolFactory.createCodeFormatter(null);
            TextEdit edit = formatter.format(CodeFormatter.K_COMPILATION_UNIT, code, 0, code.length(), 0, null);
            if (edit != null) {
                IDocument doc = new Document(code);
                try {
                    edit.apply(doc);
                    System.out.println(doc.get());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}

