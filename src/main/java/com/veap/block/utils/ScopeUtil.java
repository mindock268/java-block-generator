package com.veap.block.utils;

import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;

import java.util.Optional;

public class ScopeUtil {

    public static Object getScopeValue(ClassOrInterfaceType classOrInterfaceType){
        if(classOrInterfaceType.getScope().isPresent()){
            Optional<ClassOrInterfaceType> scope = classOrInterfaceType.getScope();
            String scopeName = scope.get().getName().asString();
            return scopeName;
        }
        return null;
    }
    public static Object getScopeValue(ObjectCreationExpr objectCreationExpr){
        if(objectCreationExpr.getScope().isPresent()){
            Expression scope = objectCreationExpr.getScope().get();
            String scopeName = scope.asNameExpr().getName().asString();
            return scopeName;
        }
        return null;
    }


    public static Object getScopeValue(MethodCallExpr methodCallExpr){
        if(methodCallExpr.getScope().isPresent()){
            Optional<Expression> scope = methodCallExpr.getScope();
            Expression expression = scope.get();
            if(expression instanceof NameExpr){
                return expression.asNameExpr().getName().asString();
            }
        }
        return null;
    }

}
