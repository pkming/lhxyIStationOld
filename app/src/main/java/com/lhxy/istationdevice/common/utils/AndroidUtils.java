package com.lhxy.istationdevice.common.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.storage.StorageManager;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.log.LogUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

/**
 * --
 * Created by 李凯 on 2017/11/8.
 */

public class AndroidUtils {

    /**
     * 获取设备存储目录
     *
     * @return
     */
    public static String[] getPrimaryStoragePath() {
        try {
            StorageManager sm = (StorageManager) AppApplication.getContext().getSystemService(AppApplication.getContext().STORAGE_SERVICE);
            Method getVolumePathsMethod = StorageManager.class.getMethod("getVolumePaths");
            String[] paths = (String[]) getVolumePathsMethod.invoke(sm);
            return paths;
        } catch (Exception e) {
        }
        return null;
    }

    public static boolean isEmpty(Object str) {
        return (str == null || "".equals(str.toString().trim()) || str.toString().trim().length() == 0);
    }

    public static String checkResourcesFirstFile(String dirPath, FileFilter fileFilter, boolean iSuffixFilter) {
        String path = null;
        File file = new File(dirPath);
        File[] childPath = file.listFiles(fileFilter);
        if (childPath != null && childPath.length > 0) {
            for (int i = 0; i < childPath.length; i++) {
                path = childPath[i].getAbsolutePath();
                if (iSuffixFilter) {
                    return path;
                } else {
                    if (path.endsWith("/" + fileFilter.filterString)) {
                        return path;
                    }
                }

            }
            path = "";
        }
        return path;
    }

    public static int dip2px(float dpValue) {
        final float scale = AppApplication.getInstance().getResources().getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }

    /**
     * GPS是否开启
     *
     * @return
     */
    public static boolean isEnabledGps() {
        LocationManager lm = (LocationManager) AppApplication.getContext().getSystemService(Context.LOCATION_SERVICE);
        // 判断GPS是否正常启动
        if (lm != null && !lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            return false;
        }
        return true;
    }

    /**
     * SIM状态是否正常
     *
     * @return
     */
    public static boolean isEnabledSIMCard() {
        TelephonyManager tm = (TelephonyManager) AppApplication.getContext().getSystemService(AppApplication.getContext().TELEPHONY_SERVICE);//取得相关系统服务
        StringBuffer sb = new StringBuffer();
        switch (tm.getSimState()) { //getSimState()取得sim的状态 有下面6中状态
            case TelephonyManager.SIM_STATE_ABSENT:
                return false;
            case TelephonyManager.SIM_STATE_UNKNOWN:
                return false;
            case TelephonyManager.SIM_STATE_NETWORK_LOCKED:
                return false;
            case TelephonyManager.SIM_STATE_PIN_REQUIRED:
                return false;
            case TelephonyManager.SIM_STATE_PUK_REQUIRED:
                return false;
            case TelephonyManager.SIM_STATE_READY:
                return true;
        }
        return true;
    }

    /**
     * 检查wifi是否处开连接状态
     *
     * @return
     */
    public static boolean isWifiConnect() {
        ConnectivityManager connManager = (ConnectivityManager) AppApplication.getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo mWifiInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        return mWifiInfo.isConnected();
    }

    /**
     * 计算地球上任意两点(经纬度)距离
     *
     * @param long1 第一点经度
     * @param lat1  第一点纬度
     * @param long2 第二点经度
     * @param lat2  第二点纬度
     * @return 返回距离 单位：米
     */
    public static double distanceByLongNLat(double long1, double lat1, double long2, double lat2) {
        double a, b, R;
        R = 6378.137;//地球半径
        lat1 = lat1 * Math.PI / 180.0;
        lat2 = lat2 * Math.PI / 180.0;
        a = lat1 - lat2;
        b = (long1 - long2) * Math.PI / 180.0;
        double d;
        double sa2, sb2;
        sa2 = Math.sin(a / 2.0);
        sb2 = Math.sin(b / 2.0);
        d = 2 * R * Math.asin(Math.sqrt(sa2 * sa2 + Math.cos(lat1) * Math.cos(lat2) * sb2 * sb2));
        return d;
    }

    private static double EARTH_RADIUS = 6378.137;

