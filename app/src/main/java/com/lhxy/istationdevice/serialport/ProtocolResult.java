package com.lhxy.istationdevice.serialport;

import com.lhxy.istationdevice.greendao.gen.BusLineModel;

/**
 * --
 * Created by 李凯 on 2018/11/29.
 */

public class ProtocolResult {

    private BusLineModel busLineModel;
    private byte[] mBufferBreak;

    public BusLineModel getBusLineModel() {
        return busLineModel;
    }

    public void setBusLineModel(BusLineModel busLineModel) {
        this.busLineModel = busLineModel;
    }

    public byte[] getmBufferBreak() {
        return mBufferBreak;
    }

    public void setmBufferBreak(byte[] mBufferBreak) {
        this.mBufferBreak = mBufferBreak;
    }
}
