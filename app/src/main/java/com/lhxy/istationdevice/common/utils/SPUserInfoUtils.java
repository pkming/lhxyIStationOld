package com.lhxy.istationdevice.common.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.support.v4.content.SharedPreferencesCompat;

import java.util.Map;

/**
 * --
 * Created by 李凯 on 2017/11/23.
 */

public class SPUserInfoUtils {

    //文件名
    private static String FILLNAME = "IStationDeviceInfo";

    public static final String ISFRIST="isfrist";

    //用户基本信息
    public static final String USERID="userId";
    public static final String ACCOUNT="account";
    public static final String ISLOGIN="isLogin";
    public static final String SESSIONID="sessionId";
    public static final String BUYGOTO="buygoto";
    public static final String SELLGOTO="sellgoto";

    //公交信息
    public static final String BUSLINENAME="busLineName";//当前线路
    public static final String BUSDIRECTIONNAME="busDirectionName";//当前线路方向
    public static final String ISSWITCHBUSLINE="isSwitchBusLine";//是否切换当前线路
    public static final String LINEATTRIBUTE="lineAttribute";//线路属性 1:对开 2:环线 3:防反

    public static final String CARDSTATUSINFO="cardStatusInfo";//刷卡状态信息

    public static final String LINENUMBER="lineNumber";//线路编号

    public static final String ISCONFIGVALID="isConfigValid";//配置是否生效
    public static final String ISAUTHORIZATION="isAuthorization";//是否授权
//    public static final String AUTHORIZATIONID="authorizationID";//平台名称
//    public static final String AUTHORIZATIONUSER="authorizationUser";//平台账号

    //基本设置
//    public static final String BUSINNERVOLUME="InnerVolume";//车内音量
//    public static final String BUSOUTSIDEVOLUME="ExternalVolume";//车外音量
//    public static final String BUSSHOUTINGVOLUME="shoutingVolume";//喊话音量
//    public static final String BUSDISPATCHVOLUME="dispatchVolume";//调度音量
//    public static final String ISSWITCHTTS="isSwitchTTS";//TTS开关
//    public static final String BUSTTSINNERVOLUME="TTSInnerVolume";//TTS车内音量
//    public static final String BUSTTSOUTSIDEVOLUME="TTSExternalVolume";//TTS车外音量

    //串口设置
//    public static final String SERIALPORTPROTOCOL2321="serialPortProtocol2321";//协议
//    public static final String SERIALPORTPROTOCOL2322="serialPortProtocol2322";//协议
//    public static final String SERIALPORTPROTOCOL485="serialPortProtocol485";//协议

//    public static final String SERIALPORTPROTOCOLTYPE485="serialPortProtocolType485";//类型协议
//    public static final String BAUDRATE2321="baudRate2321";//波特率
//    public static final String BAUDRATE2322="baudRate2322";//波特率
//    public static final String BAUDRATE485="baudRate485";//波特率
//    public static final String PROTOCOLTYPE="protocolType";//协议类型

//    public static final String PROTOCOLDISPATCH="protocolDispatch";//调度协议

    //调度信息
    public static final String DEPARTURETIME="departureTime";//发车时间
    public static final String ARRIVESTATIONTIME="arriveStationTime";//到站时间
    public static final String UPLINK="uplink";//方向
    public static final String LINEGUID="lineGuid";//线路GUID
    public static final String SCHEDULENO="scheduleNo";//班次
    public static final String TIMESNO="timesNo";//躺次
    public static final String DISPATCHSTATE="dispatchState";//调度状态
    public static final String OT="ot";//当前时间超过发车通知时间（）分钟时，设备不再提醒 （默认 60 0：设备默认时长）
    public static final String OTS="ots";//当前时间超过发车时间，但不超过一个小时，设备（）分钟TTS 播读提醒一次（默认 1）
    public static final String TS="ts";//设备收到发车通知（）分钟提醒一次（当前时间没有超过发车时间）（默认 3）

    public static final String NEXTTRIP="nextTrip";//下趟下行发车 07:19
    public static final String THISTRIP="thisTrip";//本趟上行发车 06:39
    public static final String TOMORROW="tomorrow";
    public static final String REAR="rear";//后车车距
    public static final String FRONT="front";//前车车距

    public static final String ISCHARTEREDBUS="isCharteredBus";//是否包车
    public static final String ISETHERNETENABLED="ethernetEnabled";//以太网开关

    public static final String LASTTIMELATITUDE="lastTimeLatitude";//上次纬度
    public static final String LASTTIMELONGITUDE="lastTimeLongitude";//上次经度
    public static final String TOTALMILEAGE="totalMileage";//总里程

    public static final String DRIVERID="driverID";//司机工号
    public static final String DRIVERNAME="driverName";//司机姓名
    public static final String DRIVERSTATE="driverState";//司机状态
    public static final String REMINDERCOUNT="reminderCount";//提醒次数

    public static final String DRIVERCARDID="driverCardId";//卡号ID
    public static final String CARDTIME="cardTime";//刷卡时间
    public static final String ISRFIDGETREPORT="isRfidGetReport";//刷卡数据是否上传



    /**
     * 存入某个key对应的value值
     *
     * @param context
     * @param key
     * @param value
     */
    public static void put(Context context, String key, Object value) {
        SharedPreferences sp = context.getSharedPreferences(FILLNAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor edit = sp.edit();
        if (value instanceof String) {
            edit.putString(key, (String) value);
        } else if (value instanceof Integer) {
            edit.putInt(key, (Integer) value);
        } else if (value instanceof Boolean) {
            edit.putBoolean(key, (Boolean) value);
        } else if (value instanceof Float) {
            edit.putFloat(key, (Float) value);
        } else if (value instanceof Long) {
            edit.putLong(key, (Long) value);
        }
        SharedPreferencesCompat.EditorCompat.getInstance().apply(edit);
    }

    /**
     * 得到某个key对应的值
     *
     * @param context
     * @param key
     * @param defValue
     * @return
     */
    public static Object get(Context context, String key, Object defValue) {
        SharedPreferences sp = context.getSharedPreferences(FILLNAME, Context.MODE_PRIVATE);
        if (defValue instanceof String) {
            return sp.getString(key, (String) defValue);
        } else if (defValue instanceof Integer) {
            return sp.getInt(key, (Integer) defValue);
        } else if (defValue instanceof Boolean) {
            return sp.getBoolean(key, (Boolean) defValue);
        } else if (defValue instanceof Float) {
            return sp.getFloat(key, (Float) defValue);
        } else if (defValue instanceof Long) {
            return sp.getLong(key, (Long) defValue);
        }
        return null;
    }

    /**
     * 返回所有数据
     *
     * @param context
     * @return
     */
    public static Map<String, ?> getAll(Context context) {
        SharedPreferences sp = context.getSharedPreferences(FILLNAME, Context.MODE_PRIVATE);
        return sp.getAll();
    }

    /**
     * 移除某个key值已经对应的值
     *
     * @param context
     * @param key
     */
    public static void remove(Context context, String key) {
        SharedPreferences sp = context.getSharedPreferences(FILLNAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor edit = sp.edit();
        edit.remove(key);
        SharedPreferencesCompat.EditorCompat.getInstance().apply(edit);
    }

    /**
     * 清除所有内容
     *
     * @param context
     */
    public static void clear(Context context) {
        SharedPreferences sp = context.getSharedPreferences(FILLNAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor edit = sp.edit();
        edit.clear();
        SharedPreferencesCompat.EditorCompat.getInstance().apply(edit);
    }

}
