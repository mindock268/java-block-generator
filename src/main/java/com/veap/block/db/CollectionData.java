package com.veap.block.db;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;

/**
 * 汇总当前act节点存储到数据库中信息接口
 * 如该节点不存在独立数据需要存入数据库，则无需实现
 */
public interface CollectionData {

    /**
     * 从当前act节点中汇总数据库存储需要的数据，并返回映射的数据库对象
     *
     * @param node
     */
    public JSONObject collection(Node node);


}
