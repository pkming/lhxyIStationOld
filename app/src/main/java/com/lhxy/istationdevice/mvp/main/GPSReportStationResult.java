package com.lhxy.istationdevice.mvp.main;

import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;

public class GPSReportStationResult {

    private int operationType;//0:进出站 1:友情提醒 2:无效 3:切换方向
    private int stationType;//进出站类型 0:进站 1:出站
    private BusLineModel busLineModel;
    private BusLineFriendRemindModel busLineFriendRemindModel;

    public int getStationType() {
        return stationType;
    }

    public void setStationType(int stationType) {
        this.stationType = stationType;
    }

    public int getOperationType() {
        return operationType;
    }

    public void setOperationType(int operationType) {
        this.operationType = operationType;
    }

    public BusLineModel getBusLineModel() {
        return busLineModel;
    }

    public void setBusLineModel(BusLineModel busLineModel) {
        this.busLineModel = busLineModel;
    }

    public BusLineFriendRemindModel getBusLineFriendRemindModel() {
        return busLineFriendRemindModel;
    }

    public void setBusLineFriendRemindModel(BusLineFriendRemindModel busLineFriendRemindModel) {
        this.busLineFriendRemindModel = busLineFriendRemindModel;
    }
}
