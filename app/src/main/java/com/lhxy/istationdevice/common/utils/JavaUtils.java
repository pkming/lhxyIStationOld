package com.lhxy.istationdevice.common.utils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * --
 * Created by 李凯 on 2017/11/8.
 */

public class JavaUtils {


    private static String format = "yyyy-MM-dd HH:mm:ss";

    /**
     * Date日期转换String日期
     *
     * @param time
     * @param sformat 格式
     * @return
     */
    public static String dateToString(Date time, String... sformat) {
        SimpleDateFormat formatter = null;
        if (sformat.length > 0) {
            formatter = new SimpleDateFormat(sformat[0], Locale.US);
        } else {
            formatter = new SimpleDateFormat(format, Locale.US);
        }

        String ctime = formatter.format(time);

        return ctime;
    }

    /**
     * 获取日期的月份
     *
     * @param strDate
     * @return
     */
    public static int getMonth(String strDate) {
        try {
            Date date = new SimpleDateFormat(format, Locale.US).parse(strDate);
            Calendar now = Calendar.getInstance();
            now.setTime(date);
            int month = now.get(Calendar.MONTH) + 1;
            return month;
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return 0;
    }

    /***
     * 对象toString输出
     *
     * @param object
     * @return
     */
    public static String toString(Object object) {
        try {
            if (null == object) {
                return " this object is null ! ";
            } else {
                Field[] field = object.getClass().getDeclaredFields();
                StringBuffer sb = new StringBuffer();
                sb.append("{");
                for (int i = 0; i < field.length && field.length > 0; i++) {
                    field[i].setAccessible(true);
                    if (i == field.length - 1) {
                        sb.append(field[i].getName() + ":" + field[i].get(object));
                    } else {
                        sb.append(field[i].getName() + ":" + field[i].get(object) + ",");
                    }
                }
                sb.append("}" + object.getClass().getName());
                return sb.toString();
            }
        } catch (SecurityException e) {
            e.printStackTrace();
            return null;
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return null;
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 保留小数位
     *
     * @param fValue
     * @param digit  保留位
     * @return
     */
    public static String toNumberFormat(double fValue, int digit) {
//        NumberFormat numberFormat = NumberFormat.getNumberInstance();
//        numberFormat.setMaximumFractionDigits(digit);
//        return numberFormat.format(fValue).replaceAll(",","");

        DecimalFormat formater = new DecimalFormat();
        formater.setMaximumFractionDigits(digit);
        formater.setGroupingSize(0);
        formater.setRoundingMode(RoundingMode.FLOOR);
        return formater.format(fValue).replaceAll(",", "");
    }

    public static boolean isEmpty(Object str) {
        return (str == null || "".equals(str.toString().trim()) || str.toString().trim().length() == 0);
    }

    /**
     * 利用正则表达式判断字符串是否是数字
     *
     * @param str
     * @return
     */
    public static boolean isNumeric(String str) {
        Pattern pattern = Pattern.compile("[0-9]*");
        Matcher isNum = pattern.matcher(str);
        if (!isNum.matches()) {
            return false;
        }
        return true;
    }

    public static String bytesToHexString(byte[] src, int byteSize) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || src.length <= 0) {
            return null;
        }
        for (int i = 0; i < byteSize; i++) {
            int v = src[i] & 0xFF;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }

    /**
     * 将String字节转换为16进制数
     *
     * @param s
     * @return
     */
    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] b = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            // 两位一组，表示一个字节,把这样表示的16进制字符串，还原成一个字节
            b[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character
                    .digit(s.charAt(i + 1), 16));
        }
        return b;
    }

    public static byte[] hexStringToBytes(String string) {
        String hexString = string.replaceAll(" ", "").toUpperCase();

        if (hexString.length() <= 0)
            return null;

        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = (byte) (charToByte(hexChars[pos]) << 4 | charToByte(hexChars[pos + 1]));
        }
        return d;
    }

    private static byte charToByte(char c) {
        return (byte) "0123456789ABCDEF".indexOf(c);
    }

    /**
     * 将String转换为16进制数
     *
     * @param content
     * @return
     */
    public static String stringToHexadecimal(String content) {
        String enUnicode = null;
        for (int i = 0; i < content.length(); i++) {
            if (i == 0) {
                enUnicode = Integer.toHexString(content.charAt(i)).toUpperCase();
            } else {
                enUnicode = enUnicode + Integer.toHexString(content.charAt(i)).toUpperCase();
            }
        }
        return enUnicode;
    }

    /**
     * 十进制转十六进制
     *
     * @param data 十进制数字
     * @return
     */
    public static byte[] getBytes(int data) {
        byte[] bytes = new byte[4];
        bytes[0] = (byte) (data & 0xff);
        bytes[1] = (byte) ((data & 0xff00) >> 8);
        bytes[2] = (byte) ((data & 0xff0000) >> 16);
        bytes[3] = (byte) ((data & 0xff000000) >> 24);
        return bytes;
    }

    /**
     * 日期比较大小
     *
     * @param time1
     * @param time2
     * @return
     * @throws ParseException
     */
    public static boolean compare(String time1, String time2) throws ParseException {
        //如果想比较日期则写成"yyyy-MM-dd"就可以了
        SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.US);
        //将字符串形式的时间转化为Date类型的时间
        Date a = sdf.parse(time1);
        Date b = sdf.parse(time2);
        //Date类的一个方法，如果a早于b返回true，否则返回false
        if (a.before(b))
            return true;
        else
            return false;
        /*
		 * 如果你不喜欢用上面这个太流氓的方法，也可以根据将Date转换成毫秒
		if(a.getTime()-b.getTime()<0)
			return true;
		else
			return false;
		*/
    }

    /**
     * 比较相差大小
     *
     * @param nowTime  新时间
     * @param dataTime 旧时间
     * @return
     * @throws ParseException
     */
    public static long compareDifferSize(String nowTime, String dataTime) throws ParseException {
        SimpleDateFormat df = new SimpleDateFormat(format, Locale.US);
        java.util.Date now = df.parse(nowTime);
        java.util.Date date = df.parse(dataTime);
        long l = now.getTime() - date.getTime();
        long day = l / (24 * 60 * 60 * 1000);
        long hour = (l / (60 * 60 * 1000) - day * 24);
        long min = ((l / (60 * 1000)) - day * 24 * 60 - hour * 60);
        long s = (l / 1000 - day * 24 * 60 * 60 - hour * 60 * 60 - min * 60);
        System.out.println("" + day + "天" + hour + "小时" + min + "分" + s + "秒");
        return day;
    }

    /**
     * 比较相差大小
     *
     * @param nowTime  新时间
     * @param dataTime 旧时间
     * @return
     * @throws ParseException
     */
    public static String compareDifferTimeSize(String nowTime, String dataTime) throws ParseException {
        SimpleDateFormat df = new SimpleDateFormat(format, Locale.US);
        java.util.Date now = df.parse(nowTime);
        java.util.Date date = df.parse(dataTime);
        long l = now.getTime() - date.getTime();
        long day = l / (24 * 60 * 60 * 1000);
        long hour = (l / (60 * 60 * 1000) - day * 24);
        long min = ((l / (60 * 1000)) - day * 24 * 60 - hour * 60);
        long s = (l / 1000 - day * 24 * 60 * 60 - hour * 60 * 60 - min * 60);
//        System.out.println(""+day+"天"+hour+"小时"+min+"分"+s+"秒");
        return day + "," + min + "," + s;
    }

    public static String formatDouble(double forma) {
        DecimalFormat df = new DecimalFormat("#0.0");
        return df.format(forma);

    }

    /**
     * 求校验和的算法
     *
     * @param b   需要求校验和的字节数组
     * @param len 长度
     * @return 校验和
     */
    public static byte sumCheck(byte[] b, int len) {
        int sum = 0;
        for (int i = 0; i < len; i++) {
            sum = sum + b[i];
        }
        return (byte) (sum & 0xff);
    }


    /**
     * 求校验和的算法
     *
     * @param buf   需要求校验和的字节数组
     * @param start
     * @param len   长度
     * @return 校验和
     */
    public static int sumCheckINT(byte[] buf, int start, int len) {
        if (buf == null) {
            return 0;
        }
        int checkSum = 0;
        for (; start < len; start++) {
            checkSum += buf[start] & 0xff;
        }
        return checkSum;
    }


    // 16进制转10进制
    public static int HexToInt(String strHex) {
        int nResult = 0;
        if (!IsHex(strHex))
            return nResult;
        String str = strHex.toUpperCase();
        if (str.length() > 2) {
            if (str.charAt(0) == '0' && str.charAt(1) == 'X') {
                str = str.substring(2);
            }
        }
        int nLen = str.length();
        for (int i = 0; i < nLen; ++i) {
            char ch = str.charAt(nLen - i - 1);
            try {
                nResult += (GetHex(ch) * GetPower(16, i));
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        return nResult;
    }

    // 计算16进制对应的数值
    private static int GetHex(char ch) throws Exception {
        if (ch >= '0' && ch <= '9')
            return (int) (ch - '0');
        if (ch >= 'a' && ch <= 'f')
            return (int) (ch - 'a' + 10);
        if (ch >= 'A' && ch <= 'F')
            return (int) (ch - 'A' + 10);
        throw new Exception("error param");
    }

    // 计算幂
    private static int GetPower(int nValue, int nCount) throws Exception {
        if (nCount < 0)
            throw new Exception("nCount can't small than 1!");
        if (nCount == 0)
            return 1;
        int nSum = 1;
        for (int i = 0; i < nCount; ++i) {
            nSum = nSum * nValue;
        }
        return nSum;
    }

    // 判断是否是16进制数
    private static boolean IsHex(String strHex) {
        int i = 0;
        if (strHex.length() > 2) {
            if (strHex.charAt(0) == '0' && (strHex.charAt(1) == 'X' || strHex.charAt(1) == 'x')) {
                i = 2;
            }
        }
        for (; i < strHex.length(); ++i) {
            char ch = strHex.charAt(i);
            if ((ch >= '0' && ch <= '9') || (ch >= 'A' && ch <= 'F') || (ch >= 'a' && ch <= 'f'))
                continue;
            return false;
        }
        return true;
    }

    public static String stringToGBK(String strTmp) throws UnsupportedEncodingException {
        byte[] bytes = new byte[strTmp.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            byte high = Byte.parseByte(strTmp.substring(i * 2, i * 2 + 1), 16);
            byte low = Byte.parseByte(strTmp.substring(i * 2 + 1, i * 2 + 2), 16);
            bytes[i] = (byte) (high << 4 | low);
        }
        return new String(bytes, "gb2312");
    }

    /**
     * double转byte数组，小端模式
     *
     * @param d
     * @return
     */
    public static byte[] doubleToBytes_Little(double d) {
        long l = Double.doubleToLongBits(d);
        byte b[] = new byte[8];
        b[7] = (byte) (0xff & (l >> 56));
        b[6] = (byte) (0xff & (l >> 48));
        b[5] = (byte) (0xff & (l >> 40));
        b[4] = (byte) (0xff & (l >> 32));
        b[3] = (byte) (0xff & (l >> 24));
        b[2] = (byte) (0xff & (l >> 16));
        b[1] = (byte) (0xff & (l >> 8));
        b[0] = (byte) (0xff & l);
        return b;
    }

    /**
     * long转byte数组，小端模式
     *
     * @param l
     * @return
     */
    public static byte[] longToBytes_Little(long l) {
        byte b[] = new byte[8];
        b[7] = (byte) (0xff & (l >> 56));
        b[6] = (byte) (0xff & (l >> 48));
        b[5] = (byte) (0xff & (l >> 40));
        b[4] = (byte) (0xff & (l >> 32));
        b[3] = (byte) (0xff & (l >> 24));
        b[2] = (byte) (0xff & (l >> 16));
        b[1] = (byte) (0xff & (l >> 8));
        b[0] = (byte) (0xff & l);
        return b;
    }

    /**
     * 以大端模式将int转成byte[]
     */
    public static byte[] intToBytesBig(int value) {
        byte[] src = new byte[4];
        src[0] = (byte) ((value >> 24) & 0xFF);
        src[1] = (byte) ((value >> 16) & 0xFF);
        src[2] = (byte) ((value >> 8) & 0xFF);
        src[3] = (byte) (value & 0xFF);
        return src;
    }

    /**
     * 2个字节小端转short
     *
     * @param b
     * @param offset
     * @return
     */
    public static short byteToShort_HL(byte[] b, int offset) {
        short result;
        result = (short) ((((b[offset + 1]) << 8) & 0xff00 | b[offset] & 0x00ff));
        return result;
    }

    /**
     * 4个字节小端转short
     *
     * @param b
     * @param offset
     * @return
     */
    public static int byteToInt_HL(byte[] b, int offset) {
        int result;
        result = (((b[3 + offset] & 0x00ff) << 24) & 0xff000000)
                | (((b[2 + offset] & 0x00ff) << 16) & 0x00ff0000)
                | (((b[1 + offset] & 0x00ff) << 8) & 0x0000ff00)
                | ((b[0 + offset] & 0x00ff));
        return result;
    }

    /**
     * 十六进制转byte数组
     *
     * @param str
     * @return
     */
    public static byte[] hexToBytes(String str) {
        if (str == null || str.trim().equals("")) {
            return new byte[0];
        }
        byte[] bytes = new byte[str.length() / 2];
        for (int i = 0; i < str.length() / 2; i++) {
            String subStr = str.substring(i * 2, i * 2 + 2);
            bytes[i] = (byte) Integer.parseInt(subStr, 16);
        }
        return bytes;
    }

    public static void setSystemDate(String datetime) {
        try {
            Process process = Runtime.getRuntime().exec("sh");
            // String datetime = "20131023.112800"; // 测试的设置的时间【时间格式
            // yyyyMMdd.HHmmss】
            // DataOutputStream os = new DataOutputStream(process.getOutputStream());
            //// os.writeBytes("setprop persist.sys.timezone GMT+8:00\n");
            // os.writeBytes("/system/bin/date -s " + datetime + "\n");
            // os.writeBytes("clock -w\n");
            // os.writeBytes("exit\n");

            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            os.writeBytes("date -s " + datetime + "; \n");
            os.flush();
            os.close();

//            DataOutputStream os = new DataOutputStream(
//                    process.getOutputStream());
//            os.writeBytes("setprop persist.sys.timezone GMT\n");
//            os.writeBytes("/system/bin/date -s " + datetime + "\n");
//            os.writeBytes("clock -w\n");
//            os.writeBytes("exit\n");
//            os.flush();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * crc-ccitt (xmodem)校验
     * @param bytes
     * @return
     */
    public static int crcXModem(byte[] bytes,int startIndex,int dateSize) {
        int crc = 0x00; // initial value
        int polynomial = 0x1021;
        for (int index = startIndex; index <=dateSize; index++) {
            byte b = bytes[index];
            for (int i = 0; i < 8; i++) {
                boolean bit = ((b >> (7 - i) & 1) == 1);
                boolean c15 = ((crc >> 15 & 1) == 1);
                crc <<= 1;
                if (c15 ^ bit)
                    crc ^= polynomial;
            }
        }
        crc &= 0xffff;
        return crc;
    }

    /**
     * @功能: 10进制串转为BCD码
     * @参数: 10进制串
     * @结果: BCD码
     */
    public static byte[] str2Bcd(String asc) {
        int len = asc.length();
        int mod = len % 2;
        if (mod != 0) {
            asc = "0" + asc;
            len = asc.length();
        }
        byte abt[] = new byte[len];
        if (len >= 2) {
            len = len / 2;
        }
        byte bbt[] = new byte[len];
        abt = asc.getBytes();
        int j, k;
        for (int p = 0; p < asc.length() / 2; p++) {
            if ((abt[2 * p] >= '0') && (abt[2 * p] <= '9')) {
                j = abt[2 * p] - '0';
            } else if ((abt[2 * p] >= 'a') && (abt[2 * p] <= 'z')) {
                j = abt[2 * p] - 'a' + 0x0a;
            } else {
                j = abt[2 * p] - 'A' + 0x0a;
            }
            if ((abt[2 * p + 1] >= '0') && (abt[2 * p + 1] <= '9')) {
                k = abt[2 * p + 1] - '0';
            } else if ((abt[2 * p + 1] >= 'a') && (abt[2 * p + 1] <= 'z')) {
                k = abt[2 * p + 1] - 'a' + 0x0a;
            } else {
                k = abt[2 * p + 1] - 'A' + 0x0a;
            }
            int a = (j << 4) + k;
            byte b = (byte) a;
            bbt[p] = b;
        }
        return bbt;
    }

    /**
     * long类型转byte[] (大端)
     *
     * @param n
     * @return
     */
    public static byte[] longToBytesBig(long n) {
        byte[] b = new byte[8];
        b[7] = (byte) (n & 0xff);
        b[6] = (byte) (n >> 8 & 0xff);
        b[5] = (byte) (n >> 16 & 0xff);
        b[4] = (byte) (n >> 24 & 0xff);
        b[3] = (byte) (n >> 32 & 0xff);
        b[2] = (byte) (n >> 40 & 0xff);
        b[1] = (byte) (n >> 48 & 0xff);
        b[0] = (byte) (n >> 56 & 0xff);
        return b;
    }

    /**
     * 将BCD编码的byte数组转换为String
     *
     * @param bcd
     * @return
     */
    public static String bcdString(byte[] bcd) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bcd.length; i++) {
            sb.append(bcd[i] >> 4 & 0xf)
                    .append(bcd[i] & 0xf);
        }
        return sb.toString();
    }
}
