package com.veap.block.utils.java;

public class AnnotationVO {
    private String label;

    private String value;

    private String stype;

    public AnnotationVO(String label, String value, String stype) {
        this.label = label;
        this.value = value;
        this.stype = stype;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getStype() {
        return stype;
    }

    public void setStype(String stype) {
        this.stype = stype;
    }
}
