package com.lhxy.istationdevice.greendao.gen;

import com.lhxy.istationdevice.mvp.BaseModel;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Transient;
import org.greenrobot.greendao.annotation.Generated;

/**
 * 公交线路
 * Created by 李凯 on 2018/8/16.
 */

@Entity
public class BusLineModel extends BaseModel{

    @Id
    private Long _id;
    private int busNo;//站台编号
    private String busSound;//报站语音
    private String busFilePath;//公交路径
    private String busName;//站名
    private String busLineName;//公交路线
    private int direction;//方向 1:上行 2:下行
    private String longitude;//经度
    private String latitude;//纬度
    private String angle;//角度
    private String stationAdvert;//进站广告
    private String departureAdvert;//出站广告
    private String stationPrompt;//进站提示
    private String departurePrompt;//出站提示
    private String stationExpansion;//进站扩展
    private String departureExpansion;//出站扩展
    private String speedLimit;//限速
    private String mileage;//里程
    private String iMajorStation;//是否大站
    private String voiceNot;//外音开否
    private String directionName;//方向名称
    private String speed;//速度
    private String busNameE;//英文站名
    private String altitude;//海拔

    @Transient
    private long startTime;//开始时间

    @Transient
    private long continueTime;//持续时间

    @Transient
    private boolean isStationWithin;//是否站内

    @Transient
    private String startBusName;//起始站名
    @Transient
    private String endBusName;//终点站名
    @Transient
    private String startBusNameE;//英文起始站名
    @Transient
    private String endBusNameE;//英文终点站名
    @Transient
    private int stationType;//进出站类型 0:进站 1:出站
    @Transient
    private int countStation;//单方向总站点数
    @Generated(hash = 631634668)
    public BusLineModel(Long _id, int busNo, String busSound, String busFilePath,
            String busName, String busLineName, int direction, String longitude,
            String latitude, String angle, String stationAdvert,
            String departureAdvert, String stationPrompt, String departurePrompt,
            String stationExpansion, String departureExpansion, String speedLimit,
            String mileage, String iMajorStation, String voiceNot,
            String directionName, String speed, String busNameE, String altitude) {
        this._id = _id;
        this.busNo = busNo;
        this.busSound = busSound;
        this.busFilePath = busFilePath;
        this.busName = busName;
        this.busLineName = busLineName;
        this.direction = direction;
        this.longitude = longitude;
        this.latitude = latitude;
        this.angle = angle;
        this.stationAdvert = stationAdvert;
        this.departureAdvert = departureAdvert;
        this.stationPrompt = stationPrompt;
        this.departurePrompt = departurePrompt;
        this.stationExpansion = stationExpansion;
        this.departureExpansion = departureExpansion;
        this.speedLimit = speedLimit;
        this.mileage = mileage;
        this.iMajorStation = iMajorStation;
        this.voiceNot = voiceNot;
        this.directionName = directionName;
        this.speed = speed;
        this.busNameE = busNameE;
        this.altitude = altitude;
    }
    @Generated(hash = 1980163034)
    public BusLineModel() {
    }
    public Long get_id() {
        return this._id;
    }
    public void set_id(Long _id) {
        this._id = _id;
    }
    public int getBusNo() {
        return this.busNo;
    }
    public void setBusNo(int busNo) {
        this.busNo = busNo;
    }
    public String getBusSound() {
        return this.busSound;
    }
    public void setBusSound(String busSound) {
        this.busSound = busSound;
    }
    public String getBusFilePath() {
        return this.busFilePath;
    }
    public void setBusFilePath(String busFilePath) {
        this.busFilePath = busFilePath;
    }
    public String getBusName() {
        return this.busName;
    }
    public void setBusName(String busName) {
        this.busName = busName;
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
    public String getAngle() {
        return this.angle;
    }
    public void setAngle(String angle) {
        this.angle = angle;
    }
    public String getStationAdvert() {
        return this.stationAdvert;
    }
    public void setStationAdvert(String stationAdvert) {
        this.stationAdvert = stationAdvert;
    }
    public String getDepartureAdvert() {
        return this.departureAdvert;
    }
    public void setDepartureAdvert(String departureAdvert) {
        this.departureAdvert = departureAdvert;
    }
    public String getStationPrompt() {
        return this.stationPrompt;
    }
    public void setStationPrompt(String stationPrompt) {
        this.stationPrompt = stationPrompt;
    }
    public String getDeparturePrompt() {
        return this.departurePrompt;
    }
    public void setDeparturePrompt(String departurePrompt) {
        this.departurePrompt = departurePrompt;
    }
    public String getStationExpansion() {
        return this.stationExpansion;
    }
    public void setStationExpansion(String stationExpansion) {
        this.stationExpansion = stationExpansion;
    }
    public String getDepartureExpansion() {
        return this.departureExpansion;
    }
    public void setDepartureExpansion(String departureExpansion) {
        this.departureExpansion = departureExpansion;
    }
    public String getSpeedLimit() {
        return this.speedLimit;
    }
    public void setSpeedLimit(String speedLimit) {
        this.speedLimit = speedLimit;
    }
    public String getMileage() {
        return this.mileage;
    }
    public void setMileage(String mileage) {
        this.mileage = mileage;
    }
    public String getIMajorStation() {
        return this.iMajorStation;
    }
    public void setIMajorStation(String iMajorStation) {
        this.iMajorStation = iMajorStation;
    }
    public String getVoiceNot() {
        return this.voiceNot;
    }
    public void setVoiceNot(String voiceNot) {
        this.voiceNot = voiceNot;
    }
    public String getDirectionName() {
        return this.directionName;
    }
    public void setDirectionName(String directionName) {
        this.directionName = directionName;
    }
    public String getSpeed() {
        return this.speed;
    }
    public void setSpeed(String speed) {
        this.speed = speed;
    }

    public boolean isStationWithin() {
        return isStationWithin;
    }

    public void setStationWithin(boolean stationWithin) {
        isStationWithin = stationWithin;
    }

    public String getiMajorStation() {
        return iMajorStation;
    }

    public void setiMajorStation(String iMajorStation) {
        this.iMajorStation = iMajorStation;
    }

    public String getStartBusName() {
        return startBusName;
    }

    public void setStartBusName(String startBusName) {
        this.startBusName = startBusName;
    }

    public String getEndBusName() {
        return endBusName;
    }

    public void setEndBusName(String endBusName) {
        this.endBusName = endBusName;
    }

    public int getStationType() {
        return stationType;
    }

    public void setStationType(int stationType) {
        this.stationType = stationType;
    }

    public int getCountStation() {
        return countStation;
    }

    public void setCountStation(int countStation) {
        this.countStation = countStation;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getContinueTime() {
        return continueTime;
    }

    public void setContinueTime(long continueTime) {
        this.continueTime = continueTime;
    }
    public String getBusNameE() {
        return this.busNameE;
    }
    public void setBusNameE(String busNameE) {
        this.busNameE = busNameE;
    }

    public String getStartBusNameE() {
        return startBusNameE;
    }

    public void setStartBusNameE(String startBusNameE) {
        this.startBusNameE = startBusNameE;
    }

    public String getEndBusNameE() {
        return endBusNameE;
    }

    public void setEndBusNameE(String endBusNameE) {
        this.endBusNameE = endBusNameE;
    }
    public String getAltitude() {
        return this.altitude;
    }
    public void setAltitude(String altitude) {
        this.altitude = altitude;
    }
}
