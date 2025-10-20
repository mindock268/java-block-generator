package com.veap.block.build;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;

public interface BlockExtra {

    /**
     * 处理积木异形数据初始化
     *
     * @return
     */
    public JSONObject initExtra(String nodeClassName, Object paramConditionData, JSONObject blockTypeJsonBlank, String childBlockKey);

    /**
     * 处理积木异形数据刷新、更新
     *
     * @param node
     * @param blockCodeJson
     * @return
     */
    public JSONObject updateExtra(Node node, JSONObject blockCodeJson);

}
