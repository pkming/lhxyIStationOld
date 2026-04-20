package com.lhxy.istationdevice.gps;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Message;
import android.os.StatFs;
import android.provider.Settings;
import android.text.format.Time;
import android.util.DisplayMetrics;

import java.io.File;
import java.io.FileInputStream;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * --
 * Created by 李凯 on 2018/9/5.
 */

public class Function {


    static SharedPreferences sp;
    static SharedPreferences.Editor ed;
    // 设置为固定的
    // 外置
    public static String strSDPath = "/mnt/extsd";
    public static String strSDPath1 = "/mnt/extsd1";

    public static String strFlashPath = "/mnt/internalsd";

    public final static String FORMAT_YEAR = "yyyy";
    public final static String FORMAT_MONTH_DAY = "MM月dd日";

    public final static String FORMAT_DATE = "yyyy-MM-dd";
    public final static String FORMAT_TIME = "HH:mm";
    public final static String FORMAT_MONTH_DAY_TIME = "MM月dd日  hh:mm";

    public final static String FORMAT_DATE_TIME = "yyyy-MM-dd HH:mm";
    public final static String FORMAT_DATE1_TIME = "yyyy/MM/dd HH:mm";
    public final static String FORMAT_DATE_TIME_SECOND = "yyyy/MM/dd HH:mm:ss";

//    private static SimpleDateFormat sdf = new SimpleDateFormat(Locale.US);
    private static final int YEAR = 365 * 24 * 60 * 60; // 年
    private static final int MONTH = 30 * 24 * 60 * 60; // 月
    private static final int DAY = 24 * 60 * 60; // 天
    private static final int HOUR = 60 * 60; // 小时
    private static final int MINUTE = 60; // 分钟

