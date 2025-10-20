package com.veap.block.utils;

import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.type.TypeParameter;
import org.codehaus.plexus.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class TypeParameterUtil {

    public static Object getTypeParameterValue(NodeList<TypeParameter> typeParameters) {
        if (null == typeParameters || typeParameters.isEmpty()) {
            return null;
        }
        ListIterator<TypeParameter> typeParameterListIterator = typeParameters.listIterator();
        List<String> stringList = new ArrayList<>();
        while (typeParameterListIterator.hasNext()) {
            TypeParameter typeParameter = typeParameterListIterator.next();
            stringList.add(typeParameter.getName().asString());
        }
        return stringList.toArray();
    }


    /**
     * 获取name属性并返回为字符串分隔数据
     *
     * @param typeParameters
     * @return
     */
    public static String getStringForTypeParameter(NodeList<TypeParameter> typeParameters) {
        Object[] typeParameterValue = (Object[]) getTypeParameterValue(typeParameters);
        if(null == typeParameterValue){
            return null;
        }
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
