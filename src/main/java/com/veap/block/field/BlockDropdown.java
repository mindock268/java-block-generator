package com.veap.block.field;

import java.util.List;

public class BlockDropdown extends BlockCom {


    private List<String> options;

    public BlockDropdown(String type, String name,List<String> options) {
        super(type, name);
        this.options = options;
    }


}
