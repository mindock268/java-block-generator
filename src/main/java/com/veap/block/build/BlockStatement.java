package com.veap.block.build;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;

/**
 * 收集当前积木数据及非childNodes节点下statement的处理接口
 * 如不存在fields属性及statement属性需要处理，可不做扩展实现
 */
public interface BlockStatement {

    /**
     * 收集当前act节点对应积木的statement语句数据
     * 这里没有包括对act节点下childNodes节点的statement处理，childNodes下的节点在主递归程序中处理
     * @param node
     * @return
     */
    public JSONObject buildStatements(Node node);

}
