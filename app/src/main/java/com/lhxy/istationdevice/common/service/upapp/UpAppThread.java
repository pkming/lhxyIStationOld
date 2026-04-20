package com.lhxy.istationdevice.common.service.upapp;

import android.content.Intent;
import android.util.Log;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.Constants;
import com.lhxy.istationdevice.common.service.advert.NotifyResult;
import com.lhxy.istationdevice.common.service.download.DownLoadCallback;
import com.lhxy.istationdevice.common.service.download.MultiTheradDownLoad;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.retrofit.ApiManager;

import java.util.concurrent.CountDownLatch;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 处理广告平台请求数据
 * <p>
 * Created by 李凯 on 2018/10/30.
 */

public class UpAppThread extends Thread {

    private final String TAG = "UpAppService";
    private Intent intent = new Intent("com.lhxy.istationdevice.ui.activity.MsgReceiver");
    private String strApkUrl="";

    @Override
    public void run() {
        super.run();
        if (AndroidUtils.isNetConnected()) {
            Call<NotifyResult> resultCall = ApiManager.apiManager.getUpVersionInfo("admin");
            resultCall.enqueue(new Callback<NotifyResult>() {
                @Override
                public void onResponse(Call<NotifyResult> call, Response<NotifyResult> response) {
                    //数据请求成功
                    if (response.body()!=null && response.body().getResult() == 1) {
                        String message = response.body().getMessage();
                        if(message!=null && !message.trim().equals("")){
                            if(-1!=message.trim().toLowerCase().lastIndexOf(".apk") && -1!=message.trim().toLowerCase().lastIndexOf("v")){
                                strApkUrl=message;
                                message=message.substring(message.trim().toLowerCase().lastIndexOf("v")+1,message.trim().toLowerCase().lastIndexOf(".apk"));
                                if((message!=null) && !message.trim().equals("")){
                                    Log.d(TAG, "Message:" + message);
                                    Log.d(TAG, "LocalVersion:" + AndroidUtils.getLocalVersion());
                                    if(AndroidUtils.getLocalVersion()<Integer.valueOf(message)){
                                        handleDownLoad();
                                    }
                                }
                            }
                        }
                    }

                }

                @Override
                public void onFailure(Call<NotifyResult> call, Throwable t) {
                    //数据请求失败
                    Log.d("AdvertPlatformService", "数据请求失败");
                }
            });
        }
    }

    private void handleDownLoad(){
        Log.d(TAG, "downLoadAPKPath：" + strApkUrl);
        CountDownLatch latch = new CountDownLatch(4);
        MultiTheradDownLoad multiTheradDownLoad = new MultiTheradDownLoad(strApkUrl, latch, 4, 0,downLoadCallback,
                Constants.SD_ROOT+Constants.APK_RES_PATH);
        multiTheradDownLoad.downloadAPK();
    }

    private DownLoadCallback downLoadCallback=new DownLoadCallback() {
        @Override
        public void onDownLoadComplete(int operation) {
            intent.putExtra("operation", operation);
            AppApplication.getContext().sendBroadcast(intent);
        }
    };


}
