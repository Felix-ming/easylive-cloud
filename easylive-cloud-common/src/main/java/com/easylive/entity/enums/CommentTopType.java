package com.easylive.entity.enums;

public enum CommentTopType {
    NO_TOP(0,"普通"),
    TOP(1,"置顶");

    private Integer type;
    private String desc;

    CommentTopType(Integer type,String desc){
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {}
}
