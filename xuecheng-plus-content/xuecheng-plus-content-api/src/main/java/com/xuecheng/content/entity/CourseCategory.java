package com.xuecheng.content.entity;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("course_category")
public class CourseCategory {

    private String id;
    private String name;
    private String label;
    private String parentid;
    private Integer isShow;
    private Integer orderby;
    private Integer isLeaf;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLabel() {
        return label;
    }

    public String getParentid() {
        return parentid;
    }

    public Integer getIsShow() {
        return isShow;
    }

    public Integer getOrderby() {
        return orderby;
    }

    public Integer getIsLeaf() {
        return isLeaf;
    }
}
