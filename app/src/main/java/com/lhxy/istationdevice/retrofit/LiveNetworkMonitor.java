package com.lhxy.istationdevice.retrofit;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.lhxy.istationdevice.AppApplication;


/**
 * --
 * Created by 李凯 on 2018/3/1.
 */

public class LiveNetworkMonitor {
    private static final Context applicationContext= AppApplication.getContext().getApplicationContext();


    public static boolean isConnected() {
        ConnectivityManager cm =
                (ConnectivityManager) applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null &&
                activeNetwork.isConnectedOrConnecting();
    }
}
