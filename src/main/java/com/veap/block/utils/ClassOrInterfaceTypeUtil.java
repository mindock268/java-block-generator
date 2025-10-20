package com.veap.block.utils;

import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import org.codehaus.plexus.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class ClassOrInterfaceTypeUtil {

    public static Object getExtendedTypesValue(@NotNull NodeList<ClassOrInterfaceType> classOrInterfaceTypes) {
        ListIterator<ClassOrInterfaceType> classOrInterfaceTypeListIterator = classOrInterfaceTypes.listIterator();
        List<String> stringList = new ArrayList<>();
        while (classOrInterfaceTypeListIterator.hasNext()) {
            ClassOrInterfaceType interfaceType = classOrInterfaceTypeListIterator.next();
            stringList.add(interfaceType.getName().asString());
        }
        return stringList.toArray();
    }

    public static String getStringForExtendedTypesValue(NodeList<ClassOrInterfaceType> classOrInterfaceTypes) {
        Object[] typeParameterValue = (Object[]) getExtendedTypesValue(classOrInterfaceTypes);
        StringBuffer stringBuffer = new StringBuffer();
        for (int i = 0; i < typeParameterValue.length; i++) {
            if (StringUtils.isNotEmpty(stringBuffer.toString())) {
                stringBuffer.append(",");
            }
            stringBuffer.append(typeParameterValue[i]);
        }
        return stringBuffer.toString();
    }

}
