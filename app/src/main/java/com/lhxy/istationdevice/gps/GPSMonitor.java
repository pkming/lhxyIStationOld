package com.lhxy.istationdevice.gps;

import android.util.Log;

import com.lhxy.istationdevice.common.utils.JavaUtils;

import java.util.Locale;

/**
 * --
 * Created by 李凯 on 2018/9/5.
 */

public class GPSMonitor {

    static int m_dwParsedGPSType = 0; // 被解析的协议类型
    static int GPGSA = 1;
    static int GPGSV = 2;
    static int GPRMC = 4;

    public static int MAX_STAR_COUNT = 24;
    // 定位信息
    public static boolean bHasData; // 是否收到GPS数据
    public static boolean bValidData; // 数据是否有效(即是否定位)
    public static String wszLatitude; // 纬度 (ddmm.mmmm)
    public static String wszLongitude; // 经度 (dddmm.mmmm)
    public static String wSpeed; // 速度 (节)
    public static String wCourse; // 方向度数 (0-360)
    public static String wDate;//日期
    public static String wTime;//时间
    public static String wszLatitudeE;//东经
    public static String wszLatitudeN;//北纬
    public static String wAltitude = "0";//海拔
    public static int wUsedSatellites_gps; // 被用的卫星颗数
    public static int wSatellitesInView_gps; // 能见到的卫星通道数目(1~24)
    public static int wViewedSatellites_gps; // 已见到的卫星通道数目
    public static int wUsedSatellites_bd; // 被用的卫星颗数
    public static int wSatellitesInView_bd; // 能见到的卫星通道数目(1~24)
    public static int wViewedSatellites_bd; // 已见到的卫星通道数目
    public static int wID_gps[] = new int[MAX_STAR_COUNT]; // 卫星的ID(1~24)
    public static boolean bViewed_gps[] = new boolean[MAX_STAR_COUNT]; // 卫星是否可见
    public static boolean bValid_gps[] = new boolean[MAX_STAR_COUNT]; // 卫星是否有效(即定位)
    public static int wSNR_gps[] = new int[MAX_STAR_COUNT]; // 卫星信号强弱(0~359)
    public static int wID_bd[] = new int[MAX_STAR_COUNT]; // 卫星的ID(1~24)
    public static boolean bViewed_bd[] = new boolean[MAX_STAR_COUNT]; // 卫星是否可见
    public static boolean bValid_bd[] = new boolean[MAX_STAR_COUNT]; // 卫星是否有效(即定位)
    public static int wSNR_bd[] = new int[MAX_STAR_COUNT]; // 卫星信号强弱(0~359)
    public static int m_wUsedSatellitesID_gps[] = new int[MAX_STAR_COUNT]; // 被用的卫星的ID
    public static int m_wUsedSatellitesID_bd[] = new int[MAX_STAR_COUNT]; // 被用的卫星的ID

    // 解析协议的
    static int MAX_COUNT = 512;
    static boolean bFrameStarted = false;
    static byte abBuffer[] = new byte[MAX_COUNT];
    static int nPorIndex = 0;

    // 这里是传进来的GPS原始数据
    public static void getPortData(byte gpSrc[], int messageLen, GPSSerialPortResultListener gpsSerialPortResultListener) {

        // 需要一字节一字节的解析
        for (int i = 0; i < messageLen; i++) {
            switch (gpSrc[i]) {
                case '$': // 数据开始
                    bFrameStarted = true;
                    ClearArray(abBuffer, MAX_COUNT);
                    nPorIndex = 0;
                    abBuffer[nPorIndex++] = gpSrc[i];
                    break;
                case 10: // 数据结束 这里如果以*结束会有很多错的，
                    bFrameStarted = false;
                    // 后面不加*号了，有的地方会弄错
                    abBuffer[nPorIndex++] = gpSrc[i];
                    // abBuffer[nPorIndex++] = '\r';
                    // abBuffer[nPorIndex++] = '\n';

                    //
                    byte srcNewGpsInfo[] = new byte[nPorIndex];
                    System.arraycopy(abBuffer, 0, srcNewGpsInfo, 0, nPorIndex);
                    String strNewGpsInfo;
                    strNewGpsInfo = Function.Byte2ToString(srcNewGpsInfo, "GBK");
                    ProcessGPSData(strNewGpsInfo, gpsSerialPortResultListener);
                    srcNewGpsInfo = null;
                    break;
                default: // 有效数据
                    if (bFrameStarted && (nPorIndex < MAX_COUNT)) {
                        if (gpSrc[i] == 'M') {
                            int asdfadsfasdf = 0;
                            asdfadsfasdf++;
                        }
                        abBuffer[nPorIndex++] = gpSrc[i];

                        // Log.e("ProcessGPSData", Function.Byte2ToString(abBuffer,
                        // "GBK", nPorIndex));
                    }
            }
        }
    }

