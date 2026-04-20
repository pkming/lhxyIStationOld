package com.lhxy.istationdevice.socket.request;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.ReportInfoModel;

import java.io.UnsupportedEncodingException;

/**
 * --
 * Created by 李凯 on 2018/10/24.
 */

public class GenerateReqPackage {

    private static long newsSerialNumber = 0;

    /**
     * 包头
     *
     * @param dataLength   数据长度
     * @param type         类型
     * @param sign         标志
     * @param serialNumber 序号
     */
    private static byte[] pkgHead(byte dataLength, byte[] type, byte sign, byte[] serialNumber) {
        byte[] mPkgHead = new byte[16];
        mPkgHead[0] = (byte) 0x01;
        mPkgHead[1] = (byte) 0x00;//版本号
        mPkgHead[2] = (byte) dataLength;
        mPkgHead[3] = (byte) 0x00;//数据长度

        mPkgHead[4] = (byte) type[0];
        mPkgHead[5] = (byte) type[1];//类型

        mPkgHead[6] = (byte) sign;
        mPkgHead[7] = (byte) 0x00;//标志

        //序号
        if (serialNumber != null && serialNumber.length > 0) {
            int index = 0;
            for (int i = 8; i < (8 + 4); i++) {
                mPkgHead[i] = serialNumber[index];
                index++;
            }
        } else {
            mPkgHead[8] = (byte) 0x01;
            mPkgHead[9] = (byte) 0x00;
            mPkgHead[10] = (byte) 0x00;
            mPkgHead[11] = (byte) 0x00;
        }

        //保留位
        for (int i = 12; i < (12 + 4); i++) {
            mPkgHead[i] = 0x00;
        }

        return mPkgHead;
    }

