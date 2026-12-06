package com.xuecheng.content.vo;

import java.util.List;

public class CoursePageVO {

    private final List<CourseListItemVO> items;
    private final long counts;
    private final long page;
    private final long pageSize;

    public CoursePageVO(List<CourseListItemVO> items, long counts, long page, long pageSize) {
        this.items = items;
        this.counts = counts;
        this.page = page;
        this.pageSize = pageSize;
    }

    public List<CourseListItemVO> getItems() {
        return items;
    }

    public long getCounts() {
        return counts;
    }

    public long getPage() {
        return page;
    }

    public long getPageSize() {
        return pageSize;
    }
}