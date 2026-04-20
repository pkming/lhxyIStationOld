package com.lhxy.istationdevice.mvp.main;

import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;

public class GPSOperationParam {

    private int operationType;//上一次操作类型 0:站点报站 1:友情提醒 2:无效
    private double cLong;//经度
    private double cLat;//纬度
    private String altitude;//海拔
    private double angle;//角度
    private BusLineModel busLineModel;//上一次报站站点信息
    private boolean iStationInner;//上一次报站是否进站 true:进站 false:出站
    private BusLineFriendRemindModel busLineFriendRemindModel;//上一次报友情提醒
    private boolean iInitSite;//初始站点或站点换行

    public int getOperationType() {
        return operationType;
    }

    public void setOperationType(int operationType) {
        this.operationType = operationType;
    }

    public double getcLong() {
        return cLong;
    }

    public void setcLong(double cLong) {
        this.cLong = cLong;
    }

    public double getcLat() {
        return cLat;
    }

    public void setcLat(double cLat) {
        this.cLat = cLat;
    }

    public String getAltitude() {
        return altitude;
    }

    public void setAltitude(String altitude) {
        this.altitude = altitude;
    }

    public double getAngle() {
        return angle;
    }

    public void setAngle(double angle) {
        this.angle = angle;
    }

    public BusLineModel getBusLineModel() {
        return busLineModel;
    }

    public void setBusLineModel(BusLineModel busLineModel) {
        this.busLineModel = busLineModel;
    }

    public boolean isiStationInner() {
        return iStationInner;
    }

    public void setiStationInner(boolean iStationInner) {
        this.iStationInner = iStationInner;
    }

    public BusLineFriendRemindModel getBusLineFriendRemindModel() {
        return busLineFriendRemindModel;
    }

    public void setBusLineFriendRemindModel(BusLineFriendRemindModel busLineFriendRemindModel) {
        this.busLineFriendRemindModel = busLineFriendRemindModel;
    }

    public boolean isiInitSite() {
        return iInitSite;
    }

    public void setiInitSite(boolean iInitSite) {
        this.iInitSite = iInitSite;
    }
}
