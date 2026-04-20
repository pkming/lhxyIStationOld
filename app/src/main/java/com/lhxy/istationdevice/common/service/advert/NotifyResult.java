package com.lhxy.istationdevice.common.service.advert;

/**
 * --
 * Created by 李凯 on 2018/11/1.
 */

public class NotifyResult {
    private int result; // 响应码
    private String message; // 响应码描述
    private int messageType;
    private int nofityId;
    private int contentId;
    private String content;

    public int getResult() {
        return result;
    }

    public void setResult(int result) {
        this.result = result;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getMessageType() {
        return messageType;
    }

    public void setMessageType(int messageType) {
        this.messageType = messageType;
    }

    public int getNofityId() {
        return nofityId;
    }

    public void setNofityId(int nofityId) {
        this.nofityId = nofityId;
    }

    public int getContentId() {
        return contentId;
    }

    public void setContentId(int contentId) {
        this.contentId = contentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
