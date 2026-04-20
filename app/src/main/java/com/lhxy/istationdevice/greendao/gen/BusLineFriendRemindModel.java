package com.lhxy.istationdevice.greendao.gen;

import com.lhxy.istationdevice.mvp.BaseModel;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

/**
 * 线路友情提醒
 * Created by 李凯 on 2018/8/16.
 */

@Entity
public class BusLineFriendRemindModel extends BaseModel{

    @Id
    private Long _id;
    private int frNo;//编号
    private String busLineName;//公交路线
    private int direction;//方向 1:上行 2:下行
    private String frVoice;//提醒语音
    private String longitude;//经度
    private String latitude;//纬度
    private String filePath;//文件路径
    private String directionName;//方向名称
    private String mileage;//站前里程
    private String voiceNot;//外音开否
    private String angle;//角度
    private String altitude;//海拔
    @Generated(hash = 2121380476)
    public BusLineFriendRemindModel(Long _id, int frNo, String busLineName,
            int direction, String frVoice, String longitude, String latitude,
            String filePath, String directionName, String mileage, String voiceNot,
            String angle, String altitude) {
        this._id = _id;
        this.frNo = frNo;
        this.busLineName = busLineName;
        this.direction = direction;
        this.frVoice = frVoice;
        this.longitude = longitude;
        this.latitude = latitude;
        this.filePath = filePath;
        this.directionName = directionName;
        this.mileage = mileage;
        this.voiceNot = voiceNot;
        this.angle = angle;
        this.altitude = altitude;
    }
    @Generated(hash = 780244652)
    public BusLineFriendRemindModel() {
    }
    public Long get_id() {
        return this._id;
    }
    public void set_id(Long _id) {
        this._id = _id;
    }
    public int getFrNo() {
        return this.frNo;
    }
    public void setFrNo(int frNo) {
        this.frNo = frNo;
    }
    public String getBusLineName() {
        return this.busLineName;
    }
    public void setBusLineName(String busLineName) {
        this.busLineName = busLineName;
    }
    public int getDirection() {
        return this.direction;
    }
    public void setDirection(int direction) {
        this.direction = direction;
    }
    public String getFrVoice() {
        return this.frVoice;
    }
    public void setFrVoice(String frVoice) {
        this.frVoice = frVoice;
    }
    public String getLongitude() {
        return this.longitude;
    }
    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }
    public String getLatitude() {
        return this.latitude;
    }
    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }
    public String getFilePath() {
        return this.filePath;
    }
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    public String getDirectionName() {
        return this.directionName;
    }
    public void setDirectionName(String directionName) {
        this.directionName = directionName;
    }
    public String getMileage() {
        return this.mileage;
    }
    public void setMileage(String mileage) {
        this.mileage = mileage;
    }
    public String getVoiceNot() {
        return this.voiceNot;
    }
    public void setVoiceNot(String voiceNot) {
        this.voiceNot = voiceNot;
    }
    public String getAngle() {
        return this.angle;
    }
    public void setAngle(String angle) {
        this.angle = angle;
    }
    public String getAltitude() {
        return this.altitude;
    }
    public void setAltitude(String altitude) {
        this.altitude = altitude;
    }




}