    /**
     * 生成心跳包
     *
     * @return
     */
    public static byte[] generateHeartbeat(byte[] serialNumber) {
        byte[] mPkgAll = new byte[32];
        try {
            newsSerialNumber++;
            byte[] byteHead = pkgHead((byte) 0x10, new byte[]{0x02, 0x10}, (byte) 0x04, serialNumber);
            for (int i = 0; i < byteHead.length; i++) {
                mPkgAll[i] = byteHead[i];
            }

            //保留位
            for (int i = 16; i < (16 + 16); i++) {
                mPkgAll[i] = 0x00;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        LogUtils.d("GenerateReqPackage", "心跳包send:" + JavaUtils.bytesToHexString(mPkgAll, mPkgAll.length));
        return mPkgAll;
    }

    /**
     * 设备注册
     *
     * @return
     */
    public static byte[] registerDevice() {
        byte[] mPkgAll = new byte[96];
        try {
            newsSerialNumber++;
            byte[] byteHead = pkgHead((byte) 0x50, new byte[]{0x03, 0x10}, (byte) 0x02, JavaUtils.longToBytes_Little(newsSerialNumber));
            for (int i = 0; i < byteHead.length; i++) {
                mPkgAll[i] = byteHead[i];
            }

            //设备ID
            String deviceID = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", AndroidUtils.getMacAddress());
            byte[] byteDeviceID = deviceID.getBytes("gb2312");
            int index = 0;
            for (; index < (20 - byteDeviceID.length); index++) {
                mPkgAll[16 + index] = 0x30;
            }

            for (int i = 0; i < byteDeviceID.length; i++) {
                mPkgAll[(16 + index)] = byteDeviceID[i];
                index++;
            }


            //设备名称
            String deviceName = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", AndroidUtils.getMacAddress());
            byte[] byteDeviceName = deviceName.getBytes("gb2312");
            index = 0;
            for (int i = 36; i < (36 + byteDeviceName.length); i++) {
                mPkgAll[i] = byteDeviceName[index];
                index++;
            }
            for (; index < 20; index++) {
                mPkgAll[36 + index] = 0x00;
            }

            //设备密码
            String devicePwd = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchPwd", "888888");
            byte[] byteDevicePwd = devicePwd.getBytes("gb2312");
            index = 0;
            for (int i = 56; i < (56 + byteDevicePwd.length); i++) {
                mPkgAll[i] = byteDevicePwd[index];
                index++;
            }
            for (; index < 20; index++) {
                mPkgAll[56 + index] = 0x00;
            }

            for (int i = 76; i < (76 + 4); i++) {
                mPkgAll[i] = 0x00;
            }

            //设备版本
            for (int i = 80; i < (80 + 16); i++) {
                mPkgAll[i] = 0x00;
            }

            LogUtils.d("GenerateReqPackage", "注册包send:" + JavaUtils.bytesToHexString(mPkgAll, mPkgAll.length));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return mPkgAll;
    }


    /**
     * 站点信息
     *
     * @return
     */
    public static byte[] siteInfo(ReportInfoModel reportInfoModel) {
        byte[] mPkgAll = new byte[100];
        try {
            newsSerialNumber++;
            byte[] byteHead = pkgHead((byte) 0x54, new byte[]{(byte) 0xAF, (byte) 0x10}, (byte) 0x02, JavaUtils.longToBytes_Little(newsSerialNumber));
            for (int i = 0; i < byteHead.length; i++) {
                mPkgAll[i] = byteHead[i];
            }

            //设备ID
            String deviceID = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", AndroidUtils.getMacAddress());
            byte[] byteDeviceID = deviceID.getBytes("gb2312");
            int index = 0;
            for (; index < (20 - byteDeviceID.length); index++) {
                mPkgAll[16 + index] = 0x30;
            }

            for (int i = 0; i < byteDeviceID.length; i++) {
                mPkgAll[(16 + index)] = byteDeviceID[i];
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
            for (int i = 36; i < (36 + byteBusLineName.length); i++) {
                mPkgAll[i] = byteBusLineName[index];
                index++;
            }
            for (; index < 20; index++) {
                mPkgAll[36 + index] = 0x00;
            }

            if (reportInfoModel.getDirection() == 1) {
                mPkgAll[56] = (byte) 0x00;
            } else {
                mPkgAll[56] = (byte) 0x01;
            }
            index = 0;
            for (; index < 3; index++) {
                mPkgAll[57 + index] = 0x00;
            }

            mPkgAll[60] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getStatus()), 16);
            index = 0;
            for (; index < 3; index++) {
                mPkgAll[61 + index] = 0x00;
            }

            //线路站点
            byte[] byteBusName=null;
            if(reportInfoModel.getBusName().trim().length()>14){
                byteBusName = (reportInfoModel.getBusName().trim().substring(0,12)+".").getBytes("gb2312");
            }else {
                byteBusName = reportInfoModel.getBusName().trim().getBytes("gb2312");
            }
            index = 0;
            for (int i = 64; i < (64 + byteBusName.length); i++) {
                mPkgAll[i] = byteBusName[index];
                index++;
            }
            for (; index < 16; index++) {
                mPkgAll[64 + index] = 0x00;
            }

            mPkgAll[80] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getSpeedLimit()), 16);
            index = 0;
            for (; index < 3; index++) {
                mPkgAll[81 + index] = 0x00;
            }

            //时间戳
            byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
            index = 0;
            for (int i = 84; i < (84 + 4); i++) {
                mPkgAll[i] = byteTime[index];
                index++;
            }
//            for (; index < 4; index++) {
//                mPkgAll[84 + index] = 0x00;
//            }

            mPkgAll[88] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getBusNo()), 16);
            index = 0;
            for (; index < 3; index++) {
                mPkgAll[89 + index] = 0x00;
            }

            //速度
            byte[] byteSpeed = JavaUtils.longToBytes_Little(reportInfoModel.getSpeed());
            mPkgAll[92] = byteSpeed[0];
            mPkgAll[93] = byteSpeed[1];
            mPkgAll[94] = byteSpeed[2];
            mPkgAll[95] = byteSpeed[3];
            mPkgAll[96] = (byte) 0x00;
            mPkgAll[97] = (byte) 0x00;
            mPkgAll[98] = (byte) 0x00;
            mPkgAll[99] = (byte) 0x00;

