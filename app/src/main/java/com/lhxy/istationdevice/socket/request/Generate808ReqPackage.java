package com.lhxy.istationdevice.socket.request;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.ReportInfoModel;

import org.apache.tools.ant.taskdefs.Java;

import java.util.Random;

import static android.icu.lang.UCharacter.JoiningGroup.FE;

/**
 * --
 * Created by 李凯 on 2018/10/24.
 */

public class Generate808ReqPackage {

    private static long newsSerialNumber = 0;
    private static Random rand = new Random();

    /**
     * 包头
     *
     * @param dataBodyLength 数据体长度
     * @param type           类型id
     * @param serialNumber   序号流水号
     */
    private static byte[] pkgHead(byte[] dataBodyLength, byte[] type, byte[] serialNumber, ReportInfoModel reportInfoModel) {
        byte[] mPkgHead = new byte[12];
        mPkgHead[0] = (byte) type[0];
        mPkgHead[1] = (byte) type[1];//消息ID
        mPkgHead[2] = (byte) dataBodyLength[0];
        mPkgHead[3] = (byte) dataBodyLength[1];//数据长度

        byte[] terminalIDByte = JavaUtils.str2Bcd(reportInfoModel.getTerminalID());
        int index = 0;
        if (terminalIDByte.length <= 5) {
            for (; index < terminalIDByte.length; index++) {
                mPkgHead[4 + index] = terminalIDByte[index];
            }
            while (index < 6) {
                mPkgHead[4 + index] = (byte) 0x00;
                index++;
            }
        } else {
            for (; index < 6; index++) {
                mPkgHead[4 + index] = terminalIDByte[index];
            }
        }


        mPkgHead[10] = (byte) serialNumber[0];
        mPkgHead[11] = (byte) serialNumber[1];//序号流水号
        return mPkgHead;
    }