    // 调用高德地图一键导航
    public static boolean SetNavi(Context ctx, String strLat, String strLon, // 目发地
                                  String strDev, // 0是加密后的，1是不加密的
                                  String strStyle, // 0 速度快; 1 费用少; 2 路程短; 3
                                  // 不走高速；4躲避拥堵；5不走高速且避免收费；6不走高速且躲避拥堵；7躲避收费和拥堵；8不走高速躲避收费和拥堵
                                  String strLat_1, String strLon_1, // 途经点1
                                  String strLat_2, String strLon_2, // 途经点2
                                  String strLat_3, String strLon_3, // 途经点3
                                  String strLat_4, String strLon_4, // 途经点4
                                  String strLat_5, String strLon_5) // 途经点5
    {
        if (strLat == null || strLon == null || strDev == null
                || strStyle == null)
            return false;
        if (strLat.length() <= 0 || strLon.length() <= 0
                || strDev.length() <= 0 || strStyle.length() <= 0)
            return false;

        String strNaviInfo;
        strNaviInfo = "androidamap://navi?sourceApplication=appname&poiname=fangheng&poiid=BGVIS";
        strNaviInfo = strNaviInfo + "&lat=" + strLat;
        strNaviInfo = strNaviInfo + "&lon=" + strLon;
        strNaviInfo = strNaviInfo + "&dev=" + strDev;
        strNaviInfo = strNaviInfo + "&style=" + strStyle;

        if (strLat_1 != null && strLon_1 != null) {
            if (strLat_1.length() > 0 && strLon_1.length() > 0) {
                strNaviInfo = strNaviInfo + "&throughpoint=" + strLat_1 + ","
                        + strLon_1;

                if (strLat_2 != null && strLon_2 != null) {
                    if (strLat_2.length() > 0 && strLon_2.length() > 0) {
                        strNaviInfo = strNaviInfo + ";" + strLat_2 + ","
                                + strLon_2;

                        if (strLat_3 != null && strLon_3 != null) {
                            if (strLat_3.length() > 0 && strLon_3.length() > 0) {
                                strNaviInfo = strNaviInfo + ";" + strLat_3
                                        + "," + strLon_3;

                                if (strLat_4 != null && strLon_4 != null) {
                                    if (strLat_4.length() > 0
                                            && strLon_4.length() > 0) {
                                        strNaviInfo = strNaviInfo + ";"
                                                + strLat_4 + "," + strLon_4;

                                        if (strLat_5 != null
                                                && strLon_5 != null) {
                                            if (strLat_5.length() > 0
                                                    && strLon_5.length() > 0) {
                                                strNaviInfo = strNaviInfo + ";"
                                                        + strLat_5 + ","
                                                        + strLon_5;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            return false;
        }

        Intent mIntent = new Intent("android.intent.action.VIEW",
                android.net.Uri.parse(strNaviInfo));
        mIntent.setPackage("com.autonavi.minimap");
        ctx.startActivity(mIntent);

        return true;
    }

    // 检测APK是否存在( 用这个)
    public static boolean isPkgInstalled(Context context, String packageName) {
        if (packageName == null || "".equals(packageName))
            return false;

        android.content.pm.ApplicationInfo info = null;

        try {
            info = context.getPackageManager().getApplicationInfo(packageName,
                    0);
            return info != null;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    // 检测APK是否存
    private static boolean isAvilible(Context context, String packageName) {
        final PackageManager packageManager = context.getPackageManager();
        // 获取所有已安装程序的包信息
        List<PackageInfo> pinfo = packageManager.getInstalledPackages(0);
        for (int i = 0; i < pinfo.size(); i++) {
            if (pinfo.get(i).packageName.equalsIgnoreCase(packageName))
                return true;
        }
        return false;
    }

    // 高德地图将返回的天气信息转为对应的图片字符串
    public static int WeatherToInt(String str) {
        if (str.equals("晴")) {
            return 0;
        }
        if (str.equals("多云") || str.equals("阴")) {
            return 1;
        }

        if (str.equals("阵雨")) {
            return 2;
        }
        if (str.equals("雷阵雨")) {
            return 2;
        }
        if (str.equals("小雨")) {
            return 2;
        }
        if (str.equals("中雨")) {
            return 2;
        }
        if (str.equals("大雨")) {
            return 2;
        }
        if (str.equals("暴雨")) {
            return 2;
        }
        if (str.equals("大暴雨")) {
            return 2;
        }
        if (str.equals("特大暴雨")) {
            return 2;
        }
        if (str.equals("冻雨")) {
            return 2;
        }
        if (str.equals("小雨-中雨")) {
            return 2;
        }
        if (str.equals("中雨-大雨")) {
            return 2;
        }
        if (str.equals("大雨-暴雨")) {
            return 2;
        }
        if (str.equals("暴雨-大暴雨")) {
            return 2;
        }
        if (str.equals("大暴雨-特大暴雨")) {
            return 2;
        }

        if (str.equals("雷阵雨并伴有冰雹")) {
            return 3;
        }
        if (str.equals("雨夹雪")) {
            return 3;
        }
        if (str.equals("阵雪")) {
            return 3;
        }
        if (str.equals("小雪")) {
            return 3;
        }
        if (str.equals("中雪")) {
            return 3;
        }
        if (str.equals("大雪")) {
            return 3;
        }
        if (str.equals("暴雪")) {
            return 3;
        }
        if (str.equals("小雪-中雪")) {
            return 3;
        }
        if (str.equals("中雪-大雪")) {
            return 3;
        }
        if (str.equals("大雪-暴雪")) {
            return 3;
        }
        if (str.equals("弱高吹雪")) {
            return 3;
        }

        if (str.equals("雾")) {
            return 4;
        }
        if (str.equals("轻霾")) {
            return 4;
        }
        if (str.equals("霾")) {
            return 4;
        }

        if (str.equals("飑")) {
            return 5;
        }
        if (str.equals("沙尘暴")) {
            return 5;
        }
        if (str.equals("浮尘")) {
            return 5;
        }
        if (str.equals("扬沙")) {
            return 5;
        }
        if (str.equals("强沙尘暴")) {
            return 5;
        }
        if (str.equals("龙卷风")) {
            return 5;
        }

        return -1;
    }

    // 象素单位转换
    // dp(dip): device independent pixels(设备独立像素).
    // 不同设备有不同的显示效果,这个和设备硬件有关，一般我们为了支持WVGA、HVGA和QVGA 推荐使用这个，不依赖像素。
    // px: pixels(像素). 不同设备显示效果相同，一般我们HVGA代表320x480像素，这个用的比较多。

    // dp 转 px
    public static int dip2px(Context context, float dipValue) {
        final float scale = context.getResources().getDisplayMetrics().density;
        return (int) (dipValue * scale + 0.5f);
    }

    // px 转 dp
    public static int px2dip(Context context, float pxValue) {
        final float scale = context.getResources().getDisplayMetrics().density;
        return (int) (pxValue / scale + 0.5f);
    }

    // 获取当前屏幕的象素
    // 暂没用这个功能
    public static int[] GetScreenX(Context context) {
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        int w_screen = dm.widthPixels;
        int h_screen = dm.heightPixels;
        return null;
    }

    // 整数转字符串
    public static String IntToString(int x) {
        String str = "";
        return str = Integer.toString(x);
    }

    // 获取指定文件大小 返回字节
    public static long getFileSize(File file) throws Exception {
        long size = 0;
        if (file.exists()) {
            FileInputStream fis = null;
            fis = new FileInputStream(file);
            size = fis.available();
        }
        return size;
    }

    // 删除当前文件夹中最早的一个文件，文件名都是按时间排序的
    public static void DeleteOldFils(String path) {
        if (path == null)
            return;

        // 记录当前路径下的所有文件的文件数组
        File[] currentFiles;
        File file = new File(path);
        currentFiles = file.listFiles();

        if (currentFiles == null)
            return;

        String strSmall = "";
        for (int i = 0; i < currentFiles.length; i++) {
            String strCurrent = currentFiles[i].toString();

            if (strSmall == "") {
                strSmall = strCurrent;
            } else {
                // 字符串比较 始终都找最小的
                if (strSmall.compareTo(strCurrent) > 0) {
                    strSmall = strCurrent;
                }
            }

        }

        // 删除这个文件
        if (strSmall != null) {
            if (strSmall.length() > 0) {
                deleteFile(strSmall);
            }
        }
    }

    // 创建文件夹
    public static void CreateFolder(String path) {
        File destDir = new File(path);
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
    }

    // 获取当前路径的文件名
    // /mnt/sdcarc/1.jpg
    // 1.jpg
    public static String GetCurrentFromPathToName(String fileName) {
        String strReturn = "";

        if (fileName == null)
            return strReturn;

        String[] temp = null;
        temp = fileName.split("/");

        if (temp.length > 0) {
            String mpName = temp[temp.length - 1];
            String[] mp = null;
            mp = mpName.split("\\."); // 不能直接用“.”是无效的
            if (mp.length < 2)
                return strReturn;
            else {
                if (mp.length == 2) {
                    return mp[0];
                } else {
                    return mp[0] + "...";// 这个名有好多 "." 暂时省略号了
                }
            }
        } else
            return strReturn;
    }

    // 获取剩余磁盘空间 返回M
    public static long getSDFreeSize(String path) {
        StatFs sf = new StatFs(path);
        // 获取单个数据块的大小(Byte)
        long blockSize = sf.getBlockSize();
        // 空闲的数据块的数量
        long freeBlocks = sf.getAvailableBlocks();
        // 返回SD卡空闲大小
        return (freeBlocks * blockSize) / 1024 / 1024; // 单位MB
    }

    // 获取剩余总空间 返回M
    public static long getSDTotalSize(String path) {
        StatFs sf = new StatFs(path);
        // 获取单个数据块的大小(Byte)
        long blockSize = sf.getBlockSize();
        // 总的数据块的数量
        long totalBlocks = sf.getBlockCount();
        // 返回SD卡总大小
        return (totalBlocks * blockSize) / 1024 / 1024; // 单位MB
    }

    // byte 转string
	/*
	 * byte[] data = { 0x31,0x00,0x31,0x00,0x31}; String temp =
	 * Function.Byte2ToString(data);
	 */
    public static String Byte2ToString(byte b[], String code) {
        String temp = null;
        try {
            temp = new String(b, code);
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return temp;
    }

    // byte 转string
	/*
	 * byte[] data = { 0x31,0x00,0x31,0x00,0x31}; String temp =
	 * Function.Byte2ToString(data);
	 */
    public static String Byte2ToString(byte b[], String code, int len) {
        if (len <= 0)
            return null;

        byte newRecv[] = new byte[len];
        System.arraycopy(b, 0, newRecv, 0, len);

        String temp = null;
        try {
            temp = new String(newRecv, code);
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return temp;
    }

    // string 转 byte
	/*
	 * String temp = "12345"; byte [] tt = Function.StringToByte2(temp,
	 * "GB2312");
	 */
    public static byte[] StringToByte2(String b, String code) {
        byte[] bID = null;
        try {
            bID = b.getBytes(code);
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return bID;
    }

    /**
     * 字符串转换成十六进制字符串
     *
     * @param str 待转换的ASCII字符串
     *
     * @return String 每个Byte之间空格分隔，如: [61 6C 6B]
     */
    public static String str2HexStr(String str) {
        char[] chars = "0123456789ABCDEF".toCharArray();
        StringBuilder sb = new StringBuilder("");
        byte[] bs = str.getBytes();
        int bit;

        for (int i = 0; i < bs.length; i++) {
            bit = (bs[i] & 0x0f0) >> 4;
            sb.append(chars[bit]);
            bit = bs[i] & 0x0f;
            sb.append(chars[bit]);
            sb.append(' ');
        }
        return sb.toString().trim();
    }

    /**
     * 十六进制转换字符串
     *
     * @param hexStr Byte字符串(Byte之间无分隔符 如:[616C6B])
     *
     * @return String 对应的字符串
     */
    public static String hexStr2Str(String hexStr) {
        String str = "0123456789ABCDEF";
        char[] hexs = hexStr.toCharArray();
        byte[] bytes = new byte[hexStr.length() / 2];
        int n;

        for (int i = 0; i < bytes.length; i++) {
            n = str.indexOf(hexs[2 * i]) * 16;
            n += str.indexOf(hexs[2 * i + 1]);
            bytes[i] = (byte) (n & 0xff);
        }
        return new String(bytes);
    }

    /**
     * bytes转换成十六进制字符串
     *
     * @param  b byte数组
     * @return String 每个Byte值之间空格分隔
     */
    public static String byte2HexStr(byte[] b, String fen) {
        String stmp = "";
        StringBuilder sb = new StringBuilder("");
        for (int n = 0; n < b.length; n++) {
            stmp = Integer.toHexString(b[n] & 0xFF);
            sb.append((stmp.length() == 1) ? "0" + stmp : stmp);
            sb.append(fen);
        }
        return sb.toString().toUpperCase().trim();
    }

    /**
     * bytes转换成十六进制字符串
     *
     * @param b byte数组
     * @return String 每个Byte值之间空格分隔
     */
    public static String byte2HexStr(byte[] b, int len, String fen) {
        String stmp = "";
        StringBuilder sb = new StringBuilder("");
        for (int n = 0; n < len; n++) {
            stmp = Integer.toHexString(b[n] & 0xFF);
            sb.append((stmp.length() == 1) ? "0" + stmp : stmp);
            sb.append(fen);
        }
        return sb.toString().toUpperCase().trim();
    }

    /**
     * ints转换成十六进制字符串
     *
     * @param b int数组
     * @return String 每个int值之间空格分隔
     */
    public static String int2HexStr(int[] b, String fen) {
        String stmp = "";
        StringBuilder sb = new StringBuilder("");
        for (int n = 0; n < b.length; n++) {
            stmp = Integer.toHexString(b[n] & 0xFF);
            sb.append((stmp.length() == 1) ? "0" + stmp : stmp);
            sb.append(fen);
        }
        return sb.toString().toUpperCase().trim();
    }

    /**
     * bytes字符串转换为Byte值
     *
     * @param src Byte字符串，每个Byte之间没有分隔符
     * @return byte[]
     */
    public static byte[] hexStr2Bytes(String src) {
        int m = 0, n = 0;
        int l = src.length() / 2;
        System.out.println(l);
        byte[] ret = new byte[l];
        for (int i = 0; i < l; i++) {
            m = i * 2 + 1;
            n = m + 1;
            ret[i] = Byte.decode("0x" + src.substring(i * 2, m)
                    + src.substring(m, n));
        }
        return ret;
    }

    /**
     * String的字符串转换成unicode的String
     *
     * @param strText 全角字符串
     * @return String 每个unicode之间无分隔符
     * @throws Exception
     */
    public static String strToUnicode(String strText) throws Exception {
        char c;
        StringBuilder str = new StringBuilder();
        int intAsc;
        String strHex;
        for (int i = 0; i < strText.length(); i++) {
            c = strText.charAt(i);
            intAsc = (int) c;
            strHex = Integer.toHexString(intAsc);
            if (intAsc > 128)
                str.append("\\u" + strHex);
            else
                // 低位在前面补00
                str.append("\\u00" + strHex);
        }
        return str.toString();
    }

    /**
     * unicode的String转换成String的字符串
     *
     * @param hex 16进制值字符串 （一个unicode为2byte）
     * @return String 全角字符串
     */
    public static String unicodeToString(String hex) {
        int t = hex.length() / 6;
        StringBuilder str = new StringBuilder();
        for (int i = 0; i < t; i++) {
            String s = hex.substring(i * 6, (i + 1) * 6);
            // 高位需要补上00再转
            String s1 = s.substring(2, 4) + "00";
            // 低位直接转
            String s2 = s.substring(4);
            // 将16进制的string转为int
            int n = Integer.valueOf(s1, 16) + Integer.valueOf(s2, 16);
            // 将int转换为字符
            char[] chars = Character.toChars(n);
            str.append(new String(chars));
        }
        return str.toString();
    }

    // 单精度转为字符串，参数为是否是科学学法显示，在它大于6位时，才会以科学计术法显示的
    public static String ToStringDouble(Double d, boolean e) {
        String str = null;
        if (e) {
            // 如果大于6位显示例如：2.1212323E7
            str = String.valueOf(d);
        } else {
            // 如果大于6位显示例如：212121212.8
            // 保留1位小数点
            DecimalFormat format = new DecimalFormat("#.0");
            str = format.format(d);
        }
        return str;
    }

    // 单精度转为字符串，参数为是否是科学学法显示，在它大于6位时，才会以科学计术法显示的
    public static String ToStringFloat(Float d, boolean e) {
        String str = null;
        if (e) {
            // 如果大于6位显示例如：2.1212323E7
            str = String.valueOf(d);
        } else {
            // 如果大于6位显示例如：212121212.8
            // 保留1位小数点
            DecimalFormat format = new DecimalFormat("#.0");
            str = format.format(d);
        }
        return str;
    }

    // 字符串转整形
    public static int StringToInt(String str) {
        if (str == null)
            return 0;

        return Integer.valueOf(str).intValue();
    }

    // 字符串转DOUBLE
    public static double StringToDouble(String str) {
        if (str == null)
            return 0;

        double dd = Double.parseDouble(str);
        return dd;
    }

    // char转byte
    private byte[] getBytes(char[] chars) {
        Charset cs = Charset.forName("UTF-8");
        CharBuffer cb = CharBuffer.allocate(chars.length);
        cb.put(chars);
        cb.flip();
        ByteBuffer bb = cs.encode(cb);

        return bb.array();

    }

    // byte转char
    private char[] getChars(byte[] bytes) {
        Charset cs = Charset.forName("UTF-8");
        ByteBuffer bb = ByteBuffer.allocate(bytes.length);
        bb.put(bytes);
        bb.flip();
        CharBuffer cb = cs.decode(bb);

        return cb.array();
    }

    // 删除单个文件
    public static boolean deleteFile(String filePath) {
        File file = new File(filePath);
        if (file.isFile() && file.exists()) {
            return file.delete();
        }
        return false;
    }

    // 删除文件夹以及目录下的文件
    public boolean deleteDirectory(String filePath) {
        boolean flag = false;
        // 如果filePath不以文件分隔符结尾，自动添加文件分隔符
        if (!filePath.endsWith(File.separator)) {
            filePath = filePath + File.separator;
        }
        File dirFile = new File(filePath);
        if (!dirFile.exists() || !dirFile.isDirectory()) {
            return false;
        }
        flag = true;
        File[] files = dirFile.listFiles();
        // 遍历删除文件夹下的所有文件(包括子目录)
        for (int i = 0; i < files.length; i++) {
            if (files[i].isFile()) {
                // 删除子文件
                flag = deleteFile(files[i].getAbsolutePath());
                if (!flag)
                    break;
            } else {
                // 删除子目录
                flag = deleteDirectory(files[i].getAbsolutePath());
                if (!flag)
                    break;
            }
        }
        if (!flag)
            return false;
        // 删除当前空目录
        return dirFile.delete();
    }

    // 根据路径删除指定的目录或文件，无论存在与否
    public boolean DeleteFolder(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return false;
        } else {
            if (file.isFile()) {
                // 为文件时调用删除文件方法
                return deleteFile(filePath);
            } else {
                // 为目录时调用删除目录方法
                return deleteDirectory(filePath);
            }
        }
    }

    // 判断文件是否存在
    public static boolean FileExists(String filePath) {
        if (filePath == null)
            return false;
        if (filePath.length() <= 0)
            return false;

        File dirFile = new File(filePath);
        if (!dirFile.exists()) {
            return false;
        } else {
            return true;
        }

    }

    // 从开始到结束算异或和
    public static int CheckSum(int[] bRecvNewContent, int begin, int end) {
        int i = begin;
        int result = 0;
        while (i <= end) {
            result ^= bRecvNewContent[i];
            ++i;
        }
        return result;
    }

    // 得到某位的值，0或1
    // 例如，2进制的1111 ，得到第3位的值，就返回的1
    public static int BIT_GET(int var, int bit) {
        return (var >> bit) & 1;
    }

    // 设置
    public static int BIT_SET(int var, int bit) {
        return (var &= ~(1 << bit));
    }

    // 清除
    public static int BIT_CLEAR(int var, int bit) {
        return (var |= (1 << bit));
    }

    // 两个字生成一个整数，这两个要大于0
    public static int MakeWord_2(int a_10, int b_1) {
        if (a_10 < 0 || b_1 < 0)
            return -1;

        return a_10 * 256 + b_1;
    }

    /**
     * 根据时间戳获取描述性时间，如3分钟前，1天前
     *
     * @param timestamp
     *            时间戳 单位为毫秒
     * @return 时间字符串
     */
    public static String getDescriptionTimeFromTimestamp(long timestamp) {
        long currentTime = System.currentTimeMillis();
        long timeGap = (currentTime - timestamp) / 1000;// 与现在时间相差秒数
        System.out.println("timeGap: " + timeGap);
        String timeStr = null;
        if (timeGap > YEAR) {
            timeStr = timeGap / YEAR + "年前";
        } else if (timeGap > MONTH) {
            timeStr = timeGap / MONTH + "个月前";
        } else if (timeGap > DAY) {// 1天以上
            timeStr = timeGap / DAY + "天前";
        } else if (timeGap > HOUR) {// 1小时-24小时
            timeStr = timeGap / HOUR + "小时前";
        } else if (timeGap > MINUTE) {// 1分钟-59分钟
            timeStr = timeGap / MINUTE + "分钟前";
        } else {// 1秒钟-59秒钟
            timeStr = "刚刚";
        }
        return timeStr;
    }

//    /**
//     * 获取当前日期的指定格式的字符串
//     *
//     * @param format
//     *            指定的日期时间格式，若为null或""则使用指定的格式"yyyy-MM-dd HH:MM"
//     * @return
//     */
//    public static String getCurrentTime(String format) {
//        if (format == null || format.trim().equals("")) {
//            sdf.applyPattern(FORMAT_DATE_TIME);
//        } else {
//            sdf.applyPattern(format);
//        }
//        return sdf.format(new Date());
//    }

    // date类型转换为String类型
    // formatType格式为yyyy-MM-dd HH:mm:ss//yyyy年MM月dd日 HH时mm分ss秒
    // data Date类型的时间
    public static String dateToString(Date data, String formatType) {
        return new SimpleDateFormat(formatType, Locale.US).format(data);
    }

    // long类型转换为String类型
    // currentTime要转换的long类型的时间
    // formatType要转换的string类型的时间格式
    public static String longToString(long currentTime, String formatType) {
        String strTime = "";
        Date date = longToDate(currentTime, formatType);// long类型转成Date类型
        strTime = dateToString(date, formatType); // date类型转成String
        return strTime;
    }

    // string类型转换为date类型
    // strTime要转换的string类型的时间，formatType要转换的格式yyyy-MM-dd HH:mm:ss//yyyy年MM月dd日
    // HH时mm分ss秒，
    // strTime的时间格式必须要与formatType的时间格式相同
    public static Date stringToDate(String strTime, String formatType) {
        SimpleDateFormat formatter = new SimpleDateFormat(formatType, Locale.US);
        Date date = null;
        try {
            date = formatter.parse(strTime);
        } catch (ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return date;
    }

    // long转换为Date类型
    // currentTime要转换的long类型的时间
    // formatType要转换的时间格式yyyy-MM-dd HH:mm:ss//yyyy年MM月dd日 HH时mm分ss秒
    public static Date longToDate(long currentTime, String formatType) {
        Date dateOld = new Date(currentTime); // 根据long类型的毫秒数生命一个date类型的时间
        String sDateTime = dateToString(dateOld, formatType); // 把date类型的时间转换为string
        Date date = stringToDate(sDateTime, formatType); // 把String类型转换为Date类型
        return date;
    }

    // string类型转换为long类型
    // strTime要转换的String类型的时间
    // formatType时间格式
    // strTime的时间格式和formatType的时间格式必须相同
    public static long stringToLong(String strTime, String formatType) {
        Date date = stringToDate(strTime, formatType); // String类型转成date类型
        if (date == null) {
            return 0;
        } else {
            long currentTime = dateToLong(date); // date类型转成long类型
            return currentTime;
        }
    }

    // date类型转换为long类型
    // date要转换的date类型的时间
    public static long dateToLong(Date date) {
        return date.getTime();
    }

    /**
     * 将long的时间转换成yy-MM-dd HH:mm格式
     *
     * @param time
     * @return
     */
    public static String getTime(long time) {
        SimpleDateFormat format = new SimpleDateFormat("yy-MM-dd HH:mm", Locale.US);
        return format.format(new Date(time));
    }

    /**
     * 将long的时间转换成HH:mm格式，只要小时和分钟
     *
     * @param time
     * @return
     */
    public static String getHourAndMin(long time) {
        SimpleDateFormat format = new SimpleDateFormat("HH:mm", Locale.US);
        return format.format(new Date(time));
    }

    /**
     * 将long时间转换成指定格式的时间
     *
     * @param time
     * @param formatStr
     *            指定格式，如"yy-MM-dd HH:mm"
     * @return
     */
    public static String getFormatTime(long time, String formatStr) {
        SimpleDateFormat format = new SimpleDateFormat(formatStr, Locale.US);
        return format.format(new Date(time));
    }

    /**
     * 获取聊天时间：因为sdk的时间默认到秒故应该乘1000
     *
     * @Title: getChatTime
     * @Description: TODO
     * @param @param timesamp
     * @param @return
     * @return String
     * @throws
     */
    public static String getChatTime(long timesamp) {
        long clearTime = timesamp * 1000;
        String result = "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd", Locale.US);
        Date today = new Date(System.currentTimeMillis());
        Date otherDay = new Date(clearTime);
        int temp = Integer.parseInt(sdf.format(today))
                - Integer.parseInt(sdf.format(otherDay));

        switch (temp) {
            case 0:
                result = "今天 " + getHourAndMin(clearTime);
                break;
            case 1:
                result = "昨天 " + getHourAndMin(clearTime);
                break;
            case 2:
                result = "前天 " + getHourAndMin(clearTime);
                break;

            default:
                result = getTime(clearTime);
                break;
        }

        return result;
    }

    // 整型转为字节数据
    // 用作在GPS中
    public static int[] IntToInt(int a, int count) {
        int[] b = new int[count];

        switch (count) {
            case 2: {
                b[1] = (byte) (a & 0xff);
                b[0] = (byte) (a >> 8 & 0xff);
            }
            break;
            case 4: {
                b[3] = (byte) (a & 0xff);
                b[2] = (byte) (a >> 8 & 0xff);
                b[1] = (byte) (a >> 16 & 0xff);
                b[0] = (byte) (a >> 24 & 0xff);
            }
            break;
        }

        return b;
    }

    // 转为BCD码
    // 12 => 0x12
    public static int IntToBCD(int num) {
        String numStr = Integer.toString(num);
        Integer bcdObj = Integer.parseInt(numStr, 16);
        int bcdValue = bcdObj.intValue();
        return bcdValue;
    }

    // BCD转正常
    public static int BCDToInt(int b) {
        return ((b >> 4) & 0x0F) * 10 + (b & 0x0F);
    }

    // 返回当前的时间名称，例如返回2016-04-01-09-33-36
    public static String GetCurrentTimeName() {
        Time t = new Time();
        t.setToNow();

        String temp = IntToString(t.year) + "-" + IntToString(t.month) + "-"
                + IntToString(t.monthDay) + "-" + IntToString(t.hour) + "-"
                + IntToString(t.minute) + "-" + IntToString(t.second);

        return temp;
    }

    /**
     * 针对TextView显示中文中出现的排版错乱问题，通过调用此方法得以解决
     *
     * @param str
     * @return 返回全部为全角字符的字符串
     */
    public static String toDBC(String str) {
        char[] c = str.toCharArray();
        for (int i = 0; i < c.length; i++) {
            if (c[i] == 12288) {
                c[i] = (char) 32;
                continue;
            }
            if (c[i] > 65280 && c[i] < 65375) {
                c[i] = (char) (c[i] - 65248);
            }

        }
        return new String(c);
    }

    // 强度将整型数组转为byte数组
    public static byte[] Ints2Bytes(int[] s) {
        byte[] buf = new byte[s.length];
        for (int i = 0; i < s.length; i++)
            buf[i] = (byte) s[i];

        return buf;
    }

    public static int[] Bytes2Ints(byte[] s) {
        int[] buf = new int[s.length];

        for (int i = 0; i < s.length; i++)
            buf[i] = s[i] & 0xff;

        return buf;
    }

    // int[] 转string
    public static String Int2ToString(int c[], String code) {
        byte b1[] = new byte[c.length];
        b1 = Function.Ints2Bytes(c);

        String temp = null;
        try {
            temp = new String(b1, code);
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return temp;
    }

    // 搜索文件
    public static void search(File file, String[] ext, ArrayList<String> list) {
        if (file != null) {
            if (file.isDirectory()) {
                File[] listFile = file.listFiles();
                if (listFile != null) {
                    for (int i = 0; i < listFile.length; i++) {
                        search(listFile[i], ext, list);
                    }
                }
            } else {
                String filename = file.getAbsolutePath();
                for (int i = 0; i < ext.length; i++) {
                    if (filename.endsWith(ext[i])) {
                        list.add(filename);
                        break;
                    }
                }
            }
        }
    }

    // 139337
    //
    public static String Mp3TimeToTime(int time) {
        int hour = 0;
        int minute = 0;
        int second = 0;

        hour = time / 1000 / 60 / 60;

        minute = time / 1000 / 60 % 60;

        second = time / 1000 % 60;

        String hh = "";
        String mm = "";
        String ss = "";
        if (hour < 10)
            hh = "0" + hour;
        else
            hh = hour + "";

        if (minute < 10)
            mm = "0" + minute;
        else
            mm = minute + "";

        if (second < 10)
            ss = "0" + second;
        else
            ss = second + "";

        return hh + ":" + mm + ":" + ss;
    }

    // 获取a，第k位的值
    public static int GetBit(int a, int k) {
        return a >> k & 1;
    }

    // 设置a, 第k位的值为0
    public static int SetBit0(int a, int k) {
        return a & ~(1 << k);
    }

    // 设置a, 第k位的值为1
    public static int SetBit1(int a, int k) {
        return a | (1 << k);
    }

    // 检查字符串是否由纯数字组成
    public static boolean isNumeric(String str) {
        Pattern pattern = Pattern.compile("[0-9]*");
        Matcher isNum = pattern.matcher(str);
        if (!isNum.matches()) {
            return false;
        }
        return true;
    }

    // 字符串转整形
    public static int atoi(String str) {
        if (str == null)
            return 0;
        if (isNumeric(str))
            return Integer.valueOf(str).intValue();
        else
            return 0;
    }

    // 整数转字符串
    public static String itoa_Time(int x) {
        String str = "";
        str = Integer.toString(x);

        if (str.length() == 1)
            return "0" + str;
        else
            return str;
    }

    // 整数转字符串
    public static String itoa(int x) {
        String str = "";
        str = Integer.toString(x);
        return str;
    }

    @SuppressLint("CommitPrefEdits")
    public static void initSP(Context c) {
        if (sp == null)
            sp = c.getSharedPreferences("SP", Context.MODE_PRIVATE);
        if (ed == null)
            ed = sp.edit();
    }

    // 保存当前off gps信息，待下次起来传一次
    public static void keepGPS(Context c, boolean keep) {
        initSP(c);
        if (keep) {
            ed.putString("position_j_old", sp.getString("position_j", "0"));
            ed.putString("position_w_old", sp.getString("position_w", "0"));
            ed.putString("position_t_old", sp.getString("position_t", "0"));
        } else {
            ed.putString("position_j_old", "0");
            ed.putString("position_w_old", "0");
            ed.putString("position_t_old", "0");
        }
        ed.commit();
    }

    public static String getPosition_j_old(Context c) {
        initSP(c);
        return sp.getString("position_j_old", "0");
    }

    public static String getPosition_w_old(Context c) {
        initSP(c);
        return sp.getString("position_w_old", "0");
    }

    public static String getPosition_t_old(Context c) {
        initSP(c);
        return sp.getString("position_t_old", "0");
    }

    // GPS数据存取
    public static void setPosition(Context c, Double j, Double w, long t,
                                   long time) {
        initSP(c);
        ed.putString("position_j", String.valueOf(j));
        ed.putString("position_w", String.valueOf(w));
        ed.putString("position_t", String.valueOf(t));
        ed.putLong("position_time", time);
        ed.commit();
    }

    public static String getPosition_j(Context c) {
        initSP(c);
        return sp.getString("position_j", "0");
        // String[] ss = sp.getString("position_j", "114.12345").split("\\.");
        // if(ss[1].length()>5){
        // return ss[0]+"."+ss[1].substring(0, 5);
        // }else if(ss[1].length()==5){
        // return ss[0]+"."+ss[1];
        // }else{
        // String ling = "";
        // for (int i = 0; i < 5-ss[1].length(); i++) {
        // ling+="0";
        // }
        // return ss[0]+"."+ss[1]+ling;
        // }
    }

    public static String getPosition_w(Context c) {
        initSP(c);
        return sp.getString("position_w", "0");
        // String[] ss = sp.getString("position_w", "22.12345").split("\\.");
        // if(ss[1].length()>5){
        // return ss[0]+"."+ss[1].substring(0, 5);
        // }else if(ss[1].length()==5){
        // return ss[0]+"."+ss[1];
        // }else{
        // String ling = "";
        // for (int i = 0; i < 5-ss[1].length(); i++) {
        // ling+="0";
        // }
        // return ss[0]+"."+ss[1]+ling;
        // }
    }

    public static String getPosition_t(Context c) {
        initSP(c);
        return sp.getString("position_t", "1420041600000");
    }

    public static Long getPosition_time(Context c) {
        initSP(c);
        return sp.getLong("position_time", 0);
    }

    public static void setlastP(Context c) {
        initSP(c);
        ed.putString("lastzuobiao_j", sp.getString("position_j", "0"));
        ed.putString("lastzuobiao_w", sp.getString("position_w", "0"));
        ed.commit();
    }

    public static boolean islike(Context c) {
        initSP(c);
        // System.out.println("now:"+sp.getString("position_j",
        // "0")+"     last:"+sp.getString("lastzuobiao_j", "0"));
        boolean b1 = sp.getString("position_j", "0").equals(
                sp.getString("lastzuobiao_j", "0"));
        boolean b2 = sp.getString("position_w", "0").equals(
                sp.getString("lastzuobiao_w", "0"));
        return b1 && b2;
    }

    public static String getlastP_j(Context c) {
        initSP(c);
        return sp.getString("lastzuobiao_j", "0");
    }

    public static String getlastP_w(Context c) {
        initSP(c);
        return sp.getString("lastzuobiao_w", "0");
    }

    // 天气、城市、气温数据存取
    public static void setWeather(Context c, String city, String weather,
                                  String air) {
        initSP(c);
        ed.putString("weather_city", city);
        ed.putString("weather_weather", weather);
        ed.putString("weather_air", air);
        ed.commit();
    }

    public static String getWeather(Context c) {
        initSP(c);
        return sp.getString("weather_weather", "多云") + ","
                + sp.getString("weather_city", "深圳") + ","
                + sp.getString("weather_air", "");
    }

    // 置信度存取
    // public static void setScore(Context c, String score){
    // initSP(c);
    // ed.putString("score", score);
    // ed.commit();
    // }
    // public static int getScore(Context c){
    // initSP(c);
    // return Integer.parseInt(sp.getString("score", "30"));
    // }

    // 记录ssid是否打开
    public static void setisssid(Context c, String is) {
        initSP(c);
        ed.putString("isssid", is);
        ed.commit();
    }

    public static String getisssid(Context c) {
        initSP(c);
        return sp.getString("isssid", "0");
    }

    // 记录重启程序后要及时重联tcp
    public static void setRestarttcpcount(Context c, int count) {
        initSP(c);
        ed.putInt("Restarttcpcount", count);
        ed.commit();
    }

    public static int getRestarttcpcount(Context c) {
        initSP(c);
        return sp.getInt("Restarttcpcount", 0);
    }

    // 记录是否休眠过
    public static void setissleep(Context c, boolean is, long l) {
        initSP(c);
        ed.putBoolean("issleep", is);
        ed.putLong("sleeptime", l);
        ed.commit();
    }

    public static boolean getissleep(Context c) {
        initSP(c);
        if (sp.getBoolean("issleep", false)) {
            long last = sp.getLong("sleeptime", 0);
            long now = new Date().getTime();
            if (now - last > 5 * 1000 && now - last < 10 * 24 * 60 * 60 * 1000) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    // 记录当前存储位置
    public static void setsdpath(Context c, String path) {
        initSP(c);
        ed.putString("sdpath", path);
        ed.commit();
    }

    public static String getsdpath(Context c) {
        initSP(c);
        return sp.getString("sdpath", "/mnt/extsd1/");
    }

    // fm是否开启
    public static void setisFM(Context c, boolean isfm) {
        initSP(c);
        ed.putBoolean("isfm", isfm);
        ed.commit();
    }

    public static boolean getisFM(Context c) {
        initSP(c);
        return sp.getBoolean("isfm", false);
    }

    // fm频率
    public static void setFMfrequency(Context c, String frequency) {
        initSP(c);
        ed.putString("frequency", frequency);
        ed.commit();
    }

    public static String getFMfrequency(Context c) {
        initSP(c);
        return sp.getString("frequency", "88.8");
    }

    public static String getFMfrequencyForWrite(Context c) {
        initSP(c);
        String str = sp.getString("frequency", "88.8");
        double d1 = Double.parseDouble(str);
        int weishu = 4;
        if (d1 >= 100) {
            weishu = 5;
        }
        d1 = d1 * 1000;
        str = d1 + "";
        return str.substring(0, weishu);
    }

    // 记录ssid密码
    public static void setwifipass(Context c, String pass) {
        initSP(c);
        ed.putString("wifipass", pass);
        ed.commit();
    }

    public static String getwifipass(Context c) {
        initSP(c);
        return sp.getString("wifipass", "12345678");
    }

    // 亮度存取
    public static void setlinagdu(Context c, int i) {
        initSP(c);
        ed.putInt("liangdu", i);
        ed.commit();
    }

    public static int getliangdu(Context c) {
        initSP(c);
        return sp.getInt("liangdu", 100);
    }

    // 是否打开语音唤醒
    public static void setisWakeup(Context c, String is) {
        initSP(c);
        ed.putString("iswakeup", is);
        ed.commit();
    }

    public static String getisWakeup(Context c) {
        initSP(c);
        return sp.getString("iswakeup", "1");
    }

    // 设置唤醒昵称
    public static void setWakeupname(Context c, String name) {
        initSP(c);
        ed.putString("wakeupname", name);
        ed.commit();
    }

    public static String getWakeupname(Context c) {
        initSP(c);
        return sp.getString("wakeupname", "小灵");
    }

    // 记录单视频大小
    public static void setLeng(Context c, int leng) {
        initSP(c);
        ed.putInt("leng", leng);
        ed.commit();
    }

    public static int getLeng(Context c) {
        initSP(c);
        return sp.getInt("leng", 3);
    }

    // 记录灵敏度
    public static void setSen(Context c, String sen) {
        initSP(c);
        ed.putString("sensor", sen);
        ed.commit();
    }

    public static String getSen(Context c) {
        initSP(c);
        return sp.getString("sensor", "1");
    }

    // 灵敏度开关
    public static void setisSen(Context c, String is) {
        initSP(c);
        ed.putString("issensor", is);
        ed.commit();
    }

    public static String getisSen(Context c) {
        initSP(c);
        return sp.getString("issensor", "1");
    }

    // 记录开机后要干嘛 1：正常开机 2：查询是否发图片
    public static void setStartAfter(Context c, String str) {
        initSP(c);
        ed.putString("whatsdo", str);
        ed.commit();
    }

    public static String getStartAfter(Context c) {
        initSP(c);
        return sp.getString("whatsdo", "1");
    }

    // 记录重启前单独拍的照片路径
    public static void setPhotoPath(Context c, String str) {
        initSP(c);
        ed.putString("photopath", str);
        ed.commit();
    }

    public static String getPhotoPath(Context c) {
        initSP(c);
        return sp.getString("photopath", null);
    }

    // 记录是否24小时制
    public static void setis24(Context c, String is) {
        initSP(c);
        ed.putString("is24", is);
        ed.commit();
    }

    public static String getis24(Context c) {
        initSP(c);
        return sp.getString("is24", "1");
    }

    public static String getTime(Context c) {
        initSP(c);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
        String time = sdf.format(new Date());
        if (sp.getString("is24", "0").equals("0")) {
            String[] ts = time.split(":");
            int h = Integer.parseInt(ts[0]);
            int m = Integer.parseInt(ts[1]);
            if (h > 12) {
                h = h - 12;
                time = addZero(h) + ":" + addZero(m) + " pm";
            } else {
                time = addZero(h) + ":" + addZero(m) + " am";
            }
        }
        return time;
    }

    public static String getTime2(Context c) {
        initSP(c);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
        String time = sdf.format(new Date());
        return time;
    }

    // 记录声音状态
    public static void setismute(Context c, String is) {
        initSP(c);
        ed.putString("ismute", is);
        ed.commit();
    }

    public static String getismute(Context c) {
        initSP(c);
        return sp.getString("ismute", "0-15");
    }

    // 车机手机号存取
    public static void setchejiNumber(Context c, String number) {
        initSP(c);
        ed.putString("chejinumber", number);
        ed.commit();
    }

    public static String getchejiNumber(Context c) {
        initSP(c);
        return sp.getString("chejinumber", "0");
    }

    // 上锁文件列表存取
    // public static void setshangsuolist(Context c, String list){
    // initSP(c);
    // ed.putString("shangsuolist", list);
    // ed.commit();
    // }
    // public static String getshangsuolist(Context c){
    // initSP(c);
    // return sp.getString("shangsuolist", "0");
    // }
    // public static void addshangsuofile(Context c, String name){
    // initSP(c);
    // String str = getshangsuolist(c);
    // if(str.equals("0")){
    // setshangsuolist(c, name);
    // }else{
    // setshangsuolist(c, str+","+name);
    // }
    // }
    // public static void moveshangsuofile(Context c, String name){
    // initSP(c);
    // String str = getshangsuolist(c);
    // if(!str.equals("0")){
    // String[] ss = str.split(",");
    // String list = "";
    // for (int i = 0; i < ss.length; i++) {
    // if(!ss[i].equals(name)){
    // list+=ss[i]+",";
    // }
    // }
    // list = list.substring(0, list.length()-1);
    // setshangsuolist(c, list);
    // }
    // }
    // public static boolean isshangsuo(Context c, String name){
    // initSP(c);
    // String str = getshangsuolist(c);
    // if(!str.equals("0")){
    // String[] ss = str.split(",");
    // for (int i = 0; i < ss.length; i++) {
    // if(ss[i].equals(name)){
    // return true;
    // }
    // }
    // }
    // return false;
    // }

    // 紧急文件列表存取
    // public static void setjinjilist(Context c, String list){
    // initSP(c);
    // ed.putString("jinjilist", list);
    // ed.commit();
    // }
    // public static String getjinjilist(Context c){
    // initSP(c);
    // return sp.getString("jinjilist", "0");
    // }
    // public static void addjinjifile(Context c, String name){
    // initSP(c);
    // String str = getjinjilist(c);
    // if(str.equals("0")){
    // setjinjilist(c, name);
    // }else{
    // setjinjilist(c, str+","+name);
    // }
    // }
    // public static void movejinjifile(Context c, String name){
    // initSP(c);
    // String str = getjinjilist(c);
    // if(!str.equals("0")){
    // String[] ss = str.split(",");
    // String list = "";
    // for (int i = 0; i < ss.length; i++) {
    // if(!ss[i].equals(name)){
    // list+=ss[i]+",";
    // }
    // }
    // list = list.substring(0, list.length()-1);
    // setjinjilist(c, list);
    // }
    // }
    // public static boolean isjinji(Context c, String name){
    // initSP(c);
    // String str = getjinjilist(c);
    // if(!str.equals("0")){
    // String[] ss = str.split(",");
    // for (int i = 0; i < ss.length; i++) {
    // if(ss[i].equals(name)){
    // return true;
    // }
    // }
    // }
    // return false;
    // }

    // 电话本存取
    public static void setContacts(Context c, String s) {
        initSP(c);
        ed.putString("contacts", s);
        ed.commit();
    }

    public static HashMap<String, String> getContacts(Context c) {
        initSP(c);
        String[] cs = sp.getString("contacts", "").split("-llx-");
        if (cs.length > 0) {
            HashMap<String, String> map = new HashMap<String, String>();
            for (int i = 0; i < cs.length; i++) {
                String[] contact = cs[i].split("---");
                if (contact.length == 2) {
                    map.put(contact[0], contact[1]);
                }
            }
            return map;
        } else {
            return null;
        }
    }

    public static ArrayList<HashMap<String, String>> getContacts2list(Context c) {
        initSP(c);
        ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        String[] cs = sp.getString("contacts", "").split("-llx-");
        if (cs.length > 0) {
            for (int i = 0; i < cs.length; i++) {
                HashMap<String, String> map = new HashMap<String, String>();
                String[] contact = cs[i].split("---");
                if (contact.length == 2) {
                    map.put("name", contact[0]);
                    map.put("number", contact[1]);
                    list.add(map);
                }
            }
            return list;
        } else {
            return null;
        }
    }

    public static String Number2Name(Context c, String s) {
        initSP(c);
        String[] cs = sp.getString("contacts", "").split("-llx-");
        for (int i = 0; i < cs.length; i++) {
            if (cs[i].contains(s)) {
                return cs[i].split("---")[0];
            }
        }
        return "";
    }

    public static String Name2Number(Context c, String s) {
        initSP(c);
        String[] cs = sp.getString("contacts", "").split("-llx-");
        for (int i = 0; i < cs.length; i++) {
            if (cs[i].split("---")[0].equals(s)) {
                return cs[i].split("---")[1];
            }
        }
        return "";
    }

    // 给一位数前面加个0
    public static String addZero(int i) {
        if (i > -1 && i < 10) {
            return "0" + i;
        } else {
            return "" + i;
        }
    }

    public static int getScreenBrightness(Context context) {
        int screenBrightness = 255;
        try {
            screenBrightness = Settings.System.getInt(
                    context.getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS);
        } catch (Exception localException) {

        }
        return screenBrightness;
    }

    /**
     * 设置当前屏幕亮度值 0--255
     */
    public static void saveScreenBrightness(Context context, int paramInt) {
        try {
            Settings.System.putInt(context.getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS, paramInt);
        } catch (Exception localException) {
            localException.printStackTrace();
        }
    }

    /**
     * 获取版本号
     *
     * @return 当前应用的版本号
     */
    public static String getVersion(Context context) {
        try {
            PackageManager manager = context.getPackageManager();
            PackageInfo info = manager.getPackageInfo(context.getPackageName(),
                    0);
            String version = info.versionName;
            return "   " + version;
        } catch (Exception e) {
            e.printStackTrace();
            return "   ";
        }
    }

    /**
     * 获取版本号
     *
     * @return 当前应用的版本号
     */
    public static int getVersionCode(Context context) {
        try {
            PackageManager manager = context.getPackageManager();
            PackageInfo info = manager.getPackageInfo(context.getPackageName(),
                    0);
            int version = info.versionCode;
            return version;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    // 整型转为4字节
    public static void long2Byte(byte[] bb, long x) {
        bb[0] = (byte) (x >> 24);
        bb[1] = (byte) (x >> 16);
        bb[2] = (byte) (x >> 8);
        bb[3] = (byte) (x >> 0);
    }

    // 8字节转为整数
    public static long getLong(byte[] bb) {
        return ((((long) bb[0] & 0xff) << 56) | (((long) bb[1] & 0xff) << 48)
                | (((long) bb[2] & 0xff) << 40) | (((long) bb[3] & 0xff) << 32)
                | (((long) bb[4] & 0xff) << 24) | (((long) bb[5] & 0xff) << 16)
                | (((long) bb[6] & 0xff) << 8) | (((long) bb[7] & 0xff) << 0));
    }

    // 整型转为4字节byte
    public static byte[] intToByteArray1(int i) {
        byte[] result = new byte[4];
        result[0] = (byte) ((i >> 24) & 0xFF);
        result[1] = (byte) ((i >> 16) & 0xFF);
        result[2] = (byte) ((i >> 8) & 0xFF);
        result[3] = (byte) (i & 0xFF);
        return result;
    }

    // 打开lanucher选择界面
    public static void StartMain(Context c) {
        Intent mHomeIntent = null;
        mHomeIntent = new Intent(Intent.ACTION_MAIN, null);
        mHomeIntent.addCategory(Intent.CATEGORY_HOME);
        mHomeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        c.startActivity(mHomeIntent);
    }

    // 发消息
    public static boolean SendMessage(int what, int arg1, int arg2,
                                      String content, Handler d) {
        if (d != null) {
            Message msg = new Message();
            msg.what = what;
            msg.arg1 = arg1;
            msg.arg2 = arg2;
            if (content != null)
                msg.obj = content;
            d.sendMessage(msg);
            return true;
        } else {
            return false;
        }
    }

    public static String InsertString(String src, int site, String ins) {
        String sR = "";
        if (site > src.length() || site < 0) {
            return sR;
        }

        String str1 = src.substring(0, site);
        String str2 = src.substring(site);
        sR = str1 + ins + str2;
        return sR;
    }

    /**
     * 将角度转换为弧度，以用于三角函数的运算
     *
     * @param degree
     * @return
     */
    public static double degreeToRadian(double degree) {
        return (degree * Math.PI) / 180.0d;
    }

    // 在GPS模块中得到的数据
    // time = 时间 hhmmss.sss(时分秒.毫秒)格式 080250.000
    // date = UTC日期，ddmmyy(日月年)格式 130710
    // $GPRMC,080250.000,A,2234.3326,N,11405.2853,E,0.07,250.71,130710,,*00
    public static String GetTimeBeiJing(String time, String date) {
        String strTime = time; // <1> UTC时间，hhmmss.sss(时分秒.毫秒)格式
        if (strTime != null) {
            if (strTime.length() >= 6) {
                String s1 = strTime.substring(0, 5);

                String s2 = date;
                if (s2 != null) {
                    if (s2.length() == 6) {
                        long ldate = Function.stringToLong(s2 + s1,
                                "ddMMyyHHmmss") + 8 * 60 * 60 * 1000;
                        Date xx = Function.longToDate(ldate, "yyyyMMddHHmmss");
                        return Function.dateToString(xx, "yyyy/MM/dd HH:mm:ss");
                    }
                }
            }
        }
        return " ";
    }

    public static String getDistance(int i) {
        if (i > -1 && i < 1000) {
            return i + "m";
        } else if (i >= 1000) {
            if ((i % 1000) / 100 == 0) {
                return (i / 1000) + "km";
            } else {
                return (i / 1000) + "." + ((i % 1000) / 100) + "km";
            }
        } else {
            return "--km";
        }
    }

}
