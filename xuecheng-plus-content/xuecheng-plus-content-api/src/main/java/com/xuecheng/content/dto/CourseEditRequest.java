package com.xuecheng.content.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class CourseEditRequest extends CourseCreateRequest {

    @NotNull
    @Positive
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
