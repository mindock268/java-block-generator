package com.veap.block.build;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;

/**
 * 收集当前积木数据及非childNodes节点下statement的处理接口
 * 如不存在fields属性及statement属性需要处理，可不做扩展实现
 */
public interface BlockField {

    /**
     * 构建当前act节点对应积木的fields参数
     * @param node
     * @return
     */
    public JSONObject buildFields(Node node);

}