    private static void ProcessGPSData(String strNewGpsInfo, GPSSerialPortResultListener gpsSerialPortResultListener) {
        if (strNewGpsInfo == null)
            return;
        if (strNewGpsInfo.length() < 6)
            return;
        // 截取前6个
        String strCompare = strNewGpsInfo.substring(0, 6);
//        if (strCompare.equals("$GPGSA") || strCompare.equals("$BDGSA")) {
//            Log.e("ProcessGPSData", strNewGpsInfo);
//            ParseGPGSA(strNewGpsInfo);
//        }
//
//        if (strCompare.equals("$GPGSV") || strCompare.equals("$BDGSV")) {
//            Log.e("ProcessGPSData", strNewGpsInfo);
//            ParseGPGSV(strNewGpsInfo);
//        }

        if (strCompare.equals("$GNGGA") || strCompare.equals("$BDGGA")) {
            ParseGNGGA(strNewGpsInfo);
        }

        if (strCompare.equals("$GPRMC") || strCompare.equals("$BDRMC")
                || strCompare.equals("$GNRMC")) {
            ParseGPRMC(strNewGpsInfo, gpsSerialPortResultListener);
        }

    }

    //解析GNGGA数据
    //数据详解：$GNGGA,<1>,<2>,<3>,<4>,<5>,<6>,<7>,<8>,<9>,M,<10>,M,<11>,<12>*xx<CR><LF>
    //$GNGGA：起始引导符及语句格式说明(本句为GPS定位数据)；
    //<1> UTC 时间，格式为hhmmss.sss；
    //<2> 纬度，格式为ddmm.mmmm(第一位是零也将传送)；
    //<3> 纬度半球，N 或S(北纬或南纬)
    //<4> 经度，格式为dddmm.mmmm(第一位零也将传送)；
    //<5> 经度半球，E 或W(东经或西经)
    //<6> 定位质量指示，0=定位无效，1=定位有效；
    //<7>使用卫星数量，从00到12(第一个零也将传送)
    //<8>水平精确度，0.5到99.9
    //<9>天线离海平面的高度，-9999.9到9999.9米M指单位米
    //<10>大地水准面高度，-9999.9到9999.9米M指单位米
    //<11>差分GPS数据期限(RTCMSC-104)，最后设立RTCM传送的秒数量
    //<12>差分参考基站标号，从0000到1023(首位0也将传送)。
    // 解析内容：第9，10 个字段，海平面高度和大地水准面高度，单位是米
    //$GNGGA,114955.000,2842.4158,N,11549.5439,E,1,05,3.8,54.8,M,0.0,M,,*4F
    private static void ParseGNGGA(String strNewGpsInfo) {
        // 拆分字符串
        String[] strSplit = strNewGpsInfo.split(",");
        int nSize = strSplit.length;
        if (nSize != 15)
            return;
        if (!JavaUtils.isEmpty(strSplit[7])) {
            wUsedSatellites_gps = Integer.parseInt(strSplit[7]);//卫星颗数
        }
        wAltitude = strSplit[9]; // 海拔高度
    }

