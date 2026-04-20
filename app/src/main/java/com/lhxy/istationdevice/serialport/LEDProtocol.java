package com.lhxy.istationdevice.serialport;

import com.lhxy.istationdevice.greendao.gen.BusLineModel;

import java.util.List;

/**
 * LED的协议
 * Created by 李凯 on 2018/11/16.
 * <p>
 * 命令数据格式
 * 一帧数据，由帧头 + 帧头项 + 数据项  + 帧尾组成
 */
public class LEDProtocol implements ProtocolGenerate {

    /**
     * 报站协议
     *
     * @param busLineModel
     */
    @Override
    public byte[] createNewspaperStation(BusLineModel busLineModel) {
        byte[] mBufferBreak = new byte[6];
        mBufferBreak[0] = (byte) 0x7E;//帧头
        mBufferBreak[1] = (byte) (byte) Integer.parseInt(Integer.toHexString(busLineModel.getBusNo()), 16);//站点序号
        mBufferBreak[2] = (byte) (byte) Integer.parseInt(Integer.toHexString(busLineModel.getStationType()), 16);
        mBufferBreak[3] = (byte) (byte) Integer.parseInt(Integer.toHexString(busLineModel.getCountStation()), 16);
        if(busLineModel.getDirection()==1){
            mBufferBreak[4] = (byte) (byte) Integer.parseInt(Integer.toHexString(0), 16);
        }else {
            mBufferBreak[4] = (byte) (byte) Integer.parseInt(Integer.toHexString(1), 16);
        }
        mBufferBreak[5] = (byte) 0x7F;
        return mBufferBreak;
    }

    @Override
    public byte[] createLineName(BusLineModel busLineModel) {
        return new byte[0];
    }

    @Override
    public byte[] createLineState(BusLineModel busLineModel) {
        return new byte[0];
    }

    @Override
    public ProtocolResult createSiteInfo(List<BusLineModel> busLineModels) {
        return null;
    }

    @Override
    public byte[] createInternalScreen(BusLineModel busLineModel) {
        return new byte[0];
    }

    @Override
    public byte[] createServiceTone(byte byteValue) {
        return new byte[0];
    }

}
