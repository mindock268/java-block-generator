package com.veap.block.create;

import java.util.List;

// 连接约束类
public class ConnectionConstraint {
    private boolean isAllowed;
    private List<String> rules;

    public ConnectionConstraint(boolean isAllowed, List<String> rules) {
        this.isAllowed = isAllowed;
        this.rules = rules;
    }

    public boolean isAllowed() {
        return isAllowed;
    }

    public List<String> getRule() {
        return rules;
    }
}
