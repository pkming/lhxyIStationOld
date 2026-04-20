package com.lhxy.istationdevice.retrofit.request;

/**
 * --
 * Created by 李凯 on 2018/11/14.
 */

public class UploadDownloadReqBody {
    private String key;
    private String playProgram;
    private String channel;
    private String slots;
    private String fileName;
    private String fileSize;
    private String filePercent;
    private String url;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getPlayProgram() {
        return playProgram;
    }

    public void setPlayProgram(String playProgram) {
        this.playProgram = playProgram;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getSlots() {
        return slots;
    }

    public void setSlots(String slots) {
        this.slots = slots;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileSize() {
        return fileSize;
    }

    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }

    public String getFilePercent() {
        return filePercent;
    }

    public void setFilePercent(String filePercent) {
        this.filePercent = filePercent;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
