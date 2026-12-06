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
    private LocalDateTime changeDate;
    private String auditStatus;
    private String status;
    private String teachmode;
    private String users;
    private String tags;
    private String mt;
    private String st;
    private String grade;
    private String description;
    private String pic;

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

    public LocalDateTime getChangeDate() {
        return changeDate;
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

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTeachmode(String teachmode) {
        this.teachmode = teachmode;
    }

    public void setUsers(String users) {
        this.users = users;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public void setMt(String mt) {
        this.mt = mt;
    }

    public void setSt(String st) {
        this.st = st;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public String getUsers() {
        return users;
    }

    public String getTags() {
        return tags;
    }

    public String getMt() {
        return mt;
    }

    public String getSt() {
        return st;
    }

    public String getGrade() {
        return grade;
    }

    public String getDescription() {
        return description;
    }

    public String getPic() {
        return pic;
    }
}