    /**
     * 生成心跳包
     *
     * @return
     */
    public static byte[] generateHeartbeat(ReportInfoModel reportInfoModel) {
        byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
        byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(0), 16)}, new byte[]{(byte) 0x00, (byte) 0x02}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);
        byte[] pkgAll = new byte[mPkgHeadByte.length + 3];
        int state = 0;
        int index = 0;
        byte checkValue = 0x00;
        byte checkValueTmp = 0x00;
        for (int i = 0; i < (mPkgHeadByte.length + 3); i++) {
            switch (state) {
                case 0:
                    pkgAll[i] = (byte) 0x7e;
                    state = 1;
                    break;
                case 1:
                    checkValueTmp = mPkgHeadByte[index];
                    pkgAll[i] = checkValueTmp;
                    index++;
                    if (index >= mPkgHeadByte.length) {
                        index = 0;
                        state = 2;
                    }
                    break;
                case 2:
                    pkgAll[i] = checkValue;
                    state = 3;
                    break;
                case 3:
                    pkgAll[i] = (byte) 0x7e;
                    state = 4;
                    break;
            }
            if (i > 1) {
                checkValue = (byte) (checkValue ^ checkValueTmp);
            } else {
                checkValue = checkValueTmp;
            }
        }
        LogUtils.d("Generate808ReqPackage", "生成心跳包send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
        return escape(pkgAll);
    }

    /**
     * 设备注册
     *
     * @return
     */
    public static byte[] registerDevice(ReportInfoModel reportInfoModel) {
        try {
            byte[] mPkgBody = new byte[46];
            mPkgBody[0] = (byte) 0xab;
            mPkgBody[1] = (byte) 0xe0;//省域id
            mPkgBody[2] = (byte) 0xad;
            mPkgBody[3] = (byte) 0x0c;//市县域id
            mPkgBody[4] = (byte) 0x43;
            mPkgBody[5] = (byte) 0x54;
            mPkgBody[6] = (byte) 0x54;
            mPkgBody[7] = (byte) 0x49;
            mPkgBody[8] = (byte) 0x54;//制造商id“CTTIT”

            StringBuilder sb = new StringBuilder();
            sb.append("K80V");
            sb.append(String.valueOf(AndroidUtils.getLocalVersion()));
            String dbV = String.valueOf(GreenDaoUtils.getSingleTon().getDb().getVersion());
            if (dbV.length() == 1) {
                sb.append("0");
            }
            sb.append(dbV);
            LogUtils.d("Generate808ReqPackage", "终端型号:" + sb.toString());

            int index = 0;
            byte[] terminalModelByte=sb.toString().getBytes("gb2312");//终端型号“MDVR4G”
            for (; index < terminalModelByte.length; index++) {
                mPkgBody[9 + index] = terminalModelByte[index];
            }
            while (index < 20) {
                mPkgBody[9 + index] = (byte) 0x00;
                index++;
            }

            //终端ID
            byte[] terminalIDByte = reportInfoModel.getTerminalID().getBytes("gb2312");
            index = 0;
            for (; index < terminalIDByte.length; index++) {
                mPkgBody[29 + index] = terminalIDByte[index];
            }
            while (index < 7) {
                mPkgBody[29 + index] = (byte) 0x00;
                index++;
            }
            mPkgBody[36] = (byte) 0x00;//车牌颜色

            mPkgBody[37] = (byte) 0xd4;
            mPkgBody[38] = (byte) 0xc1;
            mPkgBody[39] = (byte) 0x42;
            mPkgBody[40] = (byte) 0x30;
            mPkgBody[41] = (byte) 0x30;
            mPkgBody[42] = (byte) 0x32;
            mPkgBody[43] = (byte) 0x33;
            mPkgBody[44] = (byte) 0x35;
            mPkgBody[45] = (byte) 0x00;//车辆标识

            byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
            byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x01, (byte) 0x00}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);

            byte[] pkgAll = new byte[mPkgBody.length + mPkgHeadByte.length + 3];

            int state = 0;
            index = 0;
            byte checkValue = 0x00;
            byte checkValueTmp = 0x00;
            for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
                switch (state) {
                    case 0:
                        pkgAll[i] = (byte) 0x7e;
                        state = 1;
                        break;
                    case 1:
                        checkValueTmp = mPkgHeadByte[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgHeadByte.length) {
                            index = 0;
                            state = 2;
                        }
                        break;
                    case 2:
                        checkValueTmp = mPkgBody[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgBody.length) {
                            index = 0;
                            state = 3;
                        }
                        break;
                    case 3:
                        pkgAll[i] = checkValue;
                        state = 4;
                        break;
                    case 4:
                        pkgAll[i] = (byte) 0x7e;
                        state = 5;
                        break;
                }
                if (i > 1) {
                    checkValue = (byte) (checkValue ^ checkValueTmp);
                } else {
                    checkValue = checkValueTmp;
                }
            }
            LogUtils.d("Generate808ReqPackage", "设备注册send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return escape(pkgAll);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new byte[0];
    }

    /**
     * 生成鉴权
     *
     * @return
     */
    public static byte[] generateAuthority(ReportInfoModel reportInfoModel) {

        byte[] mPkgBody = JavaUtils.hexStringToByteArray(reportInfoModel.getAuthorityData());
        byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
        byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x01, (byte) 0x02}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);
        byte[] pkgAll = new byte[mPkgHeadByte.length + mPkgBody.length + 3];
        int state = 0;
        int index = 0;
        byte checkValue = 0x00;
        byte checkValueTmp = 0x00;
        for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
            switch (state) {
                case 0:
                    pkgAll[i] = (byte) 0x7e;
                    state = 1;
                    break;
                case 1:
                    checkValueTmp = mPkgHeadByte[index];
                    pkgAll[i] = checkValueTmp;
                    index++;
                    if (index >= mPkgHeadByte.length) {
                        index = 0;
                        state = 2;
                    }
                    break;
                case 2:
                    checkValueTmp = mPkgBody[index];
                    pkgAll[i] = checkValueTmp;
                    index++;
                    if (index >= mPkgBody.length) {
                        index = 0;
                        state = 3;
                    }
                    break;
                case 3:
                    pkgAll[i] = checkValue;
                    state = 4;
                    break;
                case 4:
                    pkgAll[i] = (byte) 0x7e;
                    state = 5;
                    break;
            }
            if (i > 1) {
                checkValue = (byte) (checkValue ^ checkValueTmp);
            } else {
                checkValue = checkValueTmp;
            }
        }
        LogUtils.d("Generate808ReqPackage", "生成鉴权send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
        return escape(pkgAll);
    }

    /**
     * 位置信息汇报
     *
     * @return
     */
    public static byte[] positionInfoReport(ReportInfoModel reportInfoModel) {
        try {
            byte[] mPkgBody = new byte[34];
            mPkgBody[0] = (byte) 0x00;
            mPkgBody[1] = (byte) 0x00;
            mPkgBody[2] = (byte) 0x00;
            mPkgBody[3] = (byte) 0x00;//报警标识
            mPkgBody[4] = (byte) 0x00;
            mPkgBody[5] = (byte) 0x08;
            mPkgBody[6] = (byte) 0x00;
            mPkgBody[7] = (byte) 0x13;//状态位定义
            //纬度
            String[] langitudes = reportInfoModel.getLatitude().trim().split("\\.");
            if (langitudes.length > 1) {
                byte[] byteLatitude = JavaUtils.intToBytesBig(Integer.parseInt(langitudes[0] + langitudes[1]));
                for (int i = 0; i < byteLatitude.length; i++) {
                    mPkgBody[8 + i] = byteLatitude[i];
                }
            } else {
                byte[] byteLatitude = JavaUtils.intToBytesBig(Integer.parseInt(langitudes[0]));
                for (int i = 0; i < byteLatitude.length; i++) {
                    mPkgBody[8 + i] = byteLatitude[i];
                }
            }

            //经度
            String[] longitudes = reportInfoModel.getLongitude().trim().split("\\.");
            if (longitudes.length > 1) {
                byte[] byteLongitude = JavaUtils.intToBytesBig(Integer.parseInt(longitudes[0] + longitudes[1]));
                for (int i = 0; i < byteLongitude.length; i++) {
                    mPkgBody[12 + i] = byteLongitude[i];
                }
            } else {
                byte[] byteLongitude = JavaUtils.intToBytesBig(Integer.parseInt(longitudes[0]));
                for (int i = 0; i < byteLongitude.length; i++) {
                    mPkgBody[12 + i] = byteLongitude[i];
                }
            }
            mPkgBody[16] = (byte) 0x00;
            mPkgBody[17] = (byte) 0x00;

            byte[] mByteSpeed = JavaUtils.intToBytesBig(reportInfoModel.getSpeed());
            mPkgBody[18] = mByteSpeed[2];
            mPkgBody[19] = mByteSpeed[3];

            byte[] mByteAngle = JavaUtils.intToBytesBig(reportInfoModel.getAngle());
            mPkgBody[20] = mByteAngle[2];
            mPkgBody[21] = mByteAngle[3];

            byte[] terminalDataByte = JavaUtils.str2Bcd(reportInfoModel.getTerminalDate());
            int index = 0;
            if (terminalDataByte.length <= 5) {
                for (; index < terminalDataByte.length; index++) {
                    mPkgBody[22 + index] = terminalDataByte[index];
                }
                while (index < 6) {
                    mPkgBody[22 + index] = (byte) 0x00;
                    index++;
                }
            } else {
                for (; index < 6; index++) {
                    mPkgBody[22 + index] = terminalDataByte[index];
                }
            }

            mPkgBody[28] = (byte) 0x01;
            mPkgBody[29] = (byte) 0x04;
            byte[] byteTotalMileage = JavaUtils.intToBytesBig(reportInfoModel.getTotalMileage());
            for (int i = 0; i < byteTotalMileage.length; i++) {
                mPkgBody[30 + i] = byteTotalMileage[i];
            }


            byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
            byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x02, (byte) 0x00}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);

            byte[] pkgAll = new byte[mPkgBody.length + mPkgHeadByte.length + 3];

            int state = 0;
            index = 0;
            byte checkValue = 0x00;
            byte checkValueTmp = 0x00;
            for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
                switch (state) {
                    case 0:
                        pkgAll[i] = (byte) 0x7e;
                        state = 1;
                        break;
                    case 1:
                        checkValueTmp = mPkgHeadByte[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgHeadByte.length) {
                            index = 0;
                            state = 2;
                        }
                        break;
                    case 2:
                        checkValueTmp = mPkgBody[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgBody.length) {
                            index = 0;
                            state = 3;
                        }
                        break;
                    case 3:
                        pkgAll[i] = checkValue;
                        state = 4;
                        break;
                    case 4:
                        pkgAll[i] = (byte) 0x7e;
                        state = 5;
                        break;
                }
                if (i > 1) {
                    checkValue = (byte) (checkValue ^ checkValueTmp);
                } else {
                    checkValue = checkValueTmp;
                }
            }

            LogUtils.d("Generate808ReqPackage", "生成位置信息汇报send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return escape(pkgAll);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    /**
     * 生成报站
     *
     * @return
     */
    public static byte[] generateReportStation(ReportInfoModel reportInfoModel) {
        try {
            byte[] mPkgBody = new byte[39];
            byte[] mLineNumberByte = JavaUtils.intToBytesBig(Integer.parseInt(reportInfoModel.getLineNumber()));
            for (int i = 0; i < mLineNumberByte.length; i++) {
                mPkgBody[i] = mLineNumberByte[i];
            }
            mPkgBody[4] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getStatus()), 16);
            mPkgBody[5] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getDirection()), 16);

            byte[] mByteBusNo = JavaUtils.intToBytesBig(reportInfoModel.getBusNo());
            mPkgBody[6] = (byte) 0x00;
            mPkgBody[7] = (byte) 0x00;
            mPkgBody[8] = (byte) mByteBusNo[2];
            mPkgBody[9] = (byte) mByteBusNo[3];
            mPkgBody[10] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getBusNo()), 16);
            mPkgBody[11] = (byte) 0x00;

            //纬度
            String[] langitudes = reportInfoModel.getLatitude().trim().split("\\.");
            if (langitudes.length > 1) {
                byte[] byteLatitude = JavaUtils.intToBytesBig(Integer.parseInt(langitudes[0] + langitudes[1]));
                for (int i = 0; i < byteLatitude.length; i++) {
                    mPkgBody[12 + i] = byteLatitude[i];
                }
            } else {
                byte[] byteLatitude = JavaUtils.intToBytesBig(Integer.parseInt(langitudes[0]));
                for (int i = 0; i < byteLatitude.length; i++) {
                    mPkgBody[12 + i] = byteLatitude[i];
                }
            }

            //经度
            String[] longitudes = reportInfoModel.getLongitude().trim().split("\\.");
            if (longitudes.length > 1) {
                byte[] byteLongitude = JavaUtils.intToBytesBig(Integer.parseInt(longitudes[0] + longitudes[1]));
                for (int i = 0; i < byteLongitude.length; i++) {
                    mPkgBody[16 + i] = byteLongitude[i];
                }
            } else {
                byte[] byteLongitude = JavaUtils.intToBytesBig(Integer.parseInt(longitudes[0]));
                for (int i = 0; i < byteLongitude.length; i++) {
                    mPkgBody[16 + i] = byteLongitude[i];
                }
            }

            mPkgBody[20] = (byte) 0x00;
            mPkgBody[21] = (byte) 0x00;

            byte[] mByteSpeed = JavaUtils.intToBytesBig(reportInfoModel.getSpeed());
            mPkgBody[22] = mByteSpeed[2];
            mPkgBody[23] = mByteSpeed[3];

            byte[] mByteAngle = JavaUtils.intToBytesBig(reportInfoModel.getAngle());
            mPkgBody[24] = mByteAngle[2];
            mPkgBody[25] = mByteAngle[3];

            byte[] terminalDataByte = JavaUtils.str2Bcd(reportInfoModel.getTerminalDate());
            int index = 0;
            if (terminalDataByte.length <= 5) {
                for (; index < terminalDataByte.length; index++) {
                    mPkgBody[26 + index] = terminalDataByte[index];
                }
                while (index < 6) {
                    mPkgBody[26 + index] = (byte) 0x00;
                    index++;
                }
            } else {
                for (; index < 6; index++) {
                    mPkgBody[26 + index] = terminalDataByte[index];
                }
            }

            mPkgBody[32] = (byte) 0x00;
            mPkgBody[33] = (byte) 0x00;
            mPkgBody[34] = (byte) 0x00;
            mPkgBody[35] = (byte) 0x00;

            mPkgBody[36] = (byte) 0x00;
            mPkgBody[37] = (byte) 0x00;
            mPkgBody[38] = (byte) 0x00;

            byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
            byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x0b, (byte) 0x02}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);

            byte[] pkgAll = new byte[mPkgBody.length + mPkgHeadByte.length + 3];

            int state = 0;
            index = 0;
            byte checkValue = 0x00;
            byte checkValueTmp = 0x00;
            for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
                switch (state) {
                    case 0:
                        pkgAll[i] = (byte) 0x7e;
                        state = 1;
                        break;
                    case 1:
                        checkValueTmp = mPkgHeadByte[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgHeadByte.length) {
                            index = 0;
                            state = 2;
                        }
                        break;
                    case 2:
                        checkValueTmp = mPkgBody[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgBody.length) {
                            index = 0;
                            state = 3;
                        }
                        break;
                    case 3:
                        pkgAll[i] = checkValue;
                        state = 4;
                        break;
                    case 4:
                        pkgAll[i] = (byte) 0x7e;
                        state = 5;
                        break;
                }
                if (i > 1) {
                    checkValue = (byte) (checkValue ^ checkValueTmp);
                } else {
                    checkValue = checkValueTmp;
                }
            }
            LogUtils.d("Generate808ReqPackage", "生成报站send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return escape(pkgAll);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    /**
     * 生成司机考勤
     *
     * @return
     */
    public static byte[] generateDriverAttendance(ReportInfoModel reportInfoModel) {
        try {
            byte[] mPkgBody = new byte[16];
            byte[] mLineNumberByte = JavaUtils.intToBytesBig(Integer.parseInt(reportInfoModel.getLineNumber()));
            for (int i = 0; i < mLineNumberByte.length; i++) {
                mPkgBody[i] = mLineNumberByte[i];
            }

            byte[] byteCardNo = JavaUtils.hexStringToByteArray(reportInfoModel.getCardNo());
            int index = 0;
            if (byteCardNo.length <= 3) {
                for (; index < byteCardNo.length; index++) {
                    mPkgBody[4 + index] = byteCardNo[index];
                }
                while (index < 4) {
                    mPkgBody[4 + index] = (byte) 0x00;
                    index++;
                }
            } else {
                for (; index < 4; index++) {
                    mPkgBody[4 + index] = byteCardNo[index];
                }
            }


            byte[] terminalDataByte = JavaUtils.str2Bcd(reportInfoModel.getTerminalDate());
            index = 0;
            if (terminalDataByte.length <= 5) {
                for (; index < terminalDataByte.length; index++) {
                    mPkgBody[8 + index] = terminalDataByte[index];
                }
                while (index < 6) {
                    mPkgBody[8 + index] = (byte) 0x00;
                    index++;
                }
            } else {
                for (; index < 6; index++) {
                    mPkgBody[8 + index] = terminalDataByte[index];
                }
            }

            mPkgBody[14] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getdStatus()), 16);
            mPkgBody[15] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getType()), 16);


            byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
            byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x0b, (byte) 0x05}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);

            byte[] pkgAll = new byte[mPkgBody.length + mPkgHeadByte.length + 3];

            int state = 0;
            index = 0;
            byte checkValue = 0x00;
            byte checkValueTmp = 0x00;
            for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
                switch (state) {
                    case 0:
                        pkgAll[i] = (byte) 0x7e;
                        state = 1;
                        break;
                    case 1:
                        checkValueTmp = mPkgHeadByte[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgHeadByte.length) {
                            index = 0;
                            state = 2;
                        }
                        break;
                    case 2:
                        checkValueTmp = mPkgBody[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgBody.length) {
                            index = 0;
                            state = 3;
                        }
                        break;
                    case 3:
                        pkgAll[i] = checkValue;
                        state = 4;
                        break;
                    case 4:
                        pkgAll[i] = (byte) 0x7e;
                        state = 5;
                        break;
                }
                if (i > 1) {
                    checkValue = (byte) (checkValue ^ checkValueTmp);
                } else {
                    checkValue = checkValueTmp;
                }
            }
            LogUtils.d("Generate808ReqPackage", "生成司机考勤send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return escape(pkgAll);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    /**
     * 通用应答
     *
     * @return
     */
    public static byte[] generateGeneralResponse(ReportInfoModel reportInfoModel) {
        try {
            byte[] mPkgBody = new byte[5];
            byte[] mResponseFlowByte = JavaUtils.hexStringToByteArray(reportInfoModel.getSerialNumber());
            mPkgBody[0] = mResponseFlowByte[0];
            mPkgBody[1] = mResponseFlowByte[1];
            byte[] mResponseIDByte = JavaUtils.hexStringToByteArray(reportInfoModel.getResponseID());
            mPkgBody[2] = mResponseIDByte[0];
            mPkgBody[3] = mResponseIDByte[1];
            mPkgBody[4] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getResult()), 16);

            byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
            byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x00, (byte) 0x01}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);

            byte[] pkgAll = new byte[mPkgBody.length + mPkgHeadByte.length + 3];

            int state = 0;
            int index = 0;
            byte checkValue = 0x00;
            byte checkValueTmp = 0x00;
            for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
                switch (state) {
                    case 0:
                        pkgAll[i] = (byte) 0x7e;
                        state = 1;
                        break;
                    case 1:
                        checkValueTmp = mPkgHeadByte[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgHeadByte.length) {
                            index = 0;
                            state = 2;
                        }
                        break;
                    case 2:
                        checkValueTmp = mPkgBody[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgBody.length) {
                            index = 0;
                            state = 3;
                        }
                        break;
                    case 3:
                        pkgAll[i] = checkValue;
                        state = 4;
                        break;
                    case 4:
                        pkgAll[i] = (byte) 0x7e;
                        state = 5;
                        break;
                }
                if (i > 1) {
                    checkValue = (byte) (checkValue ^ checkValueTmp);
                } else {
                    checkValue = checkValueTmp;
                }
            }
            LogUtils.d("Generate808ReqPackage", "生成文本信息应答send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return escape(pkgAll);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    /**
     * 生成违规信息
     *
     * @return
     */
    public static byte[] generateViolationInfo(ReportInfoModel reportInfoModel) {
        try {
            byte[] mPromptInfoByte = reportInfoModel.getPromptInfo().getBytes("gb2312");
            byte[] mPkgBody = new byte[31 + mPromptInfoByte.length];
            byte[] mLineNumberByte = JavaUtils.intToBytesBig(Integer.parseInt(reportInfoModel.getLineNumber()));
            for (int i = 0; i < mLineNumberByte.length; i++) {
                mPkgBody[i] = mLineNumberByte[i];
            }
            mPkgBody[4] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getOverSpeed()), 16);

            byte[] mSpeedByte = JavaUtils.intToBytesBig(reportInfoModel.getSpeed());
            mPkgBody[5] = mSpeedByte[2];
            mPkgBody[6] = mSpeedByte[3];

            byte[] mSpeedLimitByte = JavaUtils.intToBytesBig(reportInfoModel.getSpeedLimit());
            mPkgBody[7] = mSpeedLimitByte[2];
            mPkgBody[8] = mSpeedLimitByte[3];

            //纬度
            String[] langitudes = reportInfoModel.getLatitude().trim().split("\\.");
            if (langitudes.length > 1) {
                byte[] byteLatitude = JavaUtils.intToBytesBig(Integer.parseInt(langitudes[0] + langitudes[1]));
                for (int i = 0; i < byteLatitude.length; i++) {
                    mPkgBody[9 + i] = byteLatitude[i];
                }
            } else {
                byte[] byteLatitude = JavaUtils.intToBytesBig(Integer.parseInt(langitudes[0]));
                for (int i = 0; i < byteLatitude.length; i++) {
                    mPkgBody[9 + i] = byteLatitude[i];
                }
            }

            //经度
            String[] longitudes = reportInfoModel.getLongitude().trim().split("\\.");
            if (longitudes.length > 0) {
                byte[] byteLongitude = JavaUtils.intToBytesBig(Integer.parseInt(longitudes[0] + longitudes[1]));
                for (int i = 0; i < byteLongitude.length; i++) {
                    mPkgBody[13 + i] = byteLongitude[i];
                }
            } else {
                byte[] byteLongitude = JavaUtils.intToBytesBig(Integer.parseInt(longitudes[0]));
                for (int i = 0; i < byteLongitude.length; i++) {
                    mPkgBody[13 + i] = byteLongitude[i];
                }
            }

            mPkgBody[17] = (byte) 0x00;
            mPkgBody[18] = (byte) 0x00;

            mPkgBody[19] = mSpeedByte[2];
            mPkgBody[20] = mSpeedByte[3];

            //方向
            byte[] mByteAngle = JavaUtils.intToBytesBig(reportInfoModel.getAngle());
            mPkgBody[21] = mByteAngle[2];
            mPkgBody[22] = mByteAngle[3];

            //时间
            byte[] terminalDataByte = JavaUtils.str2Bcd(reportInfoModel.getTerminalDate());
            int index = 0;
            if (terminalDataByte.length <= 5) {
                for (; index < terminalDataByte.length; index++) {
                    mPkgBody[23 + index] = terminalDataByte[index];
                }
                while (index < 6) {
                    mPkgBody[23 + index] = (byte) 0x00;
                    index++;
                }
            } else {
                for (; index < 6; index++) {
                    mPkgBody[23 + index] = terminalDataByte[index];
                }
            }

            mPkgBody[29] = (byte) 0x00;

            index = 30;
            for (int i = 0; i < mPromptInfoByte.length; i++) {
                mPkgBody[index] = mPromptInfoByte[i];
                index++;
            }
            mPkgBody[index] = (byte) 0x00;

            byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
            byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x0b, (byte) 0x04}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);

            byte[] pkgAll = new byte[mPkgBody.length + mPkgHeadByte.length + 3];

            int state = 0;
            index = 0;
            byte checkValue = 0x00;
            byte checkValueTmp = 0x00;
            for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
                switch (state) {
                    case 0:
                        pkgAll[i] = (byte) 0x7e;
                        state = 1;
                        break;
                    case 1:
                        checkValueTmp = mPkgHeadByte[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgHeadByte.length) {
                            index = 0;
                            state = 2;
                        }
                        break;
                    case 2:
                        checkValueTmp = mPkgBody[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgBody.length) {
                            index = 0;
                            state = 3;
                        }
                        break;
                    case 3:
                        pkgAll[i] = checkValue;
                        state = 4;
                        break;
                    case 4:
                        pkgAll[i] = (byte) 0x7e;
                        state = 5;
                        break;
                }
                if (i > 1) {
                    checkValue = (byte) (checkValue ^ checkValueTmp);
                } else {
                    checkValue = checkValueTmp;
                }
            }
            LogUtils.d("Generate808ReqPackage", "生成违规信息send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return escape(pkgAll);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    /**
     * 生成线路切换信息
     *
     * @return
     */
    public static byte[] generateLineSwitchInfo(ReportInfoModel reportInfoModel) {
        try {
            byte[] mPkgBody = new byte[20];
            mPkgBody[0] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getType()), 16);
            byte[] mFirstLineNumberByte = JavaUtils.intToBytesBig(Integer.parseInt(reportInfoModel.getFirstLineNumber()));
            for (int i = 0; i < mFirstLineNumberByte.length; i++) {
                mPkgBody[1 + i] = mFirstLineNumberByte[i];
            }
            mPkgBody[5] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getFirstDirection()), 16);
            mPkgBody[6] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getFirstBusNo()), 16);

            byte[] mLineNumberByte = JavaUtils.intToBytesBig(Integer.parseInt(reportInfoModel.getLineNumber()));
            for (int i = 0; i < mLineNumberByte.length; i++) {
                mPkgBody[7 + i] = mLineNumberByte[i];
            }
            mPkgBody[11] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getDirection()), 16);
            mPkgBody[12] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getBusNo()), 16);

            //时间
            byte[] terminalDataByte = JavaUtils.str2Bcd(reportInfoModel.getTerminalDate());
            int index = 0;
            if (terminalDataByte.length <= 5) {
                for (; index < terminalDataByte.length; index++) {
                    mPkgBody[13 + index] = terminalDataByte[index];
                }
                while (index < 6) {
                    mPkgBody[13 + index] = (byte) 0x00;
                    index++;
                }
            } else {
                for (; index < 6; index++) {
                    mPkgBody[13 + index] = terminalDataByte[index];
                }
            }
            mPkgBody[19] = (byte) 0x00;

            byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
            byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x0b, (byte) 0x0e}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);

            byte[] pkgAll = new byte[mPkgBody.length + mPkgHeadByte.length + 3];

            int state = 0;
            index = 0;
            byte checkValue = 0x00;
            byte checkValueTmp = 0x00;
            for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
                switch (state) {
                    case 0:
                        pkgAll[i] = (byte) 0x7e;
                        state = 1;
                        break;
                    case 1:
                        checkValueTmp = mPkgHeadByte[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgHeadByte.length) {
                            index = 0;
                            state = 2;
                        }
                        break;
                    case 2:
                        checkValueTmp = mPkgBody[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgBody.length) {
                            index = 0;
                            state = 3;
                        }
                        break;
                    case 3:
                        pkgAll[i] = checkValue;
                        state = 4;
                        break;
                    case 4:
                        pkgAll[i] = (byte) 0x7e;
                        state = 5;
                        break;
                }
                if (i > 1) {
                    checkValue = (byte) (checkValue ^ checkValueTmp);
                } else {
                    checkValue = checkValueTmp;
                }
            }
            LogUtils.d("Generate808ReqPackage", "生成线路切换信息send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return escape(pkgAll);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    private static int requestMsgSerialNumber = 0;//请求消息流水号

    /**
     * 生成请求消息
     *
     * @return
     */
    public static byte[] generateRequestMessage(ReportInfoModel reportInfoModel) {
        try {
            byte[] mPkgBody = new byte[15];
            byte[] mLineNumberByte = JavaUtils.intToBytesBig(Integer.parseInt(reportInfoModel.getLineNumber()));
            for (int i = 0; i < mLineNumberByte.length; i++) {
                mPkgBody[i] = mLineNumberByte[i];
            }

            byte[] byteCardNo = JavaUtils.hexStringToByteArray(reportInfoModel.getCardNo());
            int index = 0;
            if (byteCardNo.length <= 3) {
                for (; index < byteCardNo.length; index++) {
                    mPkgBody[4 + index] = byteCardNo[index];
                }
                while (index < 4) {
                    mPkgBody[4 + index] = (byte) 0x00;
                    index++;
                }
            } else {
                for (; index < 4; index++) {
                    mPkgBody[4 + index] = byteCardNo[index];
                }
            }

            mPkgBody[8] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getType()), 16);
            //时间
            byte[] terminalDataByte = JavaUtils.str2Bcd(reportInfoModel.getTerminalDate());
            index = 0;
            if (terminalDataByte.length <= 5) {
                for (; index < terminalDataByte.length; index++) {
                    mPkgBody[9 + index] = terminalDataByte[index];
                }
                while (index < 6) {
                    mPkgBody[9 + index] = (byte) 0x00;
                    index++;
                }
            } else {
                for (; index < 6; index++) {
                    mPkgBody[9 + index] = terminalDataByte[index];
                }
            }
            requestMsgSerialNumber++;
            if (requestMsgSerialNumber >= 60000) {
                requestMsgSerialNumber = 1;
            }
            AppApplication.mapDispatch.put(String.valueOf(requestMsgSerialNumber), String.valueOf(reportInfoModel.getType()) + ";" + reportInfoModel.getContent());
            byte[] mSerialNumber = JavaUtils.intToBytesBig(requestMsgSerialNumber);
            byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x0b, (byte) 0x09}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);

            byte[] pkgAll = new byte[mPkgBody.length + mPkgHeadByte.length + 3];

            int state = 0;
            index = 0;
            byte checkValue = 0x00;
            byte checkValueTmp = 0x00;
            for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
                switch (state) {
                    case 0:
                        pkgAll[i] = (byte) 0x7e;
                        state = 1;
                        break;
                    case 1:
                        checkValueTmp = mPkgHeadByte[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgHeadByte.length) {
                            index = 0;
                            state = 2;
                        }
                        break;
                    case 2:
                        checkValueTmp = mPkgBody[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgBody.length) {
                            index = 0;
                            state = 3;
                        }
                        break;
                    case 3:
                        pkgAll[i] = checkValue;
                        state = 4;
                        break;
                    case 4:
                        pkgAll[i] = (byte) 0x7e;
                        state = 5;
                        break;
                }
                if (i > 1) {
                    checkValue = (byte) (checkValue ^ checkValueTmp);
                } else {
                    checkValue = checkValueTmp;
                }
            }
            LogUtils.d("Generate808ReqPackage", "生成请求消息send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return escape(pkgAll);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }


    /**
     * 生成升级通知消息
     *
     * @return
     */
    public static byte[] generateUpgradeNotification(ReportInfoModel reportInfoModel) {
        try {
            byte[] mPkgBody = new byte[4];
            byte[] mResponseFlowByte = JavaUtils.hexStringToByteArray(reportInfoModel.getSerialNumber());
            mPkgBody[0] = mResponseFlowByte[0];
            mPkgBody[1] = mResponseFlowByte[1];
            mPkgBody[2] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getUpgradeStatus()), 16);
            mPkgBody[3] = (byte) Integer.parseInt(Integer.toHexString(reportInfoModel.getUpgradeProgress()), 16);

            byte[] mSerialNumber = JavaUtils.intToBytesBig(rand.nextInt(60000));
            byte[] mPkgHeadByte = pkgHead(new byte[]{(byte) 0x00, (byte) Integer.parseInt(Integer.toHexString(mPkgBody.length), 16)}, new byte[]{(byte) 0x0b, (byte) 0x0a}, new byte[]{mSerialNumber[2], mSerialNumber[3]}, reportInfoModel);

            byte[] pkgAll = new byte[mPkgBody.length + mPkgHeadByte.length + 3];

            int state = 0;
            int index = 0;
            byte checkValue = 0x00;
            byte checkValueTmp = 0x00;
            for (int i = 0; i < (mPkgBody.length + mPkgHeadByte.length + 3); i++) {
                switch (state) {
                    case 0:
                        pkgAll[i] = (byte) 0x7e;
                        state = 1;
                        break;
                    case 1:
                        checkValueTmp = mPkgHeadByte[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgHeadByte.length) {
                            index = 0;
                            state = 2;
                        }
                        break;
                    case 2:
                        checkValueTmp = mPkgBody[index];
                        pkgAll[i] = checkValueTmp;
                        index++;
                        if (index >= mPkgBody.length) {
                            index = 0;
                            state = 3;
                        }
                        break;
                    case 3:
                        pkgAll[i] = checkValue;
                        state = 4;
                        break;
                    case 4:
                        pkgAll[i] = (byte) 0x7e;
                        state = 5;
                        break;
                }
                if (i > 1) {
                    checkValue = (byte) (checkValue ^ checkValueTmp);
                } else {
                    checkValue = checkValueTmp;
                }
            }
            LogUtils.d("Generate808ReqPackage", "生成升级通知消息send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return escape(pkgAll);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }


    public static int intercomBagSerialNumber = 0;//对讲流水号

    /**
     * 生成对讲包
     *
     * @return
     */
    public static byte[] generateIntercomBag(byte[] contentBytes, String terminalID, int channelNumber) {
        try {
//            LogUtils.d("Generate808ReqPackage", "getContentByte:" + reportInfoModel.getContentByte().length);
            byte[] pkgAll = new byte[26 + contentBytes.length];
            pkgAll[0] = 0x30;
            pkgAll[1] = 0x31;
            pkgAll[2] = 0x63;
            pkgAll[3] = 0x64;
            pkgAll[4] = (byte) 0x81;
            pkgAll[5] = (byte) 0x86;
            intercomBagSerialNumber++;
            byte[] mSerialNumber = JavaUtils.intToBytesBig(intercomBagSerialNumber);
            pkgAll[6] = mSerialNumber[2];
            pkgAll[7] = mSerialNumber[3];

            byte[] terminalIDByte = JavaUtils.str2Bcd(terminalID);
            int index = 0;
            if (terminalIDByte.length <= 5) {
                for (; index < terminalIDByte.length; index++) {
                    pkgAll[8 + index] = terminalIDByte[index];
                }
                while (index < 6) {
                    pkgAll[8 + index] = (byte) 0x00;
                    index++;
                }
            } else {
                for (; index < 6; index++) {
                    pkgAll[8 + index] = terminalIDByte[index];
                }
            }
            pkgAll[14] = (byte) Integer.parseInt(Integer.toHexString(channelNumber), 16);
            pkgAll[15] = 0x30;
            //时间戳
            byte[] terminalDataByte = JavaUtils.longToBytesBig(System.currentTimeMillis());
            for (int i = 0; i < terminalDataByte.length; i++) {
                pkgAll[16 + i] = terminalDataByte[i];
            }

            byte[] contentLength = JavaUtils.intToBytesBig(contentBytes.length);
            pkgAll[24] = contentLength[2];
            pkgAll[25] = contentLength[3];//长度
            for (int i = 0; i < contentBytes.length; i++) {
                pkgAll[26 + i] = contentBytes[i];
            }
//            LogUtils.d("Generate808ReqPackage", "生成对讲包send:" + JavaUtils.bytesToHexString(pkgAll, pkgAll.length));
            return pkgAll;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    private static byte[] escape(byte[] contentBytes) {
        byte[] pkgAll = new byte[255];
        int count = 0;
        int condition = contentBytes.length - 1;
        for (int i = 0; i < contentBytes.length; i++) {
            if (i < condition && i > 0 && contentBytes[i] == 0x7e) {
                pkgAll[count] = (byte) 0x7d;
                count++;
                pkgAll[count] = (byte) 0x02;
                count++;
            } else if (i < condition && i > 0 && contentBytes[i] == 0x7d) {
                pkgAll[count] = (byte) 0x7d;
                count++;
                pkgAll[count] = (byte) 0x01;
                count++;
            } else {
                pkgAll[count] = contentBytes[i];
                count++;
            }
        }

        byte[] pkgMain = new byte[count];
        for (int i = 0; i < count; i++) {
            pkgMain[i] = pkgAll[i];
        }

        LogUtils.d("Generate808ReqPackage", "转义后的应答send:" + JavaUtils.bytesToHexString(pkgMain, pkgMain.length));
        return pkgMain;
    }
}
