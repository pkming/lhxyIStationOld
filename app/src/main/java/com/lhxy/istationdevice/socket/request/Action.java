package com.lhxy.istationdevice.socket.request;

/**
 * Created by zly on 2017/6/12.
 */

public enum Action {
    HEARTBEAT("heartbeat", "heartbeat", null);//请求心跳

    private String action;
    private String reqEvent;
    private Class respClazz;


    Action(String action, String reqEvent, Class respClazz) {
        this.action = action;
        this.reqEvent = reqEvent;
        this.respClazz = respClazz;
    }


    public String getAction() {
        return action;
    }


    public String getReqEvent() {
        return reqEvent;
    }


    public Class getRespClazz() {
        return respClazz;
    }

}
