package com.veap.block.stmt;

import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.veap.block.bind.BindUtil;
import com.veap.block.def.BlockNode;
import com.veap.block.field.BlockCom;

import java.util.AbstractMap;
import java.util.stream.Stream;

/**

 returnObjectBlockDef: {
 "type": "returnObjectBlock",
 "message0": "返回对象 %1",
 "args0": [
 {
 "type": "input_value",
 "name": "returnObj",
 },
 ],
 "previousStatement": null,
 },
 */
public class ReturnBlockDef extends BlockNode {

    public ReturnBlockDef() {
        super();
        super.setType("returnBlock");
        this.setRightConnection(null);
        this.addMessage("返回对象 %1", new BlockCom("returnObjectBlock","returnObj"));
    }

    @Override
    public void bind(){
        Stream<AbstractMap.SimpleEntry<String, Object>> statementsStream = Stream.of(
                new AbstractMap.SimpleEntry<>("*", "returnExpr")
        );
        BindUtil.registerBind(ReturnStmt.class.getSimpleName(), ReturnBlockDef.class.getName(), null, statementsStream, null);
    }
}
