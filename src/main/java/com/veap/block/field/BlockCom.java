package com.veap.block.field;

public class BlockCom {

    //积木字段类型
    private String type;

    //积木字段名称
    private String name;

    public BlockCom(String type, String name){
        this.type = type;
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
