package com.lhxy.istationdevice.greendao.gen;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

/**
 * --
 * Created by 李凯 on 2018/11/5.
 */
@Entity
public class PlayListModel {

    @Id
    private Long _id;
    private int channelId;
    private String name;
    private String startTime;
    private int playlistId;
    @Generated(hash = 860353292)
    public PlayListModel(Long _id, int channelId, String name, String startTime,
            int playlistId) {
        this._id = _id;
        this.channelId = channelId;
        this.name = name;
        this.startTime = startTime;
        this.playlistId = playlistId;
    }
    @Generated(hash = 1720684275)
    public PlayListModel() {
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
    public String getName() {
        return this.name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getStartTime() {
        return this.startTime;
    }
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
    public int getPlaylistId() {
        return this.playlistId;
    }
    public void setPlaylistId(int playlistId) {
        this.playlistId = playlistId;
    }


}
