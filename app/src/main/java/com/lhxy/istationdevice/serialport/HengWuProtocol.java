package com.lhxy.istationdevice.serialport;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.language.SPUtil;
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
public class HengWuProtocol implements ProtocolGenerate {

    /**
     * 报站协议
     *
     * @param busLineModel
     */
    @Override
    public byte[] createNewspaperStation(BusLineModel busLineModel) {
        try {
            byte[] byteBusName;
            int seleLanguage = SPUtil.getInstance(AppApplication.getContext()).getSelectLanguage();
            if (busLineModel.getStationType() == 0) {
                if (seleLanguage == 5) {
                    byteBusName = ("Llegar:" + busLineModel.getBusName()).getBytes("gb2312");
                } else if (seleLanguage == 4 || seleLanguage == 3) {
                    byteBusName = ("ARRIVING:" + busLineModel.getBusName()).getBytes("gb2312");
                } else {
                    byteBusName = ("本站:" + busLineModel.getBusName()).getBytes("gb2312");
                }
            } else {
                if (seleLanguage == 5) {
                    byteBusName = ("Siguiente parada:" + busLineModel.getBusName()).getBytes("gb2312");
                } else if (seleLanguage == 4 || seleLanguage == 3) {
                    byteBusName = ("NEXT STOP:" + busLineModel.getBusName()).getBytes("gb2312");
                } else {
                    byteBusName = ("下一站:" + busLineModel.getBusName()).getBytes("gb2312");
                }
            }

            byte[] byteBusNameTmp = new byte[100];
            int count = 0;
            for (byte byteTmp : byteBusName) {
                if ("7e".equals(JavaUtils.bytesToHexString(new byte[]{byteTmp}, 1).toLowerCase())) {
                    byteBusNameTmp[count] = (byte) 0x7D;
                    count++;
                    byteBusNameTmp[count] = (byte) 0x01;
                    count++;
                    continue;
                } else if ("7d".equals(JavaUtils.bytesToHexString(new byte[]{byteTmp}, 1).toLowerCase())) {
                    byteBusNameTmp[count] = (byte) 0x7D;
                    count++;
                    byteBusNameTmp[count] = (byte) 0x00;
                    count++;
                    continue;
                }
                byteBusNameTmp[count] = byteTmp;
                count++;
            }
            byteBusName = new byte[count];
            for (int i = 0; i < count; i++) {
                byteBusName[i] = byteBusNameTmp[i];
            }

            byte[] mBufferBreak = new byte[40 + byteBusName.length];
            mBufferBreak[0] = (byte) 0x7E;//帧头
            mBufferBreak[1] = (byte) 0x43;//帧类型
            byte[] byteLengths=JavaUtils.intToBytesBig((36 + byteBusName.length));
            mBufferBreak[2] = (byte) byteLengths[2];//帧长度
            mBufferBreak[3] = (byte) byteLengths[3];
            mBufferBreak[4] = (byte) 0x00;//屏ID
            mBufferBreak[5] = (byte) 0x00;
            byte[] byteInstructions = "SHOW".getBytes("gb2312");
            int n = 0;
            for (int i = 6; i < 6 + byteInstructions.length; i++) {//指令
                mBufferBreak[i] = (byte) byteInstructions[n];
                n++;
            }

            mBufferBreak[6 + byteInstructions.length] = (byte) 0x01;//播放级别
            mBufferBreak[7 + byteInstructions.length] = (byte) 0x03;//退出的方式
//            String[] strDates = (JavaUtils.dateToString(new Date(), "hh:mm:ss").split(":"));
//            int endDate = (Integer.valueOf(strDates[0]) * 60 + Integer.valueOf(strDates[1])) * 60 + Integer.valueOf(strDates[2]);
//            byte[] byteEndDate=JavaUtils.intToBytesBig(endDate);
            mBufferBreak[8 + byteInstructions.length] = (byte) 0x00;//结束时间
            mBufferBreak[9 + byteInstructions.length] = (byte) 0x00;
            mBufferBreak[10 + byteInstructions.length] = (byte) 0x00;
            mBufferBreak[11 + byteInstructions.length] = (byte) 0x00;
            mBufferBreak[12 + byteInstructions.length] = (byte) 0x00;//播放时间
            mBufferBreak[13 + byteInstructions.length] = (byte) 0x00;
            mBufferBreak[14 + byteInstructions.length] = (byte) 0x03;//循环次数
            mBufferBreak[15 + byteInstructions.length] = (byte) 0x01;//显示项总数
            mBufferBreak[16 + byteInstructions.length] = (byte) 0x00;//文字，固定
            mBufferBreak[17 + byteInstructions.length] = (byte) 0x00;//颜色，固定
            mBufferBreak[18 + byteInstructions.length] = (byte) 0x00;//字体，固定
            mBufferBreak[19 + byteInstructions.length] = (byte) 0x00;//坐标1，固定
            mBufferBreak[20 + byteInstructions.length] = (byte) 0x00;//坐标2，固定
            mBufferBreak[21 + byteInstructions.length] = (byte) 0x10;//坐标3，固定
            mBufferBreak[22 + byteInstructions.length] = (byte) 0x02;//坐标4，固定
            mBufferBreak[23 + byteInstructions.length] = (byte) 0x00;//停留时间，固定
            mBufferBreak[24 + byteInstructions.length] = (byte) 0x00;
            mBufferBreak[25 + byteInstructions.length] = (byte) 0x01;//显示方式，左移，固定
            mBufferBreak[26 + byteInstructions.length] = (byte) 0x00;//显示式样，固定
            mBufferBreak[27 + byteInstructions.length] = (byte) 0x05;//滚动速度，固定
            mBufferBreak[28 + byteInstructions.length] = (byte) 0x01;//上滚行间距，固定
            mBufferBreak[29 + byteInstructions.length] = (byte) 0x00;//保留，固定
            mBufferBreak[30 + byteInstructions.length] = (byte) 0x00;
            mBufferBreak[31 + byteInstructions.length] = (byte) 0x00;//信息内容长度，13个字节，要计算
            mBufferBreak[32 + byteInstructions.length] = (byte) Integer.parseInt(Integer.toHexString(byteBusName.length), 16);
            n = 0;
            for (int i = (33 + byteInstructions.length); i < (33 + byteInstructions.length + byteBusName.length); i++) {//指令
                mBufferBreak[i] = (byte) byteBusName[n];
                n++;
            }
            int crc=JavaUtils.crcXModem(mBufferBreak,1,(32 + byteInstructions.length + byteBusName.length));
            String tmpjiaoye = String.format("0x%04x", crc).substring(2);
            byte[] byteJiaoye=JavaUtils.hexStringToByteArray(tmpjiaoye);
            mBufferBreak[(33 + byteInstructions.length + byteBusName.length)] = (byte) byteJiaoye[0];
            mBufferBreak[(34 + byteInstructions.length + byteBusName.length)] = (byte) byteJiaoye[1];
            mBufferBreak[(35 + byteInstructions.length + byteBusName.length)] = (byte) 0x7E;
            LogUtils.d("HengWuProtocol", "createNewspaperStation send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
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
            byte[] byteBusLineNameTmp = new byte[100];
            int count = 0;
            for (byte byteTmp : byteBusLineName) {
                if ("7e".equals(JavaUtils.bytesToHexString(new byte[]{byteTmp}, 1).toLowerCase())) {
                    byteBusLineNameTmp[count] = (byte) 0x7D;
                    count++;
                    byteBusLineNameTmp[count] = (byte) 0x01;
                    count++;
                    continue;
                } else if ("7d".equals(JavaUtils.bytesToHexString(new byte[]{byteTmp}, 1).toLowerCase())) {
                    byteBusLineNameTmp[count] = (byte) 0x7D;
                    count++;
                    byteBusLineNameTmp[count] = (byte) 0x00;
                    count++;
                    continue;
                }
                byteBusLineNameTmp[count] = byteTmp;
                count++;
            }
            byteBusLineName = new byte[count];
            for (int i = 0; i < count; i++) {
                byteBusLineName[i] = byteBusLineNameTmp[i];
            }

            byte[] byteStartBusName = busLineModel.getStartBusName().getBytes("gb2312");
            byte[] byteStartBusNameTmp = new byte[100];
            count = 0;
            for (byte byteTmp : byteStartBusName) {
                if ("7e".equals(JavaUtils.bytesToHexString(new byte[]{byteTmp}, 1).toLowerCase())) {
                    byteStartBusNameTmp[count] = (byte) 0x7D;
                    count++;
                    byteStartBusNameTmp[count] = (byte) 0x01;
                    count++;
                    continue;
                } else if ("7d".equals(JavaUtils.bytesToHexString(new byte[]{byteTmp}, 1).toLowerCase())) {
                    byteStartBusNameTmp[count] = (byte) 0x7D;
                    count++;
                    byteStartBusNameTmp[count] = (byte) 0x00;
                    count++;
                    continue;
                }
                byteStartBusNameTmp[count] = byteTmp;
                count++;
            }
            byteStartBusName = new byte[count];
            for (int i = 0; i < count; i++) {
                byteStartBusName[i] = byteStartBusNameTmp[i];
            }

            byte[] byteEndBusName = busLineModel.getEndBusName().getBytes("gb2312");
            byte[] byteEndBusNameTmp = new byte[100];
            count = 0;
            for (byte byteTmp : byteEndBusName) {
                if ("7e".equals(JavaUtils.bytesToHexString(new byte[]{byteTmp}, 1).toLowerCase())) {
                    byteEndBusNameTmp[count] = (byte) 0x7D;
                    count++;
                    byteEndBusNameTmp[count] = (byte) 0x01;
                    count++;
                    continue;
                } else if ("7d".equals(JavaUtils.bytesToHexString(new byte[]{byteTmp}, 1).toLowerCase())) {
                    byteEndBusNameTmp[count] = (byte) 0x7D;
                    count++;
                    byteEndBusNameTmp[count] = (byte) 0x00;
                    count++;
                    continue;
                }
                byteEndBusNameTmp[count] = byteTmp;
                count++;
            }
            byteEndBusName = new byte[count];
            for (int i = 0; i < count; i++) {
                byteEndBusName[i] = byteEndBusNameTmp[i];
            }

            byte[] mBufferBreak = new byte[19 + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length];
            mBufferBreak[0] = (byte) 0x7E;//帧头
            mBufferBreak[1] = (byte) 0x43;//帧类型
            byte[] byteLengths=JavaUtils.intToBytesBig((15 + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length));
            mBufferBreak[2] = (byte) byteLengths[2];//帧长度
            mBufferBreak[3] = (byte) byteLengths[3];
            mBufferBreak[4] = (byte) 0x00;//屏ID
            mBufferBreak[5] = (byte) 0x00;
            byte[] byteInstructions = "LIN1".getBytes("gb2312");
            int n = 0;
            for (int i = 6; i < 6 + byteInstructions.length; i++) {//指令
                mBufferBreak[i] = (byte) byteInstructions[n];
                n++;
            }
            mBufferBreak[6 + byteInstructions.length] = (byte) 0x80;//空调标识

            mBufferBreak[7 + byteInstructions.length] = (byte) Integer.parseInt(Integer.toHexString(byteBusLineName.length), 16);//线路号长度
            n = 0;
            for (int i = (8 + byteInstructions.length); i < (8 + byteInstructions.length + byteBusLineName.length); i++) {
                mBufferBreak[i] = (byte) byteBusLineName[n];
                n++;
            }

            mBufferBreak[8 + byteInstructions.length + byteBusLineName.length] = (byte) Integer.parseInt(Integer.toHexString(byteStartBusName.length), 16);//起点站中文长度
            n = 0;
            for (int i = (9 + byteInstructions.length + byteBusLineName.length); i < (9 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length); i++) {
                mBufferBreak[i] = (byte) byteStartBusName[n];
                n++;
            }

            mBufferBreak[9 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length] = (byte) 0x00;//保留
            mBufferBreak[10 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length] = (byte) Integer.parseInt(Integer.toHexString(byteEndBusName.length), 16);//终点站中文长度
            n = 0;
            for (int i = (11 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length); i < (11 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length); i++) {
                mBufferBreak[i] = (byte) byteEndBusName[n];
                n++;
            }
            mBufferBreak[11 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length] = (byte) 0x00;//保留
            int crc=JavaUtils.crcXModem(mBufferBreak,1,(11 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length));
            String tmpjiaoye = String.format("0x%04x", crc).substring(2);
            byte[] byteJiaoye=JavaUtils.hexStringToByteArray(tmpjiaoye);
            mBufferBreak[(12 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length)] = (byte) byteJiaoye[0];
            mBufferBreak[(13 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length)] = (byte) byteJiaoye[1];
            mBufferBreak[(14 + byteInstructions.length + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length)] = (byte) 0x7E;
            LogUtils.d("HengWuProtocol", "createLineName send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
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
