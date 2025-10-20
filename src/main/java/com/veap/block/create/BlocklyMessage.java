package com.veap.block.create;

import com.veap.block.field.BlockCom;

import java.util.List;

/**
 * blockly积木UI显示消息定义
 */
public class BlocklyMessage {

    private Integer index;

    private String message;
    private List<BlockCom> args;

    public BlocklyMessage(String message, List<BlockCom> args, Integer index) {
        this.message = message;
        this.args = args;
        this.index = index;
    }

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<BlockCom> getArgs() {
        return args;
    }

    public void setArgs(List<BlockCom> args) {
        this.args = args;
    }
}
