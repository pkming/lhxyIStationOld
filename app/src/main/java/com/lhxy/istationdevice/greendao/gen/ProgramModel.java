package com.lhxy.istationdevice.greendao.gen;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

/**
 * --
 * Created by 李凯 on 2018/11/5.
 */
@Entity
public class ProgramModel {

    @Id
    private Long _id;
    private int playlistId;
    private int programid;
    private String name;
    private String playTime;
    private String endTime;
    private int duration;
    private int backgroundType;
    private String backgroundContent;
    private String backgroundAudio;
    private boolean mute;
    private boolean isTile;
    private String contentTypes;
    @Generated(hash = 726247352)
    public ProgramModel(Long _id, int playlistId, int programid, String name,
            String playTime, String endTime, int duration, int backgroundType,
            String backgroundContent, String backgroundAudio, boolean mute,
            boolean isTile, String contentTypes) {
        this._id = _id;
        this.playlistId = playlistId;
        this.programid = programid;
        this.name = name;
        this.playTime = playTime;
        this.endTime = endTime;
        this.duration = duration;
        this.backgroundType = backgroundType;
        this.backgroundContent = backgroundContent;
        this.backgroundAudio = backgroundAudio;
        this.mute = mute;
        this.isTile = isTile;
        this.contentTypes = contentTypes;
    }
    @Generated(hash = 580447986)
    public ProgramModel() {
    }
    public Long get_id() {
        return this._id;
    }
    public void set_id(Long _id) {
        this._id = _id;
    }
    public int getPlaylistId() {
        return this.playlistId;
    }
    public void setPlaylistId(int playlistId) {
        this.playlistId = playlistId;
    }
    public int getProgramid() {
        return this.programid;
    }
    public void setProgramid(int programid) {
        this.programid = programid;
    }
    public String getName() {
        return this.name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getPlayTime() {
        return this.playTime;
    }
    public void setPlayTime(String playTime) {
        this.playTime = playTime;
    }
    public String getEndTime() {
        return this.endTime;
    }
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
    public int getDuration() {
        return this.duration;
    }
    public void setDuration(int duration) {
        this.duration = duration;
    }
    public int getBackgroundType() {
        return this.backgroundType;
    }
    public void setBackgroundType(int backgroundType) {
        this.backgroundType = backgroundType;
    }
    public String getBackgroundContent() {
        return this.backgroundContent;
    }
    public void setBackgroundContent(String backgroundContent) {
        this.backgroundContent = backgroundContent;
    }
    public String getBackgroundAudio() {
        return this.backgroundAudio;
    }
    public void setBackgroundAudio(String backgroundAudio) {
        this.backgroundAudio = backgroundAudio;
    }
    public boolean getMute() {
        return this.mute;
    }
    public void setMute(boolean mute) {
        this.mute = mute;
    }
    public boolean getIsTile() {
        return this.isTile;
    }
    public void setIsTile(boolean isTile) {
        this.isTile = isTile;
    }
    public String getContentTypes() {
        return this.contentTypes;
    }
    public void setContentTypes(String contentTypes) {
        this.contentTypes = contentTypes;
    }

}
