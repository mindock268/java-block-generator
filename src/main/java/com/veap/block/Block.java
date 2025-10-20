package com.veap.block;

import com.github.javaparser.JavaParser;

/**
 * 难点1：
 *
 *
 * 核心流程1：
 * 积木拖拽生成源码》通过javaparser解析源码》通过绑定关系将源码在解析为积木；
 *
 * 核心流程2：
 * javaparser扫描源码》通过绑定关系将源码解析为积木；
 */
public class Block {

    public static void main(String[] args){


//        JavaParser.parse("");
        JavaParser.parseBlock("    /**\n" +
                "     * 查询系统字典分类列表\n" +
                "     */\n" +
                "    @RequiresPermissions(\"system:veapDictType:list\")\n" +
                "    @PostMapping(\"/getVeapDictlist\")\n" +
                "    public AjaxResult getVeapDictlist(@PostSingleParam String searchValue) {\n" +
                "        List<VeapDictType> list = veapDictTypeService.selectVeapDictTypeList(searchValue);\n" +
                "        return AjaxResult.success(list);\n" +
                "    }");
        JavaParser.parseStatement("List<VeapDictType> list = veapDictTypeService.selectVeapDictTypeList(searchValue);");
//        JavaParser.parseImport("");
//        JavaParser.parseExpression("");
//        JavaParser.parseAnnotation("");
//        JavaParser.parseParameter("");
//
//        JavaParser.parseClassOrInterfaceType("");
//        JavaParser.parsePackageDeclaration("");



    }




}
