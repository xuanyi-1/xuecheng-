package com.xuecheng.content.vo;

import com.xuecheng.content.entity.CourseTeacher;
import java.time.LocalDateTime;

public class CourseTeacherVO {

    private final Long courseTeacherId;
    private final Long courseId;
    private final String teacherName;
    private final String position;
    private final String introduction;
    private final String photograph;
    private final LocalDateTime createDate;

    public CourseTeacherVO(CourseTeacher source) {
        this.courseTeacherId = source.getId();
        this.courseId = source.getCourseId();
        this.teacherName = source.getTeacherName();
        this.position = source.getPosition();
        this.introduction = source.getIntroduction();
        this.photograph = source.getPhotograph();
        this.createDate = source.getCreateDate();
    }

    public Long getCourseTeacherId() {
        return courseTeacherId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getPosition() {
        return position;
    }

    public String getIntroduction() {
        return introduction;
    }

    public String getPhotograph() {
        return photograph;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }
}
