package com.veap.block.field;

public class BlockInput extends BlockCom {

    private String text;


    public BlockInput(String type, String name, String text) {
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
