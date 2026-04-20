package com.lhxy.istationdevice.serialport;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.ReportInfoModel;

import java.io.IOException;

import android_serialport_api.ComBean;
import android_serialport_api.SerialHelper;

/**
 * DVR的协议
 * Created by 李凯 on 2018/11/16.
 * <p>
 * 命令数据格式
 * 包数据，由包头 + 命令字 + 数据长度 + 数据 + 校验和 + 包尾组成
 */
public class DVRProtocol {

    private Serial232Control serial232Control;

    private DVRProtocol() {
    }

    private static class SingletonHolder {
        private final static DVRProtocol instance = new DVRProtocol();
    }

    public static DVRProtocol getInstance() {
        return DVRProtocol.SingletonHolder.instance;
    }

    /**
     * 打开232串口
     */
    public void open232SerialPort() {
        try {
            if (serial232Control == null || !serial232Control.isOpen()) {
                String baudRate = (String) SPUserInfoUtils.get(AppApplication.getContext(), "RS232-1Baud", "9600");
                serial232Control = new Serial232Control(baudRate);
                serial232Control.open();
                handshakeThread = new HandshakeThread();
                handshakeThread.start();
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 按键事件消息
     *
     * @param bData 按键数据
     * @return
     */
    public void sendKey(byte bData) {
        if (serial232Control != null && serial232Control.isOpen() && dvrState) {
            byte[] mBufferBreak = new byte[10];
            mBufferBreak[0] = (byte) 0x55;//包头
            mBufferBreak[1] = (byte) 0x14;//命令字
            mBufferBreak[2] = (byte) 0x04;
            mBufferBreak[3] = (byte) 0x00;//数据长度
            mBufferBreak[4] = (byte) bData;//数据
            mBufferBreak[5] = (byte) 0x00;//保留位
            mBufferBreak[6] = (byte) 0x00;//保留位
            mBufferBreak[7] = (byte) 0x00;//保留位
            mBufferBreak[8] = JavaUtils.sumCheck(mBufferBreak, 8);//校验和
            mBufferBreak[9] = (byte) 0xAA;

            LogUtils.d("DVRProtocol", "send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
            serial232Control.send(mBufferBreak);
            mBufferBreak=null;
        }
    }

    /**
     * Gps上报消息
     *
     * @param reportInfoModel
     */
    public void sendGPSReport(ReportInfoModel reportInfoModel) {
        if (serial232Control != null && serial232Control.isOpen() && dvrState) {
            byte[] mBufferBreak = new byte[94];
            try {
                mBufferBreak[0] = (byte) 0x55;//帧头
                mBufferBreak[1] = (byte) 0x05;//帧类型
                mBufferBreak[2] = (byte) 0x58;//帧长度
                mBufferBreak[3] = (byte) 0x00;

                //线路名称
                byte[] byteBusLineName=null;
                if(reportInfoModel.getBusLineName().trim().length()>18){
                    byteBusLineName = (reportInfoModel.getBusLineName().trim().substring(0,16)+".").getBytes("gb2312");
                }else {
                    byteBusLineName = reportInfoModel.getBusLineName().trim().getBytes("gb2312");
                }

                int index = 0;
                for (int i = 4; i < (4 + byteBusLineName.length); i++) {
                    mBufferBreak[i] = byteBusLineName[index];
                    index++;
                }
                for (; index < 20; index++) {
                    mBufferBreak[4 + index] = 0x00;
                }

                //时间戳
                byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
                index = 0;
                for (int i = 24; i < (24 + 4); i++) {
                    mBufferBreak[i] = byteTime[index];
                    index++;
                }
//            for (; index < 4; index++) {
//                mBufferBreak[24 + index] = 0x00;
//            }

//                byte[] byteLongitudeE = reportInfoModel.getLongitudeE().trim().getBytes("gb2312");
//                mBufferBreak[28] = (byte) byteLongitudeE[0];

                if(reportInfoModel.getLongitudeE().trim().toLowerCase().equals("e")){
                    mBufferBreak[28] = (byte) 0x31;
                }else {
                    mBufferBreak[28] = (byte) 0x30;
                }

                //经度
                byte[] byteLongitude = reportInfoModel.getLongitude().trim().getBytes("gb2312");
                index = 0;
                for (int i = 29; i < (29 + byteLongitude.length); i++) {
                    mBufferBreak[i] = byteLongitude[index];
                    index++;
                }
                for (; index < 23; index++) {
                    mBufferBreak[29 + index] = 0x00;
                }

                if(reportInfoModel.getLatitudeN().trim().toLowerCase().equals("n")){
                    mBufferBreak[52] = (byte) 0x31;
                }else {
                    mBufferBreak[52] = (byte) 0x30;
                }

//                byte[] byteLatitudeN = reportInfoModel.getLatitudeN().trim().getBytes("gb2312");
//                mBufferBreak[52] = (byte) byteLatitudeN[0];

                //纬度
                byte[] byteLatitude = reportInfoModel.getLatitude().trim().getBytes("gb2312");
                index = 0;
                for (int i = 53; i < (53 + byteLatitude.length); i++) {
                    mBufferBreak[i] = byteLatitude[index];
                    index++;
                }
                for (; index < 23; index++) {
                    mBufferBreak[53 + index] = 0x00;
                }

                //速度
                byte[] byteSpeed = JavaUtils.longToBytes_Little(reportInfoModel.getSpeed());

                mBufferBreak[76] = byteSpeed[0];
                mBufferBreak[77] = byteSpeed[1];
                mBufferBreak[78] = byteSpeed[2];
                mBufferBreak[79] = byteSpeed[3];

                //方向角
                byte[] byteAngle = JavaUtils.longToBytes_Little(reportInfoModel.getAngle());
                mBufferBreak[80] = byteAngle[0];
                mBufferBreak[81] = byteAngle[1];
                mBufferBreak[82] = byteAngle[2];
                mBufferBreak[83] = byteAngle[3];

                if (reportInfoModel.getDirection() == 1) {
                    mBufferBreak[84] = (byte) 0x00;
                } else {
                    mBufferBreak[84] = (byte) 0x01;
                }

                mBufferBreak[85] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getBusNo()), 16);
                mBufferBreak[86] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getStatus()), 16);
                mBufferBreak[87] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getOverSpeed()), 16);

                mBufferBreak[88] = (byte) 0x00;
                mBufferBreak[89] = (byte) 0x00;
                mBufferBreak[90] = (byte) 0x00;
                mBufferBreak[91] = (byte) 0x00;
                mBufferBreak[92] = JavaUtils.sumCheck(mBufferBreak, 92);//校验和
                mBufferBreak[93] = (byte) 0xAA;

                LogUtils.d("DVRProtocol", "send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
                serial232Control.send(mBufferBreak);
                mBufferBreak=null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 站点信息上报
     *
     * @param reportInfoModel
     */
    public void sendSiteInfo(ReportInfoModel reportInfoModel) {
        if (serial232Control != null && serial232Control.isOpen() && dvrState) {
            byte[] mBufferBreak = new byte[70];
            try {
                mBufferBreak[0] = (byte) 0x55;//帧头
                mBufferBreak[1] = (byte) 0x06;//帧类型
                mBufferBreak[2] = (byte) 0x40;
                mBufferBreak[3] = (byte) 0x00;//帧长度

                //线路名称
                byte[] byteBusLineName=null;
                if(reportInfoModel.getBusLineName().trim().length()>18){
                    byteBusLineName = (reportInfoModel.getBusLineName().trim().substring(0,16)+".").getBytes("gb2312");
                }else {
                    byteBusLineName = reportInfoModel.getBusLineName().trim().getBytes("gb2312");
                }

                int index = 0;
                for (int i = 4; i < (4 + byteBusLineName.length); i++) {
                    mBufferBreak[i] = byteBusLineName[index];
                    index++;
                }
                for (; index < 20; index++) {
                    mBufferBreak[4 + index] = 0x00;
                }

                if (reportInfoModel.getDirection() == 1) {
                    mBufferBreak[24] = (byte) 0x00;
                } else {
                    mBufferBreak[24] = (byte) 0x01;
                }
                index = 0;
                for (; index < 3; index++) {
                    mBufferBreak[25 + index] = 0x00;
                }


                mBufferBreak[28] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getStatus()), 16);
                index = 0;
                for (; index < 3; index++) {
                    mBufferBreak[29 + index] = 0x00;
                }

                //线路站点
                byte[] byteBusName=null;
                if(reportInfoModel.getBusName().trim().length()>18){
                    byteBusName = (reportInfoModel.getBusName().trim().substring(0,16)+".").getBytes("gb2312");
                }else {
                    byteBusName = reportInfoModel.getBusName().trim().getBytes("gb2312");
                }

                index = 0;
                for (int i = 32; i < (32 + byteBusName.length); i++) {
                    mBufferBreak[i] = byteBusName[index];
                    index++;
                }
                for (; index < 16; index++) {
                    mBufferBreak[32 + index] = 0x00;
                }

                mBufferBreak[48] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getSpeedLimit()), 16);
                index = 0;
                for (; index < 3; index++) {
                    mBufferBreak[49 + index] = 0x00;
                }

                //时间戳
                byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
                index = 0;
                for (int i = 52; i < (52 + 4); i++) {
                    mBufferBreak[i] = byteTime[index];
                    index++;
                }
//            for (; index < 4; index++) {
//                mBufferBreak[52 + index] = 0x00;
//            }

                mBufferBreak[56] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getBusNo()), 16);
                index = 0;
                for (; index < 3; index++) {
                    mBufferBreak[57 + index] = 0x00;
                }

                //速度
                byte[] byteSpeed = JavaUtils.longToBytes_Little(reportInfoModel.getSpeed());
                mBufferBreak[60] = byteSpeed[0];
                mBufferBreak[61] = byteSpeed[1];
                mBufferBreak[62] = byteSpeed[2];
                mBufferBreak[63] = byteSpeed[3];

                mBufferBreak[64] = (byte) 0x00;
                mBufferBreak[65] = (byte) 0x00;
                mBufferBreak[66] = (byte) 0x00;
                mBufferBreak[67] = (byte) 0x00;
                mBufferBreak[68] = JavaUtils.sumCheck(mBufferBreak, 68);//校验和
                mBufferBreak[69] = (byte) 0xAA;

                LogUtils.d("DVRProtocol", "send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
                serial232Control.send(mBufferBreak);
                mBufferBreak=null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 超速报警
     *
     * @param reportInfoModel
     */
    public void sendSpeedAlarm(ReportInfoModel reportInfoModel) {
        if (serial232Control != null && serial232Control.isOpen() && dvrState) {
            byte[] mBufferBreak = new byte[94];
            try {
                mBufferBreak[0] = (byte) 0x55;//帧头
                mBufferBreak[1] = (byte) 0x0B;//帧类型
                mBufferBreak[2] = (byte) 0x58;
                mBufferBreak[3] = (byte) 0x00;//帧长度

                //线路名称
                byte[] byteBusLineName=null;
                if(reportInfoModel.getBusLineName().trim().length()>18){
                    byteBusLineName = (reportInfoModel.getBusLineName().trim().substring(0,16)+".").getBytes("gb2312");
                }else {
                    byteBusLineName = reportInfoModel.getBusLineName().trim().getBytes("gb2312");
                }

                int index = 0;
                for (int i = 4; i < (4 + byteBusLineName.length); i++) {
                    mBufferBreak[i] = byteBusLineName[index];
                    index++;
                }
                for (; index < 20; index++) {
                    mBufferBreak[4 + index] = 0x00;
                }

                //司机
                if (reportInfoModel.getDriverName() != null && !reportInfoModel.getDriverName().trim().equals("")) {
                    byte[] byteDriverName = reportInfoModel.getDriverName().trim().getBytes("gb2312");
                    index = 0;
                    for (int i = 24; i < (24 + byteDriverName.length); i++) {
                        mBufferBreak[i] = byteDriverName[index];
                        index++;
                    }
                    for (; index < 16; index++) {
                        mBufferBreak[24 + index] = 0x00;
                    }
                } else {
                    for (int i = 24; i < (24 + 16); i++) {
                        mBufferBreak[i] = 0x00;
                    }
                }


                if (reportInfoModel.getDirection() == 1) {
                    mBufferBreak[40] = (byte) 0x00;
                } else {
                    mBufferBreak[40] = (byte) 0x01;
                }
                index = 0;
                for (; index < 3; index++) {
                    mBufferBreak[41 + index] = 0x00;
                }


                mBufferBreak[44] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getStatus()), 16);
                index = 0;
                for (; index < 3; index++) {
                    mBufferBreak[45 + index] = 0x00;
                }

                //线路站点
                byte[] byteBusName=null;
                if(reportInfoModel.getBusName().trim().length()>18){
                    byteBusName = (reportInfoModel.getBusName().trim().substring(0,16)+".").getBytes("gb2312");
                }else {
                    byteBusName = reportInfoModel.getBusName().trim().getBytes("gb2312");
                }
                index = 0;
                for (int i = 48; i < (48 + byteBusName.length); i++) {
                    mBufferBreak[i] = byteBusName[index];
                    index++;
                }
                for (; index < 16; index++) {
                    mBufferBreak[48 + index] = 0x00;
                }

                //时间戳
                byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
                index = 0;
                for (int i = 64; i < (64 + 4); i++) {
                    mBufferBreak[i] = byteTime[index];
                    index++;
                }

                //限速
                byte[] byteSpeedLimit = JavaUtils.longToBytes_Little(reportInfoModel.getSpeedLimit());
                mBufferBreak[68] = byteSpeedLimit[0];
                mBufferBreak[69] = byteSpeedLimit[1];
                mBufferBreak[70] = byteSpeedLimit[2];
                mBufferBreak[71] = byteSpeedLimit[3];

                //速度
                byte[] byteSpeed = JavaUtils.longToBytes_Little(reportInfoModel.getSpeed());
                mBufferBreak[72] = byteSpeed[0];
                mBufferBreak[73] = byteSpeed[1];
                mBufferBreak[74] = byteSpeed[2];
                mBufferBreak[75] = byteSpeed[3];

                //开始时间
                byte[] byteStartTime = JavaUtils.longToBytes_Little((reportInfoModel.getStartTime()));
                index = 0;
                for (int i = 76; i < (76 + 4); i++) {
                    mBufferBreak[i] = byteStartTime[index];
                    index++;
                }

                //持续时间
                byte[] byteContinueTime = JavaUtils.longToBytes_Little(reportInfoModel.getContinueTime());
                mBufferBreak[80] = byteContinueTime[0];
                mBufferBreak[81] = byteContinueTime[1];
                mBufferBreak[82] = byteContinueTime[2];
                mBufferBreak[83] = byteContinueTime[3];

                for (int i = 84; i < (84 + 8); i++) {
                    mBufferBreak[i] = 0x00;
                }

                mBufferBreak[92] = JavaUtils.sumCheck(mBufferBreak, 92);//校验和
                mBufferBreak[93] = (byte) 0xAA;

                LogUtils.d("DVRProtocol", "send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
                serial232Control.send(mBufferBreak);
                mBufferBreak=null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 司机签到签退
     *
     * @param reportInfoModel Drivers sign in and sign out
     */
    public void sendDriversSignInOut(ReportInfoModel reportInfoModel) {
        if (serial232Control != null && serial232Control.isOpen() && dvrState) {
            byte[] mBufferBreak = new byte[42];
            try {
                mBufferBreak[0] = (byte) 0x55;//帧头
                mBufferBreak[1] = (byte) 0x0D;//帧类型
                mBufferBreak[2] = (byte) 0x24;
                mBufferBreak[3] = (byte) 0x00;//帧长度

                //线路名称
                byte[] byteBusLineName=null;
                if(reportInfoModel.getBusLineName().trim().length()>18){
                    byteBusLineName = (reportInfoModel.getBusLineName().trim().substring(0,16)+".").getBytes("gb2312");
                }else {
                    byteBusLineName = reportInfoModel.getBusLineName().trim().getBytes("gb2312");
                }

                int index = 0;
                for (int i = 4; i < (4 + byteBusLineName.length); i++) {
                    mBufferBreak[i] = byteBusLineName[index];
                    index++;
                }
                for (; index < 20; index++) {
                    mBufferBreak[4 + index] = 0x00;
                }

                //时间戳
                byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
                index = 0;
                for (int i = 24; i < (24 + 4); i++) {
                    mBufferBreak[i] = byteTime[index];
                    index++;
                }

                if (reportInfoModel.getCardNo() != null && !reportInfoModel.getCardNo().trim().equals("")) {
                    byte[] byteCardNo = reportInfoModel.getCardNo().trim().getBytes("gb2312");
                    index = 0;
                    for (int i = 28; i < (28 + byteCardNo.length); i++) {
                        mBufferBreak[i] = byteCardNo[index];
                        index++;
                    }
                    for (; index < 4; index++) {
                        mBufferBreak[28 + index] = 0x00;
                    }
                }else {
                    for (int i = 28; i < (28 + 4); i++) {
                        mBufferBreak[i] = 0x00;
                    }
                }

                byte[] byteDriverId = JavaUtils.longToBytes_Little(reportInfoModel.getDriverId());
                index = 0;
                for (int i = 32; i < (32 + 4); i++) {
                    mBufferBreak[i] = byteDriverId[index];
                    index++;
                }

                mBufferBreak[36] = (byte) String.valueOf(reportInfoModel.getdStatus()).getBytes("gb2312")[0];

                mBufferBreak[37] = (byte) 0x00;
                mBufferBreak[38] = (byte) 0x00;
                mBufferBreak[39] = (byte) 0x00;
                mBufferBreak[40] = JavaUtils.sumCheck(mBufferBreak, 40);//校验和
                mBufferBreak[41] = (byte) 0xAA;

                LogUtils.d("DVRProtocol", "send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
                serial232Control.send(mBufferBreak);
                mBufferBreak=null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 调度下发回复消息
     *
     * @param reportInfoModel
     */
    public void sendDispatchReply(ReportInfoModel reportInfoModel) {
        if (serial232Control != null && serial232Control.isOpen() && dvrState) {
            byte[] mBufferBreak = new byte[38];
            try {
                mBufferBreak[0] = (byte) 0x55;//帧头
                mBufferBreak[1] = (byte) 0x10;//帧类型
                mBufferBreak[2] = (byte) 0x20;
                mBufferBreak[3] = (byte) 0x00;//帧长度

                byte[] byteMsgSn = JavaUtils.longToBytes_Little(reportInfoModel.getMsgSn());
                int index = 0;
                for (int i = 4; i < (4 + 4); i++) {
                    mBufferBreak[i] = byteMsgSn[index];
                    index++;
                }

                byte[] byteLineGuid = JavaUtils.longToBytes_Little(reportInfoModel.getLineGuid());
                index = 0;
                for (int i = 8; i < (8 + 4); i++) {
                    mBufferBreak[i] = byteLineGuid[index];
                    index++;
                }

                mBufferBreak[12] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getDirection()), 16);
                mBufferBreak[13] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getScheduleNo()), 16);
                mBufferBreak[14] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getTimesNo()), 16);
                mBufferBreak[15] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getResult()), 16);

                for (int i = 16; i < (16 + 20); i++) {
                    mBufferBreak[i] = 0x00;
                }

                mBufferBreak[36] = JavaUtils.sumCheck(mBufferBreak, 36);//校验和
                mBufferBreak[37] = (byte) 0xAA;

                LogUtils.d("DVRProtocol", "send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
                serial232Control.send(mBufferBreak);
                mBufferBreak=null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 发车上报
     *
     * @param reportInfoModel
     */
    public void sendStartBusReport(ReportInfoModel reportInfoModel) {
        if (serial232Control != null && serial232Control.isOpen() && dvrState) {
            byte[] mBufferBreak = new byte[74];
            try {
                mBufferBreak[0] = (byte) 0x55;//帧头
                mBufferBreak[1] = (byte) 0x11;//帧类型
                mBufferBreak[2] = (byte) 0x44;
                mBufferBreak[3] = (byte) 0x00;//帧长度

                //时间戳
                byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
                int index = 0;
                for (int i = 4; i < (4 + 4); i++) {
                    mBufferBreak[i] = byteTime[index];
                    index++;
                }

                //线路名称
                byte[] byteBusLineName=null;
                if(reportInfoModel.getBusLineName().trim().length()>18){
                    byteBusLineName = (reportInfoModel.getBusLineName().trim().substring(0,16)+".").getBytes("gb2312");
                }else {
                    byteBusLineName = reportInfoModel.getBusLineName().trim().getBytes("gb2312");
                }
                index = 0;
                for (int i = 8; i < (8 + byteBusLineName.length); i++) {
                    mBufferBreak[i] = byteBusLineName[index];
                    index++;
                }
                for (; index < 20; index++) {
                    mBufferBreak[8 + index] = 0x00;
                }

                byte[] byteLineGuid = JavaUtils.longToBytes_Little(reportInfoModel.getLineGuid());
                index = 0;
                for (int i = 28; i < (28 + 4); i++) {
                    mBufferBreak[i] = byteLineGuid[index];
                    index++;
                }

//            if (reportInfoModel.getDirection() == 1) {
//                mBufferBreak[32] = (byte) 0x00;
//            } else {
//                mBufferBreak[32] = (byte) 0x01;
//            }
                mBufferBreak[32] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getDirection()), 16);
                mBufferBreak[33] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getScheduleNo()), 16);
                mBufferBreak[34] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getTimesNo()), 16);

