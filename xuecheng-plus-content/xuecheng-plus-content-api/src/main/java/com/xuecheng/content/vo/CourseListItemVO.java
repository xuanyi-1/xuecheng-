package com.xuecheng.content.vo;

import java.time.LocalDateTime;

public class CourseListItemVO {

    private final Long id;
    private final String name;
    private final LocalDateTime createDate;
    private final String auditStatus;
    private final String status;
    private final String teachmode;

    public CourseListItemVO(Long id, String name, LocalDateTime createDate,
                            String auditStatus, String status, String teachmode) {
        this.id = id;
        this.name = name;
        this.createDate = createDate;
        this.auditStatus = auditStatus;
        this.status = status;
        this.teachmode = teachmode;
    }

    public Long getId() {
        return id;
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