    private static double rad(double d) {
        return d * Math.PI / 180.0;
    }

    /**
     * 通过经纬度获取距离(单位：米)
     *
     * @param lat1
     * @param lng1
     * @param lat2
     * @param lng2
     * @return
     */
    public static double getDistance(double lng1, double lat1, double lng2, double lat2) {
        double radLat1 = rad(lat1);
        double radLat2 = rad(lat2);
        double a = radLat1 - radLat2;
        double b = rad(lng1) - rad(lng2);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2)
                + Math.cos(radLat1) * Math.cos(radLat2)
                * Math.pow(Math.sin(b / 2), 2)));
        s = s * EARTH_RADIUS;
        s = Math.round(s * 10000d) / 10000d;
        s = s * 1000;
        return s;
    }

    public static int getNetWorkType() {
        final int NETWORKTYPE_WIFI = 0;
        final int NETWORKTYPE_4G = 1;
        final int NETWORKTYPE_2G = 2;
        final int NETWORKTYPE_NONE = 3;
        int mNetWorkType = -1;
        ConnectivityManager manager = (ConnectivityManager) AppApplication.getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = manager.getActiveNetworkInfo();
        if (networkInfo != null && networkInfo.isConnected()) {
            String type = networkInfo.getTypeName();
            if (type.equalsIgnoreCase("WIFI")) {
                mNetWorkType = NETWORKTYPE_WIFI;
            } else if (type.equalsIgnoreCase("MOBILE")) {
                return isFastMobileNetwork() ? NETWORKTYPE_4G : NETWORKTYPE_2G;
            }
        } else {
            mNetWorkType = NETWORKTYPE_NONE;//没有网络
        }
        return mNetWorkType;
    }

    /**
     * 判断网络类型
     */
    public static boolean isFastMobileNetwork() {
        TelephonyManager telephonyManager = (TelephonyManager) AppApplication.getContext().getSystemService(Context.TELEPHONY_SERVICE);
        if (telephonyManager.getNetworkType() == TelephonyManager.NETWORK_TYPE_LTE) {
            //这里只简单区分两种类型网络，认为4G网络为快速，但最终还需要参考信号值
            return true;
        }
        return false;
    }

    /**
     * 检查指定文件是否存在
     *
     * @param paths    检查目录
     * @param fileName 指定文件 例如：SourceFile.zip
     * @return
     */
    public static String checkSD(String[] paths, String addPath, String fileName, boolean iSuffixFilter) {
        if (paths != null && paths.length > 0) {
            for (String path : paths) {
                if (path != null && (-1 != path.trim().indexOf("/storage/sdcard1")
                        || -1 != path.trim().indexOf("/mnt/usb_storage") || -1 != path.trim().indexOf("/mnt/usbhost")
                        || -1 != path.trim().indexOf("/mnt/extsd") || -1 != path.trim().indexOf("/mnt/external_sd") || -1 != path.trim().indexOf("/storage/udisk"))) {
                    path += addPath;
                    FileFilter fileFilter = new FileFilter(fileName);

                    LogUtils.d(AndroidUtils.class, "checkSD Start path:" + path);

                    String fromFile = checkResourcesFirstFile(path, fileFilter, iSuffixFilter);


                    if (fromFile != null && !fromFile.trim().equals("")) {
                        fileFilter = null;
                        return fromFile;
                    } else {
                        if (-1 != path.trim().indexOf("/mnt/usb_storage")) {
                            path += "/udisk0";
                            fromFile = checkResourcesFirstFile(path, fileFilter, iSuffixFilter);

                            String suffix = fileName.substring(fileName.lastIndexOf("."));
                            if (fromFile != null && !fromFile.trim().equals("") && -1 != fromFile.lastIndexOf(suffix)) {
                                fileFilter = null;
                                return fromFile;
                            }
                        }
                    }
                    fileFilter = null;
                }
            }
        }
        return null;
    }

    /**
     * 检查网络是否可用
     *
     * @return
     */
    public static boolean isNetConnected() {
        ConnectivityManager conManager = (ConnectivityManager) AppApplication.getContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = conManager.getActiveNetworkInfo();
        if (networkInfo != null)
            return networkInfo.isAvailable();
        return false;
    }

    /**
     * 获取设置Mac地址
     *
     * @return
     */
    public static String getMacAddress() {
        try {
            String macName = loadFileAsString("/sys/class/sunxi_info/sys_info");
            if (macName != null && !macName.trim().equals("")) {
                if (macName.split("sunxi_chipid").length > 1) {
                    String macName1 = macName.split("sunxi_chipid")[1].trim();
                    return macName1.substring(1, macName1.indexOf("sunxi_chiptype")).trim();
                }
            }
            return "piderror";
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String loadFileAsString(String filePath) throws java.io.IOException {
        StringBuffer fileData = new StringBuffer(1000);
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        char[] buf = new char[1024];
        int numRead = 0;
        while ((numRead = reader.read(buf)) != -1) {
            String readData = String.valueOf(buf, 0, numRead);
            fileData.append(readData);
        }
        reader.close();
        return fileData.toString();
    }

    /**
     * 解析json 键的值
     *
     * @param jobj json对象
     * @param name 键
     * @return
     * @throws JSONException
     */
    public static String getValueByName(JSONObject jobj, String name)
            throws JSONException {
        if (jobj.has(name)) {
            return jobj.getString(name);
        }
        return null;
    }

    /**
     * 获取本地软件版本号
     */
    public static int getLocalVersion() {
        int localVersion = 0;
        try {
            PackageInfo packageInfo = AppApplication.getContext().getApplicationContext()
                    .getPackageManager()
                    .getPackageInfo(AppApplication.getContext().getPackageName(), 0);
            localVersion = packageInfo.versionCode;
            Log.d("TAG", "本软件的版本号。。" + localVersion);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return localVersion;
    }

    /**
     * 获取本地软件版本号名称
     */
    public static String getLocalVersionName() {
        String localVersion = "";
        try {
            PackageInfo packageInfo = AppApplication.getContext().getApplicationContext()
                    .getPackageManager()
                    .getPackageInfo(AppApplication.getContext().getPackageName(), 0);
            localVersion = packageInfo.versionName;
            Log.d("TAG", "本软件的版本号。。" + localVersion);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return localVersion;
    }

    public static boolean isMobileEnableReflex() {
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) AppApplication.getContext().getApplicationContext()
                    .getSystemService(Context.CONNECTIVITY_SERVICE);
            Method getMobileDataEnabledMethod = ConnectivityManager.class.getDeclaredMethod("getMobileDataEnabled");
            getMobileDataEnabledMethod.setAccessible(true);
            return (Boolean) getMobileDataEnabledMethod.invoke(connectivityManager);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    /**
     * 获取手机IP
     *
     * @return
     */
    public static String getIP() {
        String IP = null;
        StringBuilder IPStringBuilder = new StringBuilder();
        try {
            Enumeration<NetworkInterface> networkInterfaceEnumeration = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaceEnumeration.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaceEnumeration.nextElement();
                Enumeration<InetAddress> inetAddressEnumeration = networkInterface.getInetAddresses();
                while (inetAddressEnumeration.hasMoreElements()) {
                    InetAddress inetAddress = inetAddressEnumeration.nextElement();
                    if (!inetAddress.isLoopbackAddress() && !inetAddress.isLinkLocalAddress()
                            && inetAddress.isSiteLocalAddress()) {
                        IPStringBuilder.append(inetAddress.getHostAddress().toString() + "\n");
                    }
                }
            }
        } catch (SocketException ex) {

        }

        IP = IPStringBuilder.toString();
        return IP;
    }

    /*
     * @category 判断是否有外网连接（普通方法不能判断外网的网络是否连接，比如连接上局域网）
     * @return
     */
    public static boolean pingWired() {
        String result = null;
        try {
            String ip = "www.baidu.com";// ping 的地址，可以换成任何一种可靠的外网
            Process p = Runtime.getRuntime().exec("ping -c 3 -w 100 " + ip);// ping网址3次
            // 读取ping的内容，可以不加
            InputStream input = p.getInputStream();
            BufferedReader in = new BufferedReader(new InputStreamReader(input));
            StringBuffer stringBuffer = new StringBuffer();
            String content = "";
            while ((content = in.readLine()) != null) {
                stringBuffer.append(content);
            }
            LogUtils.d("------ping-----", "result content : " + stringBuffer.toString());
            // ping的状态
            int status = p.waitFor();
            if (status == 0) {
                result = "success";
                return true;
            } else {
                result = "failed";
            }
        } catch (IOException e) {
            result = "IOException";
        } catch (InterruptedException e) {
            result = "InterruptedException";
        } finally {
            LogUtils.d("----result---", "result = " + result);
        }
        return false;
    }

//    /**
//     * 获取有线IP地址
//     *
//     * @return
//     */
//    public static String getEtherNetIP() {
//        try {
//            for (Enumeration<NetworkInterface> en = NetworkInterface
//                    .getNetworkInterfaces(); en.hasMoreElements();) {
//                NetworkInterface intf = en.nextElement();
//                for (Enumeration<InetAddress> enumIpAddr = intf
//                        .getInetAddresses(); enumIpAddr.hasMoreElements();) {
//                    InetAddress inetAddress = enumIpAddr.nextElement();
//                    if (!inetAddress.isLoopbackAddress()
//                            && inetAddress instanceof Inet4Address) {
//                        return inetAddress.getHostAddress().toString();
//                    }
//                }
//            }
//        } catch (SocketException ex) {
//            LogUtils.e("WifiPreference IpAddress", ex.toString());
//        }
//        return "0.0.0.0";
//    }

    private static int NET_ETHERNET = 1;
    private static int NET_WIFI = 2;
    private static int NET_NOCONNECT = 0;

    public static int isNetworkAvailable() {
        ConnectivityManager connectMgr = (ConnectivityManager) AppApplication.getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo ethNetInfo = connectMgr.getNetworkInfo(ConnectivityManager.TYPE_ETHERNET);
        NetworkInfo wifiNetInfo = connectMgr.getNetworkInfo(ConnectivityManager.TYPE_WIFI);

        if (ethNetInfo != null && ethNetInfo.isConnected()) {
            return NET_ETHERNET;
        } else if (wifiNetInfo != null && wifiNetInfo.isConnected()) {
            return NET_WIFI;
        } else {
            return NET_NOCONNECT;
        }
    }

    /**
     * 得到有线网关的IP地址
     *
     * @return
     */
    public static String getEtherNetIp() {
        try {
            // 获取本地设备的所有网络接口
            Enumeration<NetworkInterface> enumerationNi = NetworkInterface
                    .getNetworkInterfaces();
            while (enumerationNi.hasMoreElements()) {
                NetworkInterface networkInterface = enumerationNi.nextElement();
                String interfaceName = networkInterface.getDisplayName();
                Log.i("tag", "网络名字" + interfaceName);

                // 如果是有限网卡
                if (interfaceName.equals("eth0")) {
                    Enumeration<InetAddress> enumIpAddr = networkInterface
                            .getInetAddresses();

                    while (enumIpAddr.hasMoreElements()) {
                        // 返回枚举集合中的下一个IP地址信息
                        InetAddress inetAddress = enumIpAddr.nextElement();
                        // 不是回环地址，并且是ipv4的地址
                        if (!inetAddress.isLoopbackAddress()
                                && inetAddress instanceof Inet4Address) {
                            Log.i("tag", inetAddress.getHostAddress() + "   ");

                            return inetAddress.getHostAddress();
                        }
                    }
                }
            }

        } catch (SocketException e) {
            e.printStackTrace();
        }
        return "";
    }

    /**
     * 获取手机主板名
     *
     * @return 主板名
     */
    public static String getDeviceBoand() {
        return android.os.Build.BOARD;
    }

    /**
     * 获取手机厂商名
     *
     * @return 手机厂商名
     */
    public static String getDeviceManufacturer() {
        return android.os.Build.MANUFACTURER;
    }

    /**
     * 获取手机厂商
     *
     * @return 手机厂商
     */
    public static String getDeviceBrand() {
        return android.os.Build.BRAND;
    }

    /**
     * 获取手机型号
     *
     * @return 手机型号
     */
    public static String getSystemModel() {
        return android.os.Build.MODEL;
    }

    /**
     * 获取手机设备名
     *
     * @return 手机设备名
     */
    public static String getSystemDevice() {
        return android.os.Build.DEVICE;
    }


}
