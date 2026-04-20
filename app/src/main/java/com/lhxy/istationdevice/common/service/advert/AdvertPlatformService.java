package com.lhxy.istationdevice.common.service.advert;

import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.service.BaseService;
import com.lhxy.istationdevice.common.service.download.DownLoadManage;
import com.lhxy.istationdevice.common.service.listenner.UpdateUIListenner;
import com.lhxy.istationdevice.common.utils.AdvertAnalysisUtils;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.DownLoadInfoModel;
import com.lhxy.istationdevice.retrofit.ApiManager;

import java.util.List;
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

public class AdvertPlatformService extends BaseService {

    private final String TAG = "AdvertPlatformService";

    private int nofityId;

    private Intent intent = new Intent("com.lhxy.istationdevice.ui.activity.MsgReceiver");

    private ScheduledExecutorService executorService = Executors.newScheduledThreadPool(5);

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        String time = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetAdvertInterfaceInterval", "10");
        executorService.scheduleAtFixedRate(new TaskHandleRun(), 10, Integer.valueOf(time), TimeUnit.SECONDS);
        return null;
    }

    private Call<NotifyResult> resultCall = null;

    class TaskHandleRun implements Runnable {

        @Override
        public void run() {
            try {
                if (AndroidUtils.isNetConnected()) {
                    resultCall = null;
                    resultCall = ApiManager.apiManager.getNotify(AndroidUtils.getMacAddress());
                    resultCall.enqueue(new Callback<NotifyResult>() {
                        @Override
                        public void onResponse(Call<NotifyResult> call, Response<NotifyResult> response) {
                            //数据请求成功
                            if (response.body() != null && response.body().getResult() == 1) {
                                nofityId = response.body().getNofityId();
                                switch (response.body().getMessageType()) {
                                    case 1:
                                        getChannelContent("" + response.body().getContentId());
                                        break;
                                    case 5:// 获取播放资源下载和节目播放情况
                                        updateNotify();
                                        uploadDownloadInfo();
                                        break;
                                    default:
                                        if (nofityId > 0) {
                                            updateNotify();
                                        }
                                        break;
                                }
                            }

                        }

                        @Override
                        public void onFailure(Call<NotifyResult> call, Throwable t) {
                            //数据请求失败
                            LogUtils.d("AdvertPlatformService", "数据请求失败");
                        }
                    });

                    resultCall = ApiManager.apiManager.myInformation(AndroidUtils.getMacAddress());
                    resultCall.enqueue(new Callback<NotifyResult>() {
                        @Override
                        public void onResponse(Call<NotifyResult> call, Response<NotifyResult> response) {
                            //数据请求成功
                            LogUtils.d(TAG, "myInformation 数据请求成功");
                        }

                        @Override
                        public void onFailure(Call<NotifyResult> call, Throwable t) {
                            //数据请求失败
                            LogUtils.d(TAG, "myInformation 数据请求失败");
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void getChannelContent(String contentId) {
        Call<NotifyResult> resultCall = ApiManager.apiManager.getChannelContent(contentId);
        resultCall.enqueue(new Callback<NotifyResult>() {
            @Override
            public void onResponse(Call<NotifyResult> call, Response<NotifyResult> response) {
                //数据请求成功
                LogUtils.d("AdvertPlatformService", "数据请求成功");
                if (response.body() != null && response.body().getResult() == 1) {
                    updateUIListenner.startUpdateUI(5, "");
                    if (AdvertAnalysisUtils.analyzeChannel(response.body().getContent())) {
                        updateUIListenner.successUpdateUI(6, "");
                        updateNotify();
                    }
                }
            }

            @Override
            public void onFailure(Call<NotifyResult> call, Throwable t) {
                //数据请求失败
                LogUtils.d("AdvertPlatformService", "数据请求失败");
            }
        });
    }

    private void updateNotify() {
        Call<NotifyResult> resultCall = ApiManager.apiManager.postNotify(ApiManager.SERVER_PRODUCT + "/api/notify/" + nofityId);
        resultCall.enqueue(new Callback<NotifyResult>() {
            @Override
            public void onResponse(Call<NotifyResult> call, Response<NotifyResult> response) {
                //数据请求成功
                LogUtils.d("AdvertPlatformService", "updateNotify");
                if (response.body() != null && response.body().getResult() != 1) {
                    LogUtils.d("AdvertPlatformService", "重新发确定接口");
                    updateNotify();
                }
            }

            @Override
            public void onFailure(Call<NotifyResult> call, Throwable t) {
                //数据请求失败
                LogUtils.d("AdvertPlatformService", "数据请求失败");
            }
        });
    }

    private void uploadDownloadInfo() {
        if (AppApplication.uploadDownloadReqBody.getFileName() != null && !AppApplication.uploadDownloadReqBody.getFileName().trim().equals("")) {
            if (AppApplication.uploadDownloadReqBody.getUrl() != null && !AppApplication.uploadDownloadReqBody.getUrl().trim().equals("")) {
                List<DownLoadInfoModel> downLoadInfoModels = DownLoadManage.getInstance().getInfos(AppApplication.uploadDownloadReqBody.getUrl());
                if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                    double compeleteSize = 0;
                    for (DownLoadInfoModel info : downLoadInfoModels) {
                        compeleteSize += info.getCompelete_size();
                    }

                    AppApplication.uploadDownloadReqBody.setFilePercent(JavaUtils.toNumberFormat((compeleteSize / Double.valueOf(AppApplication.uploadDownloadReqBody.getFileSize()) * 100), 2) + "%");
                }
            }
        }

        Call<NotifyResult> resultCall = ApiManager.apiManager.uploadDownloadInfo(AppApplication.uploadDownloadReqBody);
        resultCall.enqueue(new Callback<NotifyResult>() {
            @Override
            public void onResponse(Call<NotifyResult> call, Response<NotifyResult> response) {
                //数据请求成功
                LogUtils.d("AdvertPlatformService", "uploadDownloadInfo");
            }

            @Override
            public void onFailure(Call<NotifyResult> call, Throwable t) {
                //数据请求失败
                LogUtils.d("AdvertPlatformService", "数据请求失败 uploadDownloadInfo");
            }
        });
    }

    private UpdateUIListenner updateUIListenner = new UpdateUIListenner() {
        @Override
        public void startUpdateUI(int operation, String msg) {
            intent.putExtra("operation", operation);
            sendBroadcast(intent);
        }

        @Override
        public void errorUpdateUI(int operation, String msg) {
            intent.putExtra("operation", operation);
            sendBroadcast(intent);
        }

        @Override
        public void successUpdateUI(int operation, String msg) {
            intent.putExtra("operation", operation);
            sendBroadcast(intent);
        }
    };

    @Override
    public boolean onUnbind(Intent intent) {
        // TODO Auto-generated method stub
        if (executorService != null) {
            executorService.shutdown();
            executorService = null;
        }
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        if (executorService != null) {
            executorService.shutdown();
            executorService = null;
        }
    }


}
