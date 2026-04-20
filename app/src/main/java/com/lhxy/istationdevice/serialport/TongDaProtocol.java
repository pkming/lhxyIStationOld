package com.lhxy.istationdevice.serialport;

import android.util.Log;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.language.SPUtil;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;

import java.io.UnsupportedEncodingException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通达的协议
 * Created by 李凯 on 2018/11/16.
 * <p>
 * 命令数据格式
 * 0xBB+ADDR+LEN+CMD+DATA0+…DATAN+SUML+SUMH+0x55
 * ADDR 硬件地址
 * LEN 除掉起始和末字符的字符串长度,等于5+数据长度,最长数据长度<=240
 * SUM除掉起始和末字符的字符和
 */
public class TongDaProtocol implements ProtocolGenerate {

    /**
     * 报站协议
     * 例子：
     * BB 字头
     * 10 硬件地址
     * 16 长度 除掉起始和末字符的字符串长度
     * 08 命令符
     * 83 bit7=1，进出站 站序
     * 9E bit7=1，上下行 总站数
     * 20 B8 DF C3 F7 D5 AF B4 E5 20 B5 BD C1 CB 20 报站字符
     * 1B 0B 校验
     * 55 末字符
     *
     * @param busLineModel
     */
    @Override
    public byte[] createNewspaperStation(BusLineModel busLineModel) {
        try {
            byte[] byteBusName;
            //进出站
            int stationType = 0;
            int seleLanguage = SPUtil.getInstance(AppApplication.getContext()).getSelectLanguage();
            if (busLineModel.getStationType() == 0) {
                stationType = 128 | busLineModel.getBusNo();
                if (seleLanguage == 3) {
                    byteBusName = ("ARRIVING:" + busLineModel.getBusName()).getBytes("gb2312");
                } else {
                    byteBusName = ("本站:" + busLineModel.getBusName()).getBytes("gb2312");
                }
            } else {
                stationType = 0 | busLineModel.getBusNo();
                if (seleLanguage == 3) {
                    byteBusName = ("NEXT STOP:" + busLineModel.getBusName()).getBytes("gb2312");
                } else {
                    byteBusName = ("下一站:" + busLineModel.getBusName()).getBytes("gb2312");
                }
            }

            int countLeng = 10 + byteBusName.length;
            byte[] mBufferBreak = new byte[12 + byteBusName.length];
            mBufferBreak[0] = (byte) 0xBB;
            mBufferBreak[1] = (byte) 0x10;
            mBufferBreak[2] = (byte) Integer.parseInt(Integer.toHexString(countLeng), 16);
            mBufferBreak[3] = (byte) 0x08;
            mBufferBreak[4] = (byte) Integer.parseInt(Integer.toHexString(stationType), 16);

            //上下行
            int direction = 0;
            if (busLineModel.getDirection() == 1) {
                direction = 0 | busLineModel.getCountStation();
            } else {
                direction = 128 | busLineModel.getCountStation();
            }
            mBufferBreak[5] = (byte) Integer.parseInt(Integer.toHexString(direction), 16);
            mBufferBreak[6] = (byte) 0x20;//空格

            int n = 0;
            for (int i = 7; i < 7 + byteBusName.length; i++) {//起始站名
                mBufferBreak[i] = (byte) byteBusName[n];
                n++;
            }

            mBufferBreak[7 + byteBusName.length] = (byte) 0x20;//空格
            mBufferBreak[8 + byteBusName.length] = (byte) 0x14;//时间
            int crc = JavaUtils.sumCheckINT(mBufferBreak, 1, (9 + byteBusName.length));
            byte[] byteSUM = JavaUtils.longToBytes_Little(crc);
            mBufferBreak[(9 + byteBusName.length)] = (byte) byteSUM[0];
            mBufferBreak[(10 + byteBusName.length)] = (byte) byteSUM[1];
            mBufferBreak[(11 + byteBusName.length)] = (byte) 0x55;

            Log.d("TongDaProtocol", "createNewspaperStation send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
            return mBufferBreak;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    /**
     * 线路名协议
     * 例子：
     * BB 字头
     * 10 硬件地址
     * 1E 长度 除掉起始和末字符的字符串长度
     * 02 命令符
     * 04 线路号长度
     * D0 C1 D5 AF
     * 08 起点长度
     * BF CD D4 CB D7 DC D5 BE
     * 0A 终点长度
     * D0 C1 D5 AF BF CD D4 CB D5 BE
     * 9F 11 校验
     * 55 字尾
     *
     * @param busLineModel
     */
    @Override
    public byte[] createLineName(BusLineModel busLineModel) {
        try {
            byte[] byteBusLineName = busLineModel.getBusLineName().getBytes("gb2312");
            byte[] byteStartBusName = busLineModel.getStartBusName().getBytes("gb2312");
            byte[] byteEndBusName = busLineModel.getEndBusName().getBytes("gb2312");

            int countLeng = 8 + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length;

            byte[] mBufferBreak = new byte[10 + byteBusLineName.length + byteStartBusName.length + byteEndBusName.length];
            mBufferBreak[0] = (byte) 0xBB;
            mBufferBreak[1] = (byte) 0x10;
            mBufferBreak[2] = (byte) Integer.parseInt(Integer.toHexString(countLeng), 16);
            mBufferBreak[3] = (byte) 0x02;
            mBufferBreak[4] = (byte) Integer.parseInt(Integer.toHexString(byteBusLineName.length), 16);


            int n = 0;
            for (int i = 5; i < 5 + byteBusLineName.length; i++) {//线路名
                mBufferBreak[i] = (byte) byteBusLineName[n];
                n++;
            }

            mBufferBreak[(5 + byteBusLineName.length)] = (byte) Integer.parseInt(Integer.toHexString(byteStartBusName.length), 16);

            n = 0;
            for (int i = (6 + byteBusLineName.length); i < (6 + byteStartBusName.length + byteBusLineName.length); i++) {//起始站名
                mBufferBreak[i] = (byte) byteStartBusName[n];
                n++;
            }

            mBufferBreak[(6 + byteStartBusName.length + byteBusLineName.length)] = (byte) Integer.parseInt(Integer.toHexString(byteEndBusName.length), 16);

            n = 0;
            for (int i = (7 + byteStartBusName.length + byteBusLineName.length); i < (7 + byteEndBusName.length + byteStartBusName.length + byteBusLineName.length); i++) {//起始站名
                mBufferBreak[i] = (byte) byteEndBusName[n];
                n++;
            }

            int crc = JavaUtils.sumCheckINT(mBufferBreak, 1, (7 + byteEndBusName.length + byteStartBusName.length + byteBusLineName.length));
            byte[] byteSUM = JavaUtils.longToBytes_Little(crc);
            mBufferBreak[(7 + byteEndBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) byteSUM[0];
            mBufferBreak[(8 + byteEndBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) byteSUM[1];
            mBufferBreak[(9 + byteEndBusName.length + byteStartBusName.length + byteBusLineName.length)] = (byte) 0x55;

            Log.d("TongDaProtocol", "createLineName send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
            return mBufferBreak;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    /**
     * 线路状态
     * 例子：
     * BB
     * 10
     * 0F 长度 除掉起始和末字符的字符串长度
     * 01 命令符
     * 45 14 24 03 10 18 时间 (分钟小时日期星期月份年份 45分14时24日星期三10月2018年)
     * 00 上行 00，下行 80
     * 00 (bit7=1 到站 bit7=0 离站, bit0-bit6当前站点序号)
     * 00 00 保留
     * C8 00
     * 55
     *
     * @param busLineModel
     * @return
     */
    @Override
    public byte[] createLineState(BusLineModel busLineModel) {
        Calendar cal = Calendar.getInstance();
        int weekOfYear = cal.get(Calendar.DAY_OF_WEEK);//一周的第几天
        String formatDate = JavaUtils.dateToString(new Date(), "yy/MM/dd/HH/mm/ss");

        byte[] mBufferBreak = new byte[17];
        mBufferBreak[0] = (byte) 0xBB;
        mBufferBreak[1] = (byte) 0x10;
        mBufferBreak[2] = (byte) Integer.parseInt(Integer.toHexString(15), 16);
        mBufferBreak[3] = (byte) 0x01;
        mBufferBreak[4] = (byte) Integer.parseInt(formatDate.split("/")[4], 16);
        mBufferBreak[5] = (byte) Integer.parseInt(formatDate.split("/")[3], 16);
        mBufferBreak[6] = (byte) Integer.parseInt(formatDate.split("/")[2], 16);
        mBufferBreak[7] = (byte) JavaUtils.getBytes((weekOfYear - 1))[0];
        mBufferBreak[8] = (byte) Integer.parseInt(formatDate.split("/")[1], 16);
        mBufferBreak[9] = (byte) Integer.parseInt(formatDate.split("/")[0], 16);

        //上下行
        int direction = 0;
        if (busLineModel.getDirection() == 1) {
            direction = 0;
        } else {
            direction = 80;
        }
        mBufferBreak[10] = (byte) Integer.parseInt(String.valueOf(direction), 16);

        //进出站
        int stationType = 0;
        if (busLineModel.getStationType() == 0) {
            stationType = 128 | busLineModel.getBusNo();
        } else {
            stationType = 0 | busLineModel.getBusNo();
        }
        mBufferBreak[11] = (byte) Integer.parseInt(Integer.toHexString(stationType), 16);
        mBufferBreak[12] = (byte) 0x00;
        mBufferBreak[13] = (byte) 0x00;
        int crc = CRC16.calcCrc16(mBufferBreak, 1, 13);
        String tmpjiaoye = String.format("0x%04x", crc).substring(2);
        mBufferBreak[14] = (byte) JavaUtils.hexStringToByteArray(tmpjiaoye)[1];
        mBufferBreak[15] = (byte) JavaUtils.hexStringToByteArray(tmpjiaoye)[0];
        mBufferBreak[16] = (byte) 0x55;
        return mBufferBreak;
    }

    @Override
    public ProtocolResult createSiteInfo(List<BusLineModel> busLineModels) {
        ProtocolResult protocolResult = new ProtocolResult();
        int count = 0;
        byte[] mBufferBreakTmp = new byte[240];
        try {
            for (int i = 0; i < busLineModels.size(); i++) {

                BusLineModel busLineModel = busLineModels.get(i);
                mBufferBreakTmp[count] = (byte) Integer.parseInt(Integer.toHexString(busLineModel.getBusNo()), 16);//序号

                byte[] byteBusNameTmp = busLineModel.getBusName().getBytes("gb2312");
                mBufferBreakTmp[count + 1] = (byte) Integer.parseInt(Integer.toHexString(byteBusNameTmp.length), 16);//站点名长度

                for (int j = 0; j < byteBusNameTmp.length; j++) {//站点名
                    mBufferBreakTmp[count + 2 + j] = (byte) byteBusNameTmp[j];
                }

                count += byteBusNameTmp.length + 2;

                if (count > 200) {
                    protocolResult.setBusLineModel(busLineModel);
                    mBufferBreakTmp[count] = (byte) 0xff;
                    break;
                } else {
                    if (i >= (busLineModels.size() - 1)) {
                        protocolResult.setBusLineModel(busLineModel);
                        mBufferBreakTmp[count] = (byte) 0xff;
                    }
                }
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        byte[] mBufferBreak = new byte[count + 8];
        mBufferBreak[0] = (byte) 0xBB;
        mBufferBreak[1] = (byte) 0x10;
        mBufferBreak[2] = (byte) Integer.parseInt(Integer.toHexString(count + 6), 16);
        mBufferBreak[3] = (byte) 0x11;
        mBufferBreak[4] = (byte) Integer.parseInt(Integer.toHexString(busLineModels.get(0).getCountStation()), 16);

        for (int i = 0; i < count; i++) {
            byte byteTmp = mBufferBreakTmp[i];
            mBufferBreak[5 + i] = byteTmp;
        }

        int crc = JavaUtils.sumCheckINT(mBufferBreak, 1, (count + 5));
        byte[] byteSUM = JavaUtils.longToBytes_Little(crc);
        mBufferBreak[(count + 5)] = (byte) byteSUM[0];
        mBufferBreak[(count + 6)] = (byte) byteSUM[1];
        mBufferBreak[(count + 7)] = (byte) 0x55;
        protocolResult.setmBufferBreak(mBufferBreak);
        Log.d("TongDaProtocol", "createSiteInfo send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
        return protocolResult;
    }

    @Override
    public byte[] createInternalScreen(BusLineModel busLineModel) {
        try {
            byte[] byteBusName;
            //进出站
            int stationType = 0;
            int seleLanguage = SPUtil.getInstance(AppApplication.getContext()).getSelectLanguage();
            if (busLineModel.getStationType() == 0) {
                stationType = 128 | busLineModel.getBusNo();
                if (seleLanguage == 3) {
                    byteBusName = ("ARRIVING:" + busLineModel.getBusName()).getBytes("gb2312");
                } else {
                    byteBusName = ("本站:" + busLineModel.getBusName()).getBytes("gb2312");
                }
            } else {
                stationType = 0 | busLineModel.getBusNo();
                if (seleLanguage == 3) {
                    byteBusName = ("NEXT STOP:" + busLineModel.getBusName()).getBytes("gb2312");
                } else {
                    byteBusName = ("下一站:" + busLineModel.getBusName()).getBytes("gb2312");
                }

            }

            int countLeng = 6 + byteBusName.length;
            byte[] mBufferBreak = new byte[8 + byteBusName.length];
            mBufferBreak[0] = (byte) 0xBB;
            mBufferBreak[1] = (byte) 0x10;
            mBufferBreak[2] = (byte) Integer.parseInt(Integer.toHexString(countLeng), 16);
            mBufferBreak[3] = (byte) 0x03;

            int n = 0;
            for (int i = 4; i < 4 + byteBusName.length; i++) {//起始站名
                mBufferBreak[i] = (byte) byteBusName[n];
                n++;
            }

            mBufferBreak[4 + byteBusName.length] = (byte) 0x14;//时间
            int crc = JavaUtils.sumCheckINT(mBufferBreak, 1, (5 + byteBusName.length));
            byte[] byteSUM = JavaUtils.longToBytes_Little(crc);
            mBufferBreak[(5 + byteBusName.length)] = (byte) byteSUM[0];
            mBufferBreak[(6 + byteBusName.length)] = (byte) byteSUM[1];
            mBufferBreak[(7 + byteBusName.length)] = (byte) 0x55;

            Log.d("TongDaProtocol", "createInternalScreen send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
            return mBufferBreak;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    @Override
    public byte[] createServiceTone(byte byteValue) {
        return new byte[0];
    }


}
