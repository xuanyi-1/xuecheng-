package com.xuecheng.content.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("course_dictionary")
public class CourseDictionary {

    @TableId
    private Long dicId;
    private String code;
    private String name;
    private String itemValues;

    public Long getDicId() {
        return dicId;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getItemValues() {
        return itemValues;
    }
}
