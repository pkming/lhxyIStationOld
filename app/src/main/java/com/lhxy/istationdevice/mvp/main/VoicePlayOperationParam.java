package com.lhxy.istationdevice.mvp.main;

/**
 * --
 * Created by 李凯 on 2019/6/4.
 */
public class VoicePlayOperationParam {

    private int operation;
    private String content;
    private boolean iInner;

    public int getOperation() {
        return operation;
    }

    public void setOperation(int operation) {
        this.operation = operation;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isiInner() {
        return iInner;
    }

    public void setiInner(boolean iInner) {
        this.iInner = iInner;
    }
}
