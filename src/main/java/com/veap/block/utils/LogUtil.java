package com.veap.block.utils;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.FileAppender;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.Date;

public class LogUtil {

    /**
     * 创建一个新的日志文件，并返回 Logger 实例
     */
    public static Logger createFunctionLogger(String baseFileName) {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

        // 1. 生成带时间戳的日志文件名
        String timestamp = new SimpleDateFormat("yyyyMMddHHmm").format(new Date());
        String logFileName = baseFileName + "_" + timestamp + ".log";

        // 2. 创建日志格式编码器
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern("%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n");
        encoder.start();

        // 3. 创建文件日志 Appender
        FileAppender<ILoggingEvent> fileAppender = new FileAppender<>();
        fileAppender.setContext(context);
        fileAppender.setName("FunctionFileAppender-" + Thread.currentThread().getId());
        fileAppender.setFile(logFileName);
        fileAppender.setEncoder(encoder);
        fileAppender.start();

        // 4. 创建 Logger 并绑定 Appender
        Logger functionLogger = context.getLogger("FunctionLogger-" + Thread.currentThread().getId());
        functionLogger.detachAndStopAllAppenders(); // 确保独立
        functionLogger.addAppender(fileAppender);
        functionLogger.setAdditive(false); // 不向父级 Logger 传播

        return functionLogger;
    }

    /**
     * 关闭 Logger，并清理其 FileAppender
     */
    public static void closeFunctionLogger(Logger logger) {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        logger.detachAndStopAllAppenders(); // 移除所有 Appender
        context.stop(); // 关闭 LoggerContext
    }
}

