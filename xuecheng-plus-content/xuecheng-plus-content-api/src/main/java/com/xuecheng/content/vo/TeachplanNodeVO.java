package com.xuecheng.content.vo;

import com.xuecheng.content.entity.Teachplan;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.List;

public class TeachplanNodeVO {

    private final Long id;
    private final Long courseId;
    private final Long parentid;
    private final Integer grade;
    private final String pname;
    private final String isPreview;
    private final Integer orderby;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime endTime;
    private final List<TeachplanNodeVO> teachPlanTreeNodes;

    public TeachplanNodeVO(Teachplan source, List<TeachplanNodeVO> children) {
        this.id = source.getId();
        this.courseId = source.getCourseId();
        this.parentid = source.getParentid();
        this.grade = source.getGrade();
        this.pname = source.getPname();
        this.isPreview = source.getIsPreview();
        this.orderby = source.getOrderby();
        this.startTime = source.getStartTime();
        this.endTime = source.getEndTime();
        this.teachPlanTreeNodes = children;
    }

    public Long getId() {
        return id;
    }

    public Long getCourseId() {
        return courseId;
    }

    public Long getParentid() {
        return parentid;
    }

    public Integer getGrade() {
        return grade;
    }

    public String getPname() {
        return pname;
    }

    public String getIsPreview() {
        return isPreview;
    }

    public Integer getOrderby() {
        return orderby;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public List<TeachplanNodeVO> getTeachPlanTreeNodes() {
        return teachPlanTreeNodes;
    }
}
