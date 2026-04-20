package com.lhxy.istationdevice.common.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;

/**
 * --
 * Created by 李凯 on 2019/7/29.
 */
public class NetWorkReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        String action = intent.getAction();
        LogUtils.d("NetWorkReceiver", "Time:" + System.currentTimeMillis() + ",action:" + action);
        if (action.equals(ConnectivityManager.CONNECTIVITY_ACTION) || action.equals("android.net.conn.CONNECTIVITY_CHANGE")) {
            switch (AndroidUtils.isNetworkAvailable()) {
                case 1:
                    lanConnectionStatus.setText(context.getResources().getString(R.string.connected));
                    break;
                default:
                    lanConnectionStatus.setText(context.getResources().getString(R.string.unconnected));
                    break;
            }
        }
    }

    public interface LanConnectionStatus {
        public void setText(String content);
    }

    private LanConnectionStatus lanConnectionStatus;

    public void setLanConnectionStatus(LanConnectionStatus lanConnectionStatus) {
        this.lanConnectionStatus = lanConnectionStatus;
    }


}