package com.xuecheng.content.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

public class CoursePageParams {

    @Min(value = 1, message = "页码至少为 1")
    private int pageNo = 1;

    @Min(value = 1, message = "每页至少 1 条")
    @Max(value = 100, message = "每页最多 100 条")
    private int pageSize = 10;

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}