//            byte[] byteBusName = reportInfoModel.getBusName().trim().getBytes("gb2312");
                index = 0;
                for (int i = 35; i < (35 + 37); i++) {
                    mBufferBreak[i] = 0x00;
                    index++;
                }
//            for (; index < 37; index++) {
//                mBufferBreak[35 + index] = 0x00;
//            }

                mBufferBreak[72] = JavaUtils.sumCheck(mBufferBreak, 72);//校验和
                mBufferBreak[73] = (byte) 0xAA;

                LogUtils.d("DVRProtocol", "send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
                serial232Control.send(mBufferBreak);
                mBufferBreak=null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 下发回复
     *
     * @param reportInfoModel
     */
    public void sendLowerReply(ReportInfoModel reportInfoModel) {
        if (serial232Control != null && serial232Control.isOpen() && dvrState) {
            byte[] mBufferBreak = new byte[14];
            try {
                mBufferBreak[0] = (byte) 0x55;//帧头
                mBufferBreak[1] = (byte) 0x13;//帧类型
                mBufferBreak[2] = (byte) 0x08;
                mBufferBreak[3] = (byte) 0x00;//帧长度
                byte[] byteMsgSn = JavaUtils.longToBytes_Little(reportInfoModel.getMsgSn());
                int index = 0;
                for (int i = 4; i < (4 + 4); i++) {
                    mBufferBreak[i] = byteMsgSn[index];
                    index++;
                }

                byte[] byteResult = JavaUtils.longToBytes_Little(reportInfoModel.getResult());
                index = 0;
                for (int i = 8; i < (8 + 4); i++) {
                    mBufferBreak[i] = byteResult[index];
                    index++;
                }

                mBufferBreak[12] = JavaUtils.sumCheck(mBufferBreak, 12);//校验和
                mBufferBreak[13] = (byte) 0xAA;

                LogUtils.d("DVRProtocol", "send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
                serial232Control.send(mBufferBreak);
                mBufferBreak=null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 握手消息
     *
     * @param bData
     */
    private void sendHandshake(byte bData) {
        byte[] mBufferBreak = new byte[6];
        mBufferBreak[0] = (byte) 0x55;//包头
        mBufferBreak[1] = (byte) bData;//命令字
        mBufferBreak[2] = (byte) 0x00;
        mBufferBreak[3] = (byte) 0x00;//数据长度
        mBufferBreak[4] = JavaUtils.sumCheck(mBufferBreak, 4);//校验和
        mBufferBreak[5] = (byte) 0xAA;
        if (serial232Control != null && serial232Control.isOpen()) {
            LogUtils.d("DVRProtocol", "send:" + JavaUtils.bytesToHexString(mBufferBreak, mBufferBreak.length));
            serial232Control.send(mBufferBreak);
        }
        mBufferBreak=null;
    }

    private boolean iHandshake = false;
    private int handshakeTime = 8000;
    private HandshakeThread handshakeThread = null;
    public long intervalTime = 0l;
    public boolean dvrState = false;

    private class HandshakeThread extends Thread {

        private boolean suspend = false;

        public void setSuspend(boolean suspend) {
            this.suspend = suspend;
        }

        @Override
        public void run() {
            super.run();
            while (!suspend) {
                sendHandshake((byte) 0x01);
                if ((System.currentTimeMillis() - intervalTime) > 42000) {
                    if (dvrCallback != null) {
                        dvrState = false;
                        dvrCallback.onResult("无效");
                    }
                    handshakeTime = 8000;
                }
                try {
                    Thread.sleep(handshakeTime);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private DVRCallback dvrCallback;

    public void setDvrCallback(DVRCallback dvrCallback) {
        this.dvrCallback = dvrCallback;
    }

    public interface DVRCallback {
        void onResult(String result);
    }

    // 串口的回调
    private class Serial232Control extends SerialHelper {

        public Serial232Control(String baudRate) {
            super("/dev/ttyS3", baudRate);
        }

        private StringBuffer receivedBuffer = new StringBuffer();

        protected void onDataReceived(ComBean paramComBean) {
            receivedBuffer.append(JavaUtils.bytesToHexString(paramComBean.bRec, paramComBean.bRec.length));
            paramComBean=null;
//            LogUtils.d("DVRProtocol", "result:" + receivedBuffer.toString());
            if (receivedBuffer.length() >= 8) {
                int contentLength = JavaUtils.byteToShort_HL(JavaUtils.hexToBytes(receivedBuffer.substring(4, 8)), 0);
                if(contentLength>=0){
                    if (receivedBuffer.length() >= ((6 + contentLength) * 2)) {
                        if (receivedBuffer.toString().toLowerCase().substring(0, 8).trim().equals("55020000")) {
                            intervalTime = System.currentTimeMillis();
                            handshakeTime = 20000;
                            if (dvrCallback != null) {
                                dvrCallback.onResult("有效");
                            }
                            dvrState = true;
                        } else if (dvrCallback != null) {
                            dvrCallback.onResult(receivedBuffer.substring(0, ((6 + contentLength) * 2)));
                        }
                        String msgTmp = receivedBuffer.substring((6 + contentLength) * 2);
                        receivedBuffer = new StringBuffer();
                        receivedBuffer.append(msgTmp);
                    }else if(!receivedBuffer.substring(0, 2).equals("55")){
                        receivedBuffer = new StringBuffer();
                    }
                }else {
                    receivedBuffer = new StringBuffer();
                }
            }
        }
    }

    public boolean isOpen() {
        if (serial232Control != null) {
            serial232Control.isOpen();
        }
        return false;
    }

    public void close232SerialPort() {

        if (handshakeThread != null) {
            handshakeThread.setSuspend(true);
        }

        if (serial232Control != null && serial232Control.isOpen()) {
            serial232Control.close();
        }

    }


}
