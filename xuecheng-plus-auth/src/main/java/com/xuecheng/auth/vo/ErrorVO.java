package com.xuecheng.auth.vo;

public class ErrorVO {

    private final String errMessage;

    public ErrorVO(String errMessage) {
        this.errMessage = errMessage;
    }

    public String getErrMessage() {
        return errMessage;
    }
}
