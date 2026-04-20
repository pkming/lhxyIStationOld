package com.lhxy.istationdevice.common.service.upapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;
import android.util.Log;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.Constants;
import com.lhxy.istationdevice.common.service.BaseService;
import com.lhxy.istationdevice.common.service.advert.NotifyResult;
import com.lhxy.istationdevice.common.service.download.DownLoadCallback;
import com.lhxy.istationdevice.common.service.download.MultiTheradDownLoad;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.retrofit.ApiManager;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 处理广告平台请求数据
 * <p>
 * Created by 李凯 on 2018/10/30.
 */
public class UpAppService extends BaseService {

    private final String TAG = "UpAppService";

    private ScheduledExecutorService executorService = Executors.newScheduledThreadPool(5);
    private Intent intent = new Intent("com.lhxy.istationdevice.ui.activity.MsgReceiver");
    private String strApkUrl="";

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {

        new Thread(){
            @Override
            public void run() {
                super.run();

                if (!AndroidUtils.isNetConnected()){
                    try {
                        Thread.sleep(40000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                if (AndroidUtils.isNetConnected()) {
                    Call<NotifyResult> resultCall = ApiManager.apiManager.getUpVersionInfo(String.valueOf(SPUserInfoUtils.get(AppApplication.getContext(),"NetAdvertUser","admin")));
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
                                        if(message!=null && !message.trim().equals("")){
                                            LogUtils.d(TAG, "Message:" + message);
                                            LogUtils.d(TAG, "LocalVersion:" + AndroidUtils.getLocalVersion());
                                            if(AndroidUtils.getLocalVersion()<Integer.valueOf(message)){
                                                downLoadCallback.onDownLoadComplete(4);
                                                executorService.schedule(new TaskHandleRun(), 0, TimeUnit.MILLISECONDS);
                                            }else {
                                                downLoadCallback.onDownLoadComplete(3);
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
        }.start();

        return null;
    }

    private CountDownLatch latch;
    MultiTheradDownLoad multiTheradDownLoad=null;
    class TaskHandleRun implements Runnable {

        @SuppressLint("LongLogTag")
        @Override
        public void run() {
                LogUtils.d(TAG, "downLoadAPKPath：" + strApkUrl);
                latch = new CountDownLatch(4);
                multiTheradDownLoad = new MultiTheradDownLoad(strApkUrl, latch, 4, 0,downLoadCallback,
                        Constants.SD_ROOT+Constants.APK_RES_PATH);
                multiTheradDownLoad.downloadAPK();
        }
    }

    private DownLoadCallback downLoadCallback=new DownLoadCallback() {
        @Override
        public void onDownLoadComplete(int operation) {
            if(operation>0){
                multiTheradDownLoad=null;
            }
            intent.putExtra("operation", operation);
            sendBroadcast(intent);
        }
    };

    @Override
    public boolean onUnbind(Intent intent) {
        // TODO Auto-generated method stub
        if (latch != null) {
            while (latch.getCount() > 0) {
                latch.countDown();
            }
            latch=null;
        }
        if (executorService != null) {
            executorService.shutdown();
            executorService = null;
        }
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        if (latch != null) {
            while (latch.getCount() > 0) {
                latch.countDown();
            }
            latch=null;
        }
        if (executorService != null) {
            executorService.shutdown();
            executorService = null;
        }
    }


}