    // $GPRMC,<1>,<2>,<3>,<4>,<5>,<6>,<7>,<8>,<9>,<10>,<11>,<12>*hh
    // <1> UTC时间，hhmmss.sss(时分秒.毫秒)格式
    // <2> 定位状态，A=有效定位，V=无效定位
    // <3> 纬度ddmm.mmmm(度分)格式(前面的0也将被传输)
    // <4> 纬度半球N(北半球)或S(南半球)
    // <5> 经度dddmm.mmmm(度分)格式(前面的0也将被传输)
    // <6> 经度半球E(东经)或W(西经)
    // <7> 地面速率(000.0~999.9节，前面的0也将被传输)
    // <8> 地面航向(000.0~359.9度，以正北为参考基准，前面的0也将被传输)
    // <9> UTC日期，ddmmyy(日月年)格式
    // <10> 磁偏角(000.0~180.0度，前面的0也将被传输)
    // <11> 磁偏角方向，E(东)或W(西)
    // <12> 模式指示(仅NMEA0183 3.00版本输出，A=自主定位，D=差分，E=估算，N=数据无效)
    // *后hh为$到*所有字符的异或和
    // 012345678901234567890123456789012345678901234567890123456789012345678
    // $GPRMC,001429.000,V,,,,,,,,,,N
    // $GPRMC,161229.487,A,3723.2475,N,12158.3416,W,0.13,309.62,120598, ,*10
    private static void ParseGPRMC(String strNewGpsInfo, GPSSerialPortResultListener gpsSerialPortResultListener) {
        boolean bCurrentGps = true;
        if (strncmp(strNewGpsInfo, "$GPRMC", 6) == false)
            bCurrentGps = false;

        // 拆分字符串
        String[] strSplit = strNewGpsInfo.split(",");
        int nSize = strSplit.length;
        if (nSize != 14)
            return;

        wTime = strSplit[1]; // UTC时间，hhmmss.sss(时分秒.毫秒)格式

        // 检测是否定位
        bValidData = false;
        if (strSplit[2] != null) {
            if (strSplit[2].equals("A"))
                bValidData = true;
        }

        String wszLatitudeTmp = strSplit[3];
        if (!wszLatitudeTmp.trim().equals("")) {
//            if (wszLatitudeTmp.split("\\.")[1].length() > 4) {
//                wszLatitude = wszLatitudeTmp.substring(0, wszLatitudeTmp.length() - 1);
//            } else {
//                wszLatitude = wszLatitudeTmp;
//            }
            wszLatitude = String.format(Locale.CHINA, "%.4f", Double.valueOf(wszLatitudeTmp));
        } else {
            wszLatitude = wszLatitudeTmp; // 纬度 (ddmm.mmmm)
        }

        wszLatitudeN = strSplit[4]; //

        String wszLongitudeTmp = strSplit[5];
        if (!wszLongitudeTmp.trim().equals("")) {
//            if (wszLongitudeTmp.split("\\.")[1].length() > 4) {
//                wszLongitude = wszLongitudeTmp.substring(0, wszLongitudeTmp.length() - 1);
//            }else {
//                wszLongitude = wszLongitudeTmp;
//            }

            wszLongitude = String.format(Locale.CHINA, "%.4f", Double.valueOf(wszLongitudeTmp));
        } else {
            wszLongitude = wszLongitudeTmp; // 经度 (dddmm.mmmm)
        }

        wszLatitudeE = strSplit[6]; //
        wSpeed = strSplit[7]; // 速度 (节)
        wCourse = strSplit[8]; // 方向度数 (0-360)
        wDate = strSplit[9]; // UTC日期，ddmmyy(日月年)格式

        m_dwParsedGPSType |= GPRMC;

        if (gpsSerialPortResultListener != null) {
            gpsSerialPortResultListener.onSuccessResult();
        }

    }


