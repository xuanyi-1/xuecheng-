package com.xuecheng.content.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;



@TableName("course_base")
public class CourseBase {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long companyId;
    private String name;
    private LocalDateTime createDate;
    private String auditStatus;
    private String status;
    private String teachmode;

    public Long getId() {
        return id;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public String getStatus() {
        return status;
    }

    public String getTeachmode() {
        return teachmode;
    }
}