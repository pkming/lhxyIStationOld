package com.lhxy.istationdevice.common.service;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;

/**
 * --
 * Created by 李凯 on 2018/9/26.
 */

public class GSMPhoneStatListener extends PhoneStateListener {

    //获取信号强度
    @Override
    public void onSignalStrengthsChanged(SignalStrength signalStrength) {
        super.onSignalStrengthsChanged(signalStrength);

        int gsmSignalStrength = signalStrength.getGsmSignalStrength();
        int dbm = -113 + 2 * gsmSignalStrength;

        ConnectivityManager connManager = (ConnectivityManager) AppApplication.getContext().getSystemService(Context.CONNECTIVITY_SERVICE); // 获取网络服务
        // 获取网络类型，如果为空，返回无网络
        NetworkInfo activeNetInfo = connManager.getActiveNetworkInfo();

        LogUtils.d("GSMPhoneStatListener", "Time:" + System.currentTimeMillis() +",dbm:"+dbm);
        if ((null == connManager)) { // 为空则认为无网络
            if(updateActivityUI!=null){
                updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.nosignal));
            }
        } else if (activeNetInfo == null || !activeNetInfo.isAvailable() || !AndroidUtils.isMobileEnableReflex()) {
            if(updateActivityUI!=null){
                updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.nosignal));
            }
        } else if (dbm <= 0 && dbm >= -50) {//最强
            if(updateActivityUI!=null){
                updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.wtrongest));
            }
        } else if (dbm < -50 && dbm >= -70) {//较强
            if(updateActivityUI!=null){
                updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.stronger));
            }
        } else if (dbm < -70 && dbm >= -80) {//较弱
            if(updateActivityUI!=null){
                updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.weaker));
            }
        } else if (dbm < -80 && dbm >= -100) {//微弱
            if(updateActivityUI!=null){
                updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.weak));
            }
        } else {
            if(updateActivityUI!=null){
                updateActivityUI.updateUI(AppApplication.getContext().getResources().getString(R.string.nosignal));
            }
        }
        activeNetInfo=null;
        connManager=null;
    }

    private GSMUpdateActivityUI updateActivityUI;

    public void setUpdateActivityUI(GSMUpdateActivityUI updateActivityUI) {
        this.updateActivityUI = updateActivityUI;
    }

    public interface GSMUpdateActivityUI {
        void updateUI(String signal);
    }
}

