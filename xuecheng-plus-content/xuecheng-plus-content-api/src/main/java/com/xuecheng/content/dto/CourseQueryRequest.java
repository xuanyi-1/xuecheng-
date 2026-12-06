package com.xuecheng.content.dto;

import javax.validation.constraints.Size;

public class CourseQueryRequest {

    @Size(max = 100, message = "课程名称最多 100 个字符")
    private String courseName;

    @Size(max = 10, message = "审核状态最多 10 个字符")
    private String auditStatus;

    @Size(max = 10, message = "发布状态最多 10 个字符")
    private String publishStatus;

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getPublishStatus() {
        return publishStatus;
    }

    public void setPublishStatus(String publishStatus) {
        this.publishStatus = publishStatus;
    }
}