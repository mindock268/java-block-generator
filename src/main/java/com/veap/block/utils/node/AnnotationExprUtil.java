package com.veap.block.utils.node;

import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.MarkerAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import org.codehaus.plexus.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class AnnotationExprUtil {

    public static Object getAnnotationExprValue(NodeList<AnnotationExpr> annotations) {
        List<String> list = new ArrayList<>();
        ListIterator<AnnotationExpr> typeParameterListIterator = annotations.listIterator();
        while (typeParameterListIterator.hasNext()) {
            AnnotationExpr next = typeParameterListIterator.next();
            if (next instanceof MarkerAnnotationExpr) {
                MarkerAnnotationExpr markerAnnotationExpr = (MarkerAnnotationExpr) next;
                list.add(markerAnnotationExpr.getNameAsString());
            } else if (next instanceof NormalAnnotationExpr) {
                NormalAnnotationExpr normalAnnotationExpr = (NormalAnnotationExpr) next;
                list.add(normalAnnotationExpr.getNameAsString());
            } else if (next instanceof SingleMemberAnnotationExpr) {
                SingleMemberAnnotationExpr singleMemberAnnotationExpr = (SingleMemberAnnotationExpr) next;
                list.add(singleMemberAnnotationExpr.getNameAsString());
            }
        }
        return list.toArray();
    }

    public static String getStringForAnnotationExpr(NodeList<AnnotationExpr> annotationExprNodeList) {
        Object[] annotations = (Object[]) getAnnotationExprValue(annotationExprNodeList);
        StringBuffer stringBuffer = new StringBuffer();
        for (int i = 0; i < annotations.length; i++) {
            if (StringUtils.isNotEmpty(stringBuffer.toString())) {
                stringBuffer.append(",");
            }
            stringBuffer.append(annotations[i]);
        }
        return stringBuffer.toString();
    }


}
