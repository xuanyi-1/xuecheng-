package com.xuecheng.content.vo;

import java.util.List;

public class CourseCategoryVO {

    private final String id;
    private final String label;
    private final List<CourseCategoryVO> childrenTreeNodes;

    public CourseCategoryVO(String id, String label, List<CourseCategoryVO> childrenTreeNodes) {
        this.id = id;
        this.label = label;
        this.childrenTreeNodes = childrenTreeNodes;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public List<CourseCategoryVO> getChildrenTreeNodes() {
        return childrenTreeNodes;
    }
}
