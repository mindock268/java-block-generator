package com.veap.block.utils;

import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.Type;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class TypeArgumentUtil {

    public static Object getTypeArgumentValue(ClassOrInterfaceType classOrInterfaceType){
        if(classOrInterfaceType.getTypeArguments().isPresent()){
            NodeList<Type> typeNodeList = classOrInterfaceType.getTypeArguments().get();
            ListIterator<Type> typeListIterator = typeNodeList.listIterator();
            List<String> stringList = new ArrayList<>();
            while(typeListIterator.hasNext()){
                String type = typeListIterator.next().asString();
                stringList.add(type);
            }
            return stringList.toArray();
        }
        return null;
    }

    public static Object getTypeArgumentValue(ObjectCreationExpr objectCreationExpr){
        if(objectCreationExpr.getTypeArguments().isPresent()){
            NodeList<Type> typeNodeList = objectCreationExpr.getTypeArguments().get();
            ListIterator<Type> typeListIterator = typeNodeList.listIterator();
            List<String> stringList = new ArrayList<>();
            while(typeListIterator.hasNext()){
                String type = typeListIterator.next().asString();
                stringList.add(type);
            }
            return stringList.toArray();
        }
        return null;
    }

}
