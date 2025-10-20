package com.veap.block.utils;

import com.google.googlejavaformat.java.Formatter;
import com.google.googlejavaformat.java.FormatterException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GoogleJavaFormatter {
    private static final Logger log = LoggerFactory.getLogger(GoogleJavaFormatter.class);

    public static String formatCode(String code) throws FormatterException {
        return new Formatter().formatSource(code);
    }

}
