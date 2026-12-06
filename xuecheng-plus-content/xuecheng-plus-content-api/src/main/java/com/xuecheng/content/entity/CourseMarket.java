package com.xuecheng.content.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

@TableName("course_market")
public class CourseMarket {

    @TableId(type = IdType.INPUT)
    private Long id;
    private String charge;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String qq;
    private String wechat;
    private String phone;
    private Integer validDays;

    public void setId(Long id) {
        this.id = id;
    }

    public void setCharge(String charge) {
        this.charge = charge;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public void setQq(String qq) {
        this.qq = qq;
    }

    public void setWechat(String wechat) {
        this.wechat = wechat;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setValidDays(Integer validDays) {
        this.validDays = validDays;
    }

    public Long getId() {
        return id;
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
