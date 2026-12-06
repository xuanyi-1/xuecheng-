package com.xuecheng.content.vo;

import com.xuecheng.content.entity.CourseBase;
import com.xuecheng.content.entity.CourseMarket;
import java.math.BigDecimal;

public class CourseDetailVO {
    private final Long id;
    private final String name;
    private final String users;
    private final String tags;
    private final String mt;
    private final String st;
    private final String grade;
    private final String teachmode;
    private final String description;
    private final String pic;
    private final String charge;
    private final BigDecimal price;
    private final BigDecimal originalPrice;
    private final String qq;
    private final String wechat;
    private final String phone;
    private final Integer validDays;

    public CourseDetailVO(CourseBase course, CourseMarket market) {
        this.id = course.getId();
        this.name = course.getName();
        this.users = course.getUsers();
        this.tags = course.getTags();
        this.mt = course.getMt();
        this.st = course.getSt();
        this.grade = course.getGrade();
        this.teachmode = course.getTeachmode();
        this.description = course.getDescription();
        this.pic = course.getPic();
        this.charge = market == null ? "201000" : market.getCharge();
        this.price = market == null ? BigDecimal.ZERO : market.getPrice();
        this.originalPrice = market == null ? null : market.getOriginalPrice();
        this.qq = market == null ? null : market.getQq();
        this.wechat = market == null ? null : market.getWechat();
        this.phone = market == null ? null : market.getPhone();
        this.validDays = market == null || market.getValidDays() == null ? 365 : market.getValidDays();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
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

    public String getTeachmode() {
        return teachmode;
    }

    public String getDescription() {
        return description;
    }

    public String getPic() {
        return pic;
    }

    public String getCharge() {
        return charge;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public String getQq() {
        return qq;
    }

    public String getWechat() {
        return wechat;
    }

    public String getPhone() {
        return phone;
    }

    public Integer getValidDays() {
        return validDays;
    }
}
