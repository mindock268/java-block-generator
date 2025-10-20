package com.veap.block.utils;

import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.ReferenceType;
import com.github.javaparser.ast.type.Type;
import org.codehaus.plexus.util.StringUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ThrownExceptionsUtil {

    public static Object getThrownExceptionsValue(NodeList<ReferenceType> thrownExceptions){
        if(thrownExceptions.isEmpty()){
            return null;
        }
        Iterator<ReferenceType> iterator = thrownExceptions.stream().iterator();
        while(iterator.hasNext()){
            ReferenceType next = iterator.next();
            String string = next.asReferenceType().asString();
            if(StringUtils.isNotEmpty(string)){
                return string;
            }
        }
        return null;
    }


}
