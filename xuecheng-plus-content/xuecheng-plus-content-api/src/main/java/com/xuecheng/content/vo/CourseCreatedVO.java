package com.xuecheng.content.vo;

public class CourseCreatedVO {

    private final Long id;
    private final String name;
    private final String auditStatus;
    private final String status;

    public CourseCreatedVO(Long id, String name, String auditStatus, String status) {
        this.id = id;
        this.name = name;
        this.auditStatus = auditStatus;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public String getStatus() {
        return status;
    }
}
