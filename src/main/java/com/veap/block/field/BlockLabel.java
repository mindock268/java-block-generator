package com.veap.block.field;

/**
 * blockly积木字段定义
 */
public class BlockLabel extends BlockCom {

    private String text;

    public BlockLabel(String type, String name, String text) {
        super(type, name);
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
