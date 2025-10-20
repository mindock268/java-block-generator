package com.veap.block.utils;

import com.github.javaparser.ast.Modifier;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;

public class ModifierUtil {

    public static Object getModifierValue(EnumSet<Modifier> modifiers){
        if(null == modifiers || modifiers.isEmpty()){
            return null;
        }
        Iterator<Modifier> iterator = modifiers.iterator();
        List<String> stringList = new ArrayList<>();
        while(iterator.hasNext()){
            Modifier modifier = iterator.next();
            stringList.add(modifier.asString());
        }
        return stringList.toArray();
    }

}