            LogUtils.d("GenerateReqPackage", "站点信息包send:" + JavaUtils.bytesToHexString(mPkgAll, mPkgAll.length));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        return mPkgAll;
    }

    /**
     * Gps上报消息
     *
     * @return
     */
    public static byte[] gpsReport(ReportInfoModel reportInfoModel) {
        byte[] mPkgAll = new byte[124];
        try {
            newsSerialNumber++;
            byte[] byteHead = pkgHead((byte) 0x6C, new byte[]{(byte) 0xAE, 0x10}, (byte) 0x08, JavaUtils.longToBytes_Little(newsSerialNumber));
            for (int i = 0; i < byteHead.length; i++) {
                mPkgAll[i] = byteHead[i];
            }

            //设备ID
            String deviceID = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", AndroidUtils.getMacAddress());
            byte[] byteDeviceID = deviceID.getBytes("gb2312");
            int index = 0;
            for (; index < (20 - byteDeviceID.length); index++) {
                mPkgAll[16 + index] = 0x30;
            }

            for (int i = 0; i < byteDeviceID.length; i++) {
                mPkgAll[(16 + index)] = byteDeviceID[i];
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
            for (int i = 36; i < (36 + byteBusLineName.length); i++) {
                mPkgAll[i] = byteBusLineName[index];
                index++;
            }
            for (; index < 20; index++) {
                mPkgAll[36 + index] = 0x00;
            }

            //时间戳
            byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
            index = 0;
            for (int i = 56; i < (56 + 4); i++) {
                mPkgAll[i] = byteTime[index];
                index++;
            }
//            for (; index < 4; index++) {
//                mPkgAll[56 + index] = 0x00;
//            }

            if(reportInfoModel.getLongitudeE().trim().toLowerCase().equals("e")){
                mPkgAll[60] = (byte) 0x31;
            }else {
                mPkgAll[60] = (byte) 0x30;
            }
//            byte[] byteLongitudeE = reportInfoModel.getLongitudeE().trim().getBytes("gb2312");
//            mPkgAll[60] = (byte) byteLongitudeE[0];

            //经度
            byte[] byteLongitude = reportInfoModel.getLongitude().trim().getBytes("gb2312");
            index = 0;
            for (int i = 61; i < (61 + byteLongitude.length); i++) {
                mPkgAll[i] = byteLongitude[index];
                index++;
            }
            for (; index < 23; index++) {
                mPkgAll[61 + index] = 0x00;
            }

            if(reportInfoModel.getLatitudeN().trim().toLowerCase().equals("n")){
                mPkgAll[84] = (byte) 0x31;
            }else {
                mPkgAll[84] = (byte) 0x30;
            }

//            byte[] byteLatitudeN = reportInfoModel.getLatitudeN().trim().getBytes("gb2312");
//            mPkgAll[84] = (byte) byteLatitudeN[0];

            //纬度
            byte[] byteLatitude = reportInfoModel.getLatitude().trim().getBytes("gb2312");
            index = 0;
            for (int i = 85; i < (85 + byteLatitude.length); i++) {
                mPkgAll[i] = byteLatitude[index];
                index++;
            }
            for (; index < 23; index++) {
                mPkgAll[85 + index] = 0x00;
            }

            //速度
            byte[] byteSpeed = JavaUtils.longToBytes_Little(reportInfoModel.getSpeed());
            mPkgAll[108] = byteSpeed[0];
            mPkgAll[109] = byteSpeed[1];
            mPkgAll[110] = byteSpeed[2];
            mPkgAll[111] = byteSpeed[3];

            //方向角
            byte[] byteAngle = JavaUtils.longToBytes_Little(reportInfoModel.getAngle());
            mPkgAll[112] = byteAngle[0];
            mPkgAll[113] = byteAngle[1];
            mPkgAll[114] = byteAngle[2];
            mPkgAll[115] = byteAngle[3];

            if (reportInfoModel.getDirection() == 1) {
                mPkgAll[116] = (byte) 0x00;
            } else {
                mPkgAll[116] = (byte) 0x01;
            }

            mPkgAll[117] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getBusNo()), 16);
            mPkgAll[118] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getStatus()), 16);
            mPkgAll[119] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getOverSpeed()), 16);

            mPkgAll[120] = (byte) 0x00;
            mPkgAll[121] = (byte) 0x00;
            mPkgAll[122] = (byte) 0x00;
            mPkgAll[123] = (byte) 0x00;

            LogUtils.d("GenerateReqPackage", "上报消息send:" + JavaUtils.bytesToHexString(mPkgAll, mPkgAll.length));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return mPkgAll;
    }

    /**
     * 超速报警
     *
     * @return
     */
    public static byte[] speedAlarm(ReportInfoModel reportInfoModel) {
        byte[] mPkgAll = new byte[124];
        try {
            newsSerialNumber++;
            byte[] byteHead = pkgHead((byte) 0x6C, new byte[]{(byte) 0xB0, 0x10}, (byte) 0x02, JavaUtils.longToBytes_Little(newsSerialNumber));
            for (int i = 0; i < byteHead.length; i++) {
                mPkgAll[i] = byteHead[i];
            }

            //设备ID
            String deviceID = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", AndroidUtils.getMacAddress());
            byte[] byteDeviceID = deviceID.getBytes("gb2312");
            int index = 0;
            for (; index < (20 - byteDeviceID.length); index++) {
                mPkgAll[16 + index] = 0x30;
            }

            for (int i = 0; i < byteDeviceID.length; i++) {
                mPkgAll[(16 + index)] = byteDeviceID[i];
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
            for (int i = 36; i < (36 + byteBusLineName.length); i++) {
                mPkgAll[i] = byteBusLineName[index];
                index++;
            }
            for (; index < 20; index++) {
                mPkgAll[36 + index] = 0x00;
            }

            //司机
            if(reportInfoModel.getDriverName()!=null && !reportInfoModel.getDriverName().trim().equals("")) {
                byte[] byteDriverName = reportInfoModel.getDriverName().trim().getBytes("gb2312");
                index = 0;
                for (int i = 56; i < (56 + byteDriverName.length); i++) {
                    mPkgAll[i] = byteDriverName[index];
                    index++;
                }
                for (; index < 16; index++) {
                    mPkgAll[56 + index] = 0x00;
                }
            }else {
                for (int i = 56; i < (56 + 16); i++) {
                    mPkgAll[i] = 0x00;
                }
            }

            if (reportInfoModel.getDirection() == 1) {
                mPkgAll[72] = (byte) 0x00;
            } else {
                mPkgAll[72] = (byte) 0x01;
            }
            index = 0;
            for (; index < 3; index++) {
                mPkgAll[73 + index] = 0x00;
            }

            mPkgAll[76] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getStatus()), 16);
            index = 0;
            for (; index < 3; index++) {
                mPkgAll[77 + index] = 0x00;
            }

            //线路站点
            byte[] byteBusName=null;
            if(reportInfoModel.getBusName().trim().length()>14){
                byteBusName = (reportInfoModel.getBusName().trim().substring(0,12)+".").getBytes("gb2312");
            }else {
                byteBusName = reportInfoModel.getBusName().trim().getBytes("gb2312");
            }
            index = 0;
            for (int i = 80; i < (80 + byteBusName.length); i++) {
                mPkgAll[i] = byteBusName[index];
                index++;
            }
            for (; index < 16; index++) {
                mPkgAll[80 + index] = 0x00;
            }

            //时间戳
            byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
            index = 0;
            for (int i = 96; i < (96 + 4); i++) {
                mPkgAll[i] = byteTime[index];
                index++;
            }

            byte[] byteSpeedLimit = JavaUtils.longToBytes_Little(reportInfoModel.getSpeedLimit());
            mPkgAll[100]=byteSpeedLimit[0];
            mPkgAll[101]=byteSpeedLimit[1];
            mPkgAll[102]=byteSpeedLimit[2];
            mPkgAll[103]=byteSpeedLimit[3];

            //速度
            byte[] byteSpeed = JavaUtils.longToBytes_Little(reportInfoModel.getSpeed());
            mPkgAll[104] = byteSpeed[0];
            mPkgAll[105] = byteSpeed[1];
            mPkgAll[106] = byteSpeed[2];
            mPkgAll[107] = byteSpeed[3];

            //开始时间
            byte[] byteStartTime = JavaUtils.longToBytes_Little((reportInfoModel.getStartTime()));
            index = 0;
            for (int i = 108; i < (108 + 4); i++) {
                mPkgAll[i] = byteStartTime[index];
                index++;
            }
//            for (; index < 4; index++) {
//                mPkgAll[108 + index] = 0x00;
//            }

            //持续时间
            byte[] byteContinueTime = JavaUtils.longToBytes_Little(reportInfoModel.getContinueTime());
            mPkgAll[112] = byteContinueTime[0];
            mPkgAll[113] = byteContinueTime[1];
            mPkgAll[114] = byteContinueTime[2];
            mPkgAll[115] = byteContinueTime[3];

            for (int i = 116; i < (116 + 8); i++) {
                mPkgAll[i] = 0x00;
            }

            LogUtils.d("GenerateReqPackage", "报警消息send:" + JavaUtils.bytesToHexString(mPkgAll, mPkgAll.length));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        return mPkgAll;
    }

    /**
     * 调度下发回复消息
     *
     * @return
     */
    public static byte[] dispatchReply(ReportInfoModel reportInfoModel) {
        byte[] mPkgAll = new byte[64];
        try {
            byte[] byteHead = pkgHead((byte) 0x30, new byte[]{(byte) 0x02,0x20}, (byte) 0x04, JavaUtils.hexToBytes(reportInfoModel.getSerialNumber()));
            for (int i = 0; i < byteHead.length; i++) {
                mPkgAll[i] = byteHead[i];
            }

            //设备ID
            String deviceID = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", AndroidUtils.getMacAddress());
            byte[] byteDeviceID = deviceID.getBytes("gb2312");
            int index = 0;
            for (; index < (20 - byteDeviceID.length); index++) {
                mPkgAll[16 + index] = 0x30;
            }

            for (int i = 0; i < byteDeviceID.length; i++) {
                mPkgAll[(16 + index)] = byteDeviceID[i];
                index++;
            }


            byte[] byteLineGuid = JavaUtils.longToBytes_Little(reportInfoModel.getLineGuid());
            index = 0;
            for (int i = 36; i < (36 + 4); i++) {
                mPkgAll[i] = byteLineGuid[index];
                index++;
            }

            mPkgAll[40] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getDirection()), 16);
            mPkgAll[41] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getScheduleNo()), 16);
            mPkgAll[42] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getTimesNo()), 16);
            mPkgAll[43] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getResult()), 16);

            for (int i = 44; i < (44 + 20); i++) {
                mPkgAll[i] = 0x00;
            }

            LogUtils.d("GenerateReqPackage", "回复消息send:" + JavaUtils.bytesToHexString(mPkgAll, mPkgAll.length));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        return mPkgAll;
    }


    /**
     * 下发回复
     *
     * @return
     */
    public static byte[] lowerReply(ReportInfoModel reportInfoModel) {
        byte[] mPkgAll = new byte[40];
        try {
            byte[] byteHead = pkgHead((byte) 0x18, new byte[]{(byte) 0x04,0x20}, (byte) 0x04, JavaUtils.hexToBytes(reportInfoModel.getSerialNumber()));
            for (int i = 0; i < byteHead.length; i++) {
                mPkgAll[i] = byteHead[i];
            }

            //设备ID
            String deviceID = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", AndroidUtils.getMacAddress());
            byte[] byteDeviceID = deviceID.getBytes("gb2312");
            int index = 0;
            for (; index < (20 - byteDeviceID.length); index++) {
                mPkgAll[16 + index] = 0x30;
            }

            for (int i = 0; i < byteDeviceID.length; i++) {
                mPkgAll[(16 + index)] = byteDeviceID[i];
                index++;
            }

            byte[] byteResult =JavaUtils.longToBytes_Little(reportInfoModel.getResult());
            index = 0;
            for (int i = 36; i < (36 + 4); i++) {
                mPkgAll[i] = byteResult[index];
                index++;
            }

            LogUtils.d("GenerateReqPackage", "下发回复send:" + JavaUtils.bytesToHexString(mPkgAll, mPkgAll.length));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        return mPkgAll;
    }


    /**
     * 司机签到签退
     *
     * @return
     */
    public static byte[] driversSignInOut(ReportInfoModel reportInfoModel) {
        byte[] mPkgAll = new byte[72];
        try {
            newsSerialNumber++;
            byte[] byteHead = pkgHead((byte) 0x38, new byte[]{(byte) 0xB4,0x10}, (byte) 0x02, JavaUtils.longToBytes_Little(newsSerialNumber));
            for (int i = 0; i < byteHead.length; i++) {
                mPkgAll[i] = byteHead[i];
            }

            //设备ID
            String deviceID = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", AndroidUtils.getMacAddress());
            byte[] byteDeviceID = deviceID.getBytes("gb2312");
            int index = 0;
            for (; index < (20 - byteDeviceID.length); index++) {
                mPkgAll[16 + index] = 0x30;
            }

            for (int i = 0; i < byteDeviceID.length; i++) {
                mPkgAll[(16 + index)] = byteDeviceID[i];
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
            for (int i = 36; i < (36 + byteBusLineName.length); i++) {
                mPkgAll[i] = byteBusLineName[index];
                index++;
            }
            for (; index < 20; index++) {
                mPkgAll[36 + index] = 0x00;
            }

            //时间戳
//            byte[] byteTime = JavaUtils.hexStringToByteArray(String.format("%08x", (System.currentTimeMillis() / 1000)));
            byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
            index = 0;
            for (int i = 56; i < (56 + 4); i++) {
                mPkgAll[i] = byteTime[index];
                index++;
            }
//            for (; index < 4; index++) {
//                mPkgAll[56 + index] = 0x00;
//            }

            byte[] byteCardNo = reportInfoModel.getCardNo().trim().getBytes("gb2312");
            index = 0;
            for (int i = 60; i < (60 + byteCardNo.length); i++) {
                mPkgAll[i] = byteCardNo[index];
                index++;
            }
            for (; index < 4; index++) {
                mPkgAll[60 + index] = 0x00;
            }

            //司机工号
            byte[] byteDriverId = JavaUtils.longToBytes_Little(reportInfoModel.getDriverId());
            index = 0;
            for (int i = 64; i < (64 + 4); i++) {
                mPkgAll[i] = byteDriverId[index];
                index++;
            }

            mPkgAll[68] = (byte) String.valueOf(reportInfoModel.getdStatus()).getBytes("gb2312")[0];
            mPkgAll[69] = (byte) 0x00;
            mPkgAll[70] = (byte) 0x00;
            mPkgAll[71] = (byte) 0x00;

            LogUtils.d("GenerateReqPackage", "司机签到签退send:" + JavaUtils.bytesToHexString(mPkgAll, mPkgAll.length));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        return mPkgAll;
    }

    /**
     * 发车上报信息
     *
     * @return
     */
    public static byte[] startBusReport(ReportInfoModel reportInfoModel) {
        byte[] mPkgAll = new byte[104];
        try {
            newsSerialNumber++;
            byte[] byteHead = pkgHead((byte) 0x58, new byte[]{(byte) 0x11,0x20}, (byte) 0x08, JavaUtils.longToBytes_Little(newsSerialNumber));
            for (int i = 0; i < byteHead.length; i++) {
                mPkgAll[i] = byteHead[i];
            }

            //设备ID
            String deviceID = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", AndroidUtils.getMacAddress());
            byte[] byteDeviceID = deviceID.getBytes("gb2312");
            int index = 0;
            for (; index < (20 - byteDeviceID.length); index++) {
                mPkgAll[16 + index] = 0x30;
            }

            for (int i = 0; i < byteDeviceID.length; i++) {
                mPkgAll[(16 + index)] = byteDeviceID[i];
                index++;
            }

            //时间戳
            byte[] byteTime = JavaUtils.longToBytes_Little((System.currentTimeMillis() / 1000));
            index = 0;
            for (int i = 36; i < (36 + 4); i++) {
                mPkgAll[i] = byteTime[index];
                index++;
            }
//            for (; index < 4; index++) {
//                mPkgAll[36 + index] = 0x00;
//            }

            //线路名称
            byte[] byteBusLineName=null;
            if(reportInfoModel.getBusLineName().trim().length()>18){
                byteBusLineName = (reportInfoModel.getBusLineName().trim().substring(0,16)+".").getBytes("gb2312");
            }else {
                byteBusLineName = reportInfoModel.getBusLineName().trim().getBytes("gb2312");
            }

            index = 0;
            for (int i = 40; i < (40 + byteBusLineName.length); i++) {
                mPkgAll[i] = byteBusLineName[index];
                index++;
            }
            for (; index < 20; index++) {
                mPkgAll[40 + index] = 0x00;
            }

            byte[] byteLineGuid = JavaUtils.longToBytes_Little(reportInfoModel.getLineGuid());
            index = 0;
            for (int i = 60; i < (60 + 4); i++) {
                mPkgAll[i] = byteLineGuid[index];
                index++;
            }

            mPkgAll[64] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getDirection()), 16);
            mPkgAll[65] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getScheduleNo()), 16);
            mPkgAll[66] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getTimesNo()), 16);

            byte[] byteBusName = reportInfoModel.getBusName().trim().getBytes("gb2312");
            index = 0;
            for (int i = 67; i < (67 + byteBusName.length); i++) {
                mPkgAll[i] = byteBusName[index];
                index++;
            }
            for (; index < 37; index++) {
                mPkgAll[67 + index] = 0x00;
            }

            LogUtils.d("GenerateReqPackage", "发车上报信息send:" + JavaUtils.bytesToHexString(mPkgAll, mPkgAll.length));

        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        return mPkgAll;
    }


}