    /*
     * $GPGSV,2,1,07,07,79,048,42,02,51,062,43,26,36,256,42,27,27,138,42*71
     * $GPGSV,2,2,07, 09,23,313,42, 04,19,159,41, 15,12,041,42 *41
     * (1)总的GSV语句电文数；2; (2)当前GSV语句号:1; (3)可视卫星总数:08;
     *
     * (4)PRN码（伪随机噪声码）　也可以认为是卫星编号 (5)仰角(00～90度):33度; (6)方位角(000～359度):240度;
     * (7)信噪比(00～99dB):45dB(后面依次为第10，16，17号卫星的信息);
     *
     * 总和校验域；标准格式：
     * 　$GPGSV，(1)，(2)，(3)，(4)，(5)，(6)，(7)，…(4),(5)，(6)，(7)*hh(CR)(LF)
     * 注：每条语句最多包括四颗卫星的信息，每颗卫星的信息有四个数据项
     */
    public static void ParseGPGSV(String strNewGpsInfo) {
        boolean bCurrentGps = true;
        if (strncmp(strNewGpsInfo, "$GPGSV", 6) == false)
            bCurrentGps = false;

        // 拆分串1
        String[] strSplit1 = strNewGpsInfo.split("\\*");
        if (strSplit1.length < 1)
            return;

        // 拆分字符串
        String[] strSplit = strSplit1[0].split(",");
        int nSize = strSplit.length;
        if (nSize < 4)
            return;
        if (strSplit[2] == null)
            return;
        if (strSplit[2].length() <= 0)
            return;

        if (!Function.isNumeric((strSplit[1])))
            return;
        if (!Function.isNumeric((strSplit[2])))
            return;
        if (!Function.isNumeric((strSplit[3])))
            return;

        // 收到第一条消息时获取卫星通道个数
        if (strSplit[2].length() == 1 && strSplit[2].equals("1")) {
            int nTong = 0;
            if (nSize < 4)
                return;
            if (strSplit[3] == null)
                return;
            if (strSplit[3].length() <= 0)
                return;

            nTong = Integer.valueOf(strSplit[3]).intValue();

            if (bCurrentGps) {
                wSatellitesInView_gps = nTong;
                wViewedSatellites_gps = 0;
                ClearStarInfo_gps();
            } else {
                wSatellitesInView_bd = nTong;
                wViewedSatellites_bd = 0;
                ClearStarInfo_bd();
            }
        }

        int nChannelCount = 4 * (Integer.valueOf(strSplit[2]).intValue() - 1);
        if (nChannelCount < 0)
            return;

        int iP = 4;
        while (iP < nSize) {
            if (bCurrentGps) {
                if (!Function.isNumeric((strSplit[iP]))
                        || strSplit[iP].length() == 0)
                    return;

                if (nChannelCount > MAX_STAR_COUNT)
                    return;

                wID_gps[nChannelCount] = Integer.valueOf(strSplit[iP])
                        .intValue();
                if (iP + 1 >= nSize || iP + 1 > MAX_STAR_COUNT)
                    return;
                iP++;
                if (iP + 1 >= nSize || iP + 1 > MAX_STAR_COUNT)
                    return;
                iP++;
                if (iP + 1 >= nSize || iP + 1 > MAX_STAR_COUNT)
                    return;
                iP++;

                if (strSplit[iP] == null) {
                    bViewed_gps[nChannelCount] = false;
                    wSNR_gps[nChannelCount] = 0;
                } else {
                    bViewed_gps[nChannelCount] = true;
                    wViewedSatellites_gps++;

                    if (!Function.isNumeric((strSplit[iP])))
                        return;
                    if (strSplit[iP].length() <= 0
                            || wSNR_gps[nChannelCount] >= 100) {
                        wSNR_gps[nChannelCount] = 0;

                        // Log.e("error snr > 100&0", strNewGpsInfo);
                    } else
                        wSNR_gps[nChannelCount] = Integer.valueOf(strSplit[iP])
                                .intValue();
                }
                iP++;

            } else {
                if (!Function.isNumeric((strSplit[iP])))
                    return;

                if (nChannelCount > MAX_STAR_COUNT)
                    return;
                wID_bd[nChannelCount] = Integer.valueOf(strSplit[iP])
                        .intValue();
                if (iP + 1 >= nSize || iP + 1 > MAX_STAR_COUNT)
                    return;
                iP++;
                if (iP + 1 >= nSize || iP + 1 > MAX_STAR_COUNT)
                    return;
                iP++;
                if (iP + 1 >= nSize || iP + 1 > MAX_STAR_COUNT)
                    return;
                iP++;
                bViewed_bd[nChannelCount] = true;
                wViewedSatellites_bd++;
                if (!Function.isNumeric((strSplit[iP])))
                    return;
                if (strSplit[iP].length() <= 0
                        || wSNR_gps[nChannelCount] >= 100) {
                    // Log.e("error snr > 100&0", strNewGpsInfo);
                    wSNR_bd[nChannelCount] = 0;
                } else
                    wSNR_bd[nChannelCount] = Integer.valueOf(strSplit[iP])
                            .intValue();
                iP++;
            }

            nChannelCount++;
        }

        // 处理完最后一条消息？
        if (Integer.valueOf(strSplit[1]).intValue() == Integer.valueOf(
                strSplit[2]).intValue()) {
            m_dwParsedGPSType |= GPGSV;
        }
    }

    // 数组清空
    public static void ClearArray(byte src[], int len) {
        for (int i = 0; i < len; i++)
            src[i] = 0;
    }

