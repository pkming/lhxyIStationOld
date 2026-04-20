package com.lhxy.istationdevice.serialport;

import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;

import java.io.UnsupportedEncodingException;
import java.util.List;

/**
 * 通达的协议
 * Created by 李凯 on 2018/11/16.
 * <p>
 * 命令数据格式
 * 一帧数据，由帧头 + 帧头项 + 数据项 + 校验 + 帧尾组成
 */
public class LHXYProtocol implements ProtocolGenerate {

    /**
     * 报站协议
     *
     * @param busLineModel
     */
    @Override
    public byte[] createNewspaperStation(BusLineModel busLineModel) {
        try {
            byte[] byteBusName = busLineModel.getBusName().getBytes("gb2312");
            byte[] mBufferBreak = new byte[32 + byteBusName.length];
            mBufferBreak[0] = (byte) 0x7E;//帧头
            mBufferBreak[1] = (byte) 0xFF;//目标地址
            mBufferBreak[2] = (byte) 0x01;//源地址
            mBufferBreak[3] = (byte) 0x03;//消息帧类型
            mBufferBreak[4] = (byte) 0x01;//流水号
            byte[] bytesLength = JavaUtils.intToBytesBig(23 + byteBusName.length);
            mBufferBreak[5] = (byte) bytesLength[2];
            mBufferBreak[6] = (byte) bytesLength[3];

            mBufferBreak[7] = (byte) 0x02;
            mBufferBreak[8] = (byte) 0x00;
            mBufferBreak[9] = (byte) 0x01;
            if (busLineModel.getDirection() == 1) {
                mBufferBreak[10] = (byte) 0x01;
            } else {
                mBufferBreak[10] = (byte) 0x02;
            }

            mBufferBreak[11] = (byte) 0x03;
            mBufferBreak[12] = (byte) 0x00;
            mBufferBreak[13] = (byte) 0x01;
            mBufferBreak[14] = (byte) 0x05;

            mBufferBreak[15] = (byte) 0x04;
            mBufferBreak[16] = (byte) 0x00;
            mBufferBreak[17] = (byte) 0x01;
            if (busLineModel.getStationType() == 0) {
                mBufferBreak[18] = (byte) 0x01;
            } else {
                mBufferBreak[18] = (byte) 0x02;
            }

            mBufferBreak[19] = (byte) 0x05;
            mBufferBreak[20] = (byte) 0x00;
            mBufferBreak[21] = (byte) 0x01;
            mBufferBreak[22] = (byte) Integer.parseInt(Integer.toHexString((busLineModel.getBusNo() + 1)), 16);

            mBufferBreak[23] = (byte) 0x08;
            mBufferBreak[24] = (byte) 0x00;
            mBufferBreak[25] = (byte) Integer.parseInt(Integer.toHexString(byteBusName.length), 16);
            int n = 0;
            for (int i = 26; i < 26 + byteBusName.length; i++) {//线路名
                mBufferBreak[i] = (byte) byteBusName[n];
                n++;
            }

            mBufferBreak[(26 + byteBusName.length)] = (byte) 0xA0;
            mBufferBreak[(27 + byteBusName.length)] = (byte) 0x00;
            mBufferBreak[(28 + byteBusName.length)] = (byte) 0x01;
            mBufferBreak[(29 + byteBusName.length)] = (byte) 0x03;

            mBufferBreak[(30 + byteBusName.length)] = (byte) 0x00;
            mBufferBreak[(31 + byteBusName.length)] = (byte) 0x7F;
            LogUtils.d("LHXYProtocol", "createNewspaperStation send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
            return mBufferBreak;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    /**
     * 线路名协议
     *
     * @param busLineModel
     */
    @Override
    public byte[] createLineName(BusLineModel busLineModel) {
        try {
            byte[] byteBusLineName = busLineModel.getBusLineName().getBytes("gb2312");
            byte[] byteStartBusName = busLineModel.getStartBusName().getBytes("gb2312");
            byte[] byteEndBusName = busLineModel.getEndBusName().getBytes("gb2312");

            int dataSize = byteBusLineName.length + byteStartBusName.length + byteEndBusName.length + byteStartBusName.length + byteEndBusName.length;

            byte[] mBufferBreak = new byte[dataSize + 32];
            mBufferBreak[0] = (byte) 0x7E;//帧头
            mBufferBreak[1] = (byte) 0xFF;//目标地址
            mBufferBreak[2] = (byte) 0x01;//源地址
            mBufferBreak[3] = (byte) 0x04;//消息帧类型
            mBufferBreak[4] = (byte) 0x01;//流水号
            byte[] bytesLength = JavaUtils.intToBytesBig(dataSize + 23);
            mBufferBreak[5] = (byte) bytesLength[2];
            mBufferBreak[6] = (byte) bytesLength[3];
            mBufferBreak[7] = (byte) 0x31;
            mBufferBreak[8] = (byte) 0x00;
            mBufferBreak[9] = (byte) Integer.parseInt(Integer.toHexString(byteBusLineName.length), 16);

            int n = 0;
            for (int i = 10; i < 10 + byteBusLineName.length; i++) {//线路名
                mBufferBreak[i] = (byte) byteBusLineName[n];
                n++;
            }

            mBufferBreak[(10 + byteBusLineName.length)] = (byte) 0x32;
            mBufferBreak[(11 + byteBusLineName.length)] = (byte) 0x00;
            mBufferBreak[(12 + byteBusLineName.length)] = (byte) Integer.parseInt(Integer.toHexString(byteStartBusName.length), 16);

            n = 0;
            for (int i = (13 + byteBusLineName.length); i < (13 + byteStartBusName.length + byteBusLineName.length); i++) {//起始站名
                mBufferBreak[i] = (byte) byteStartBusName[n];
                n++;
            }

            mBufferBreak[(13 + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x33;
            mBufferBreak[(14 + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x00;
            mBufferBreak[(15 + byteStartBusName.length + byteBusLineName.length)] = (byte) Integer.parseInt(Integer.toHexString(byteStartBusName.length), 16);
            n = 0;
            for (int i = (16 + byteStartBusName.length + byteBusLineName.length); i < (16 + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length); i++) {//起始站名2
                mBufferBreak[i] = (byte) byteStartBusName[n];
                n++;
            }


            mBufferBreak[(16 + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x34;
            mBufferBreak[(17 + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x00;
            mBufferBreak[(18 + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) Integer.parseInt(Integer.toHexString(byteEndBusName.length), 16);
            n = 0;
            for (int i = (19 + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length); i < (19 + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length); i++) {//终点站名
                mBufferBreak[i] = (byte) byteEndBusName[n];
                n++;
            }

            mBufferBreak[(19 + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x35;
            mBufferBreak[(20 + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x00;
            mBufferBreak[(21 + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) Integer.parseInt(Integer.toHexString(byteEndBusName.length), 16);
            n = 0;
            for (int i = (22 + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length); i < (22 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length); i++) {//终点站名
                mBufferBreak[i] = (byte) byteEndBusName[n];
                n++;
            }


            mBufferBreak[(22 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x02;
            mBufferBreak[(23 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x00;
            mBufferBreak[(24 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x01;
            if (busLineModel.getDirection() == 1) {
                mBufferBreak[(25 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x01;
            } else {
                mBufferBreak[(25 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x02;
            }
            mBufferBreak[(26 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0xB9;
            mBufferBreak[(27 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x00;
            mBufferBreak[(28 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x01;
            mBufferBreak[(29 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x03;

            mBufferBreak[(30 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x00;
            mBufferBreak[(31 + byteEndBusName.length + byteEndBusName.length + byteStartBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x7F;

            LogUtils.d("LHXYProtocol", "createLineName send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));

            return mBufferBreak;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    @Override
    public byte[] createLineState(BusLineModel busLineModel) {
        return new byte[0];
    }

    @Override
    public ProtocolResult createSiteInfo(List<BusLineModel> busLineModels) {
        ProtocolResult protocolResult = new ProtocolResult();
        int count = 0;
        byte[] mBufferBreakTmp = new byte[65535];
        try {
            for (int i = 0; i < busLineModels.size(); i++) {
                BusLineModel busLineModel = busLineModels.get(i);
                mBufferBreakTmp[count] = (byte) Integer.parseInt(Integer.toHexString((busLineModel.getBusNo() + 1)), 16);//序号
                byte[] byteBusNameTmp = busLineModel.getBusName().getBytes("gb2312");
                mBufferBreakTmp[count + 1] = (byte) Integer.parseInt(Integer.toHexString(byteBusNameTmp.length), 16);//中文站点名长度
                for (int j = 0; j < byteBusNameTmp.length; j++) {//站点名
                    mBufferBreakTmp[count + 2 + j] = (byte) byteBusNameTmp[j];
                }
                mBufferBreakTmp[count + byteBusNameTmp.length + 2] = (byte) 0x00;//英文站点名长度
                count += byteBusNameTmp.length + 3;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        byte[] mBufferBreak = new byte[count + 12];
        mBufferBreak[0] = (byte) 0x7E;//帧头
        mBufferBreak[1] = (byte) 0xFF;//目标地址
        mBufferBreak[2] = (byte) 0x01;//源地址
        mBufferBreak[3] = (byte) 0x10;//消息帧类型
        mBufferBreak[4] = (byte) 0x01;//流水号
        byte[] bytesLength = JavaUtils.intToBytesBig(count + 3);
        mBufferBreak[5] = (byte) bytesLength[2];
        mBufferBreak[6] = (byte) bytesLength[3];

        if (busLineModels.get(0).getDirection() == 1) {
            mBufferBreak[7] = (byte) 0x21;
        } else {
            mBufferBreak[7] = (byte) 0x22;
        }

        byte[] dataLength = JavaUtils.intToBytesBig(count);
        mBufferBreak[8] = (byte) dataLength[2];
        mBufferBreak[9] = (byte) dataLength[3];

        for (int i = 0; i < count; i++) {
            byte byteTmp = mBufferBreakTmp[i];
            mBufferBreak[10 + i] = byteTmp;
        }
        mBufferBreak[count + 10] = (byte) 0x00;
        mBufferBreak[count + 11] = (byte) 0x7F;
        LogUtils.d("LHXYProtocol", "createSiteInfo send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
        protocolResult.setmBufferBreak(mBufferBreak);
        return protocolResult;
    }

    @Override
    public byte[] createInternalScreen(BusLineModel busLineModel) {
        return new byte[0];
    }

    @Override
    public byte[] createServiceTone(byte byteValue) {
        byte[] mBufferBreak = new byte[7];
        mBufferBreak[0] = (byte) 0xAA;//帧头
        mBufferBreak[1] = (byte) 0x75;//目标地址
        mBufferBreak[2] = (byte) 0x05;
        mBufferBreak[3] = (byte) 0x01;
        mBufferBreak[4] = (byte) byteValue;
        mBufferBreak[5] = (byte) 0x0D;
        mBufferBreak[6] = (byte) 0x0A;
        return mBufferBreak;
    }


}
