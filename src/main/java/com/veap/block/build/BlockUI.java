package com.veap.block.build;

import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.ast.Node;
import com.veap.block.def.BlockNode;

public interface BlockUI {

    public JSONObject createUI(Node node, BlockNode blockNode);


}
