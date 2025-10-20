package com.veap.block.utils;

import org.codehaus.plexus.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class CheckUtil {
    private static final Logger log = LoggerFactory.getLogger(CheckUtil.class);

    public static void check(File file) throws Exception {
        // 读取文件内容
        String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        check(content);
    }

    /**
     * 移除当前源代码中的注释并重新格式化
     *
     * @param code
     * @return
     */
    public static void check(String code) throws Exception {
        String className = ParserUtil.getClassName(code);
        // 1. 生成带时间戳的日志文件名
        String leftCode = ParserUtil.format(code);
        String rightCode = ParserUtil.parser(code);
        rightCode = StringUtils.replace(rightCode, "\\", "\\\\");

        String codeDiffAnswer = CodeDiffChecker.codeDiff(leftCode, rightCode);
        String logName;
        if (StringUtils.isEmpty(codeDiffAnswer)) {
            logName = "z-ok-" + className;
        } else {
            logName = className;
        }
        String logFileName = "d:\\autochecklog\\" + logName;
        ch.qos.logback.classic.Logger methodLog = LogUtil.createFunctionLogger(logFileName);
        try {
            if (StringUtils.isEmpty(codeDiffAnswer)) {
                methodLog.info(String.format("源代码：\r\n{}", leftCode));
                methodLog.info(String.format("积木代码：\r\n{}", rightCode));
            } else {
                //不一致，写入数据
                methodLog.info(String.format("源代码：\r\n{}", leftCode));
                methodLog.info(String.format("积木代码：\r\n{}", rightCode));
                methodLog.info(String.format("比对结果：\r\n{}", codeDiffAnswer));
            }
        } catch (Exception ee) {
            log.error("自定义日志操作异常", ee);
        } finally {
            LogUtil.closeFunctionLogger(methodLog); // 关闭日志文件
        }
    }

}
