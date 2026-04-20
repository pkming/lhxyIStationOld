package com.lhxy.istationdevice.common.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.log.LogUtils;

/**
 * --
 * Created by 李凯 on 2018/9/26.
 */

public class NetWorkStateReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        WifiManager mWifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo mWifiInfo = mWifiManager.getConnectionInfo();
        int wifi = mWifiInfo.getRssi();
        LogUtils.d("NetWorkStateReceiver", "Time:" + System.currentTimeMillis() +",Wifi:"+wifi);
        //获取wifi信号强度
        if (wifi > -50 && wifi < 0) {//最强
            updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.wtrongest));
        } else if (wifi > -70 && wifi < -50) {//较强
            updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.stronger));
        } else if (wifi > -80 && wifi < -70) {//较弱
            updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.weaker));
        } else if (wifi > -100 && wifi < -80) {//微弱
            updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.weak));
        } else {//无连接
            updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.unconnected));
        }
        mWifiInfo = null;
        mWifiManager = null;
    }

    private WifiUpdateActivityUI updateActivityUI;

    public void setUpdateActivityUI(WifiUpdateActivityUI updateActivityUI) {
        this.updateActivityUI = updateActivityUI;
    }


    public interface WifiUpdateActivityUI {
        void updateUI(String signal);
    }
}
