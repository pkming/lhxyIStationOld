package com.lhxy.istationdevice.greendao.gen;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Transient;
import org.greenrobot.greendao.annotation.Generated;

/**
 * --
 * Created by 李凯 on 2018/11/5.
 */

@Entity
public class ChannelModel {

    @Id
    private Long _id;
    private int channelId;
    private String server;
    private String name;
    private String version;
    private String publishDate;

    @Transient
    private Object chanels;

    private String downloadDate;
    private String downloadDays;
    @Generated(hash = 592758499)
    public ChannelModel(Long _id, int channelId, String server, String name,
            String version, String publishDate, String downloadDate,
            String downloadDays) {
        this._id = _id;
        this.channelId = channelId;
        this.server = server;
        this.name = name;
        this.version = version;
        this.publishDate = publishDate;
        this.downloadDate = downloadDate;
        this.downloadDays = downloadDays;
    }
    @Generated(hash = 706581214)
    public ChannelModel() {
    }
    public Long get_id() {
        return this._id;
    }
    public void set_id(Long _id) {
        this._id = _id;
    }
    public int getChannelId() {
        return this.channelId;
    }
    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }
    public String getServer() {
        return this.server;
    }
    public void setServer(String server) {
        this.server = server;
    }
    public String getName() {
        return this.name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getVersion() {
        return this.version;
    }
    public void setVersion(String version) {
        this.version = version;
    }
    public String getPublishDate() {
        return this.publishDate;
    }
    public void setPublishDate(String publishDate) {
        this.publishDate = publishDate;
    }
    public String getDownloadDate() {
        return this.downloadDate;
    }
    public void setDownloadDate(String downloadDate) {
        this.downloadDate = downloadDate;
    }
    public String getDownloadDays() {
        return this.downloadDays;
    }
    public void setDownloadDays(String downloadDays) {
        this.downloadDays = downloadDays;
    }


}