    /*
     * ================================================ [功能]: 解析 GPGSA(GSA-GNSS
     * DOP and Active Satellites) 数据 [输入]: lpBuffer - GPS数据缓冲区 [输出]: 无 [返回]: 无
     * [说明]: 可获取在用的卫星颗数及卫星ID [示例]: 下面是要处理的数据结构及示例：
     * $GPGSA,A,3,07,02,26,27,09,04,15,,,,,,1.8,1.0,1.5*33
     *
     * 字段0：$GPGSA，语句ID，表明该语句为GPS DOP and Active Satellites（GSA）当前卫星信息
     * 字段1：定位模式，A=自动手动2D/3D，M=手动2D/3D 字段2：定位类型，1=未定位，2=2D定位，3=3D定位
     * 字段3：PRN码（伪随机噪声码），第1信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段4：PRN码（伪随机噪声码），第2信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段5：PRN码（伪随机噪声码），第3信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段6：PRN码（伪随机噪声码），第4信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段7：PRN码（伪随机噪声码），第5信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段8：PRN码（伪随机噪声码），第6信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段9：PRN码（伪随机噪声码），第7信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段10：PRN码（伪随机噪声码），第8信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段11：PRN码（伪随机噪声码），第9信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段12：PRN码（伪随机噪声码），第10信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段13：PRN码（伪随机噪声码），第11信道正在使用的卫星PRN码编号（00）（前导位数不足则补0）
     * 字段14：PRN码（伪随机噪声码），第12信道正在使用的卫星PRN码编号（00）（前导位数不足则补0） 字段15：PDOP综合位置精度因子（0.5
     * - 99.9） 字段16：HDOP水平精度因子（0.5 - 99.9） 字段17：VDOP垂直精度因子（0.5 - 99.9） 字段18：校验值
     */
    static void ParseGPGSA(String strNewGpsInfo) {
        if (strncmp(strNewGpsInfo, "$GPGSA", 6) == true) {
            wUsedSatellites_gps = 0;
        }
        if (strncmp(strNewGpsInfo, "$BDGSA", 6) == true) {
            wUsedSatellites_bd = 0;
        }

        String[] strSplit = strNewGpsInfo.split(",");
        int nSplitSize = strSplit.length;
        if (nSplitSize < 17)
            return;

        for (int i = 0; i < 12; i++) {

            if (strSplit[i + 3] != null) {
                if (strSplit[i + 3].length() > 0) {
                    if (strncmp(strNewGpsInfo, "$GPGSA", 6) == true) {
                        if (Function.isNumeric((strSplit[i + 3]))
                                && strSplit[i + 3].length() != 0) {
                            m_wUsedSatellitesID_gps[wUsedSatellites_gps++] = Integer
                                    .valueOf(strSplit[i + 3]).intValue();
                        }
                    }

                    if (strncmp(strNewGpsInfo, "$BDGSA", 6) == true) {
                        if (Function.isNumeric((strSplit[i + 3]))
                                && strSplit[i + 3].length() != 0) {
                            m_wUsedSatellitesID_bd[wUsedSatellites_bd++] = Integer
                                    .valueOf(strSplit[i + 3]).intValue();
                        }
                    }

                    if (Function.isNumeric((strSplit[i + 3]))
                            && strSplit[i + 3].length() != 0) {
                        if (Integer.valueOf(strSplit[i + 3]).intValue() > 100) {
                            Log.e("error id > 100", strNewGpsInfo);
                        }
                    }
                }
            }
        }

        m_dwParsedGPSType |= GPGSA;
    }

    private static boolean strncmp(String strNewGpsInfo, String string, int i) {
        if (strNewGpsInfo == null)
            return false;
        if (strNewGpsInfo.length() <= 0)
            return false;
        if (string == null)
            return false;
        if (string.length() <= 0)
            return false;
        if (string.length() > strNewGpsInfo.length())
            return false;

        String strNew = strNewGpsInfo.substring(0, string.length());
        if (strNew.equals(string))
            return true;
        else
            return false;
    }

    private static void ClearStarInfo_gps() {
        for (int i = 0; i < MAX_STAR_COUNT; i++) {
            wID_gps[i] = 0;
            bViewed_gps[i] = false;
            bValid_gps[i] = false;
            wSNR_gps[i] = 0;

        }
    }

    private static void ClearStarInfo_bd() {
        for (int i = 0; i < MAX_STAR_COUNT; i++) {
            wID_bd[i] = 0;
            bViewed_bd[i] = false;
            bValid_bd[i] = false;
            wSNR_bd[i] = 0;
        }
    }

}
