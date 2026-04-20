package com.lhxy.istationdevice.common.service.download;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.Constants;
import com.lhxy.istationdevice.common.service.BaseService;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.greendao.gen.BusMediaModel;
import com.lhxy.istationdevice.greendao.gen.BusMediaModelDao;
import com.lhxy.istationdevice.greendao.gen.DownLoadInfoModel;
import com.lhxy.istationdevice.retrofit.ApiManager;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * --
 * Created by 李凯 on 2018/11/7.
 */

public class ResourcesDownLoadService extends BaseService {

    private final String TAG = "ResourcesDownLoadService";

    private ScheduledExecutorService executorService = Executors.newScheduledThreadPool(5);

    private Intent intent = new Intent("com.lhxy.istationdevice.ui.activity.MsgReceiver");

    private BusMediaModelDao busMediaModelDao = null;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        busMediaModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusMediaModelDao();
        executorService.scheduleWithFixedDelay(new TaskHandleRun(), 7000, 40000, TimeUnit.MILLISECONDS);
        return null;
    }

    private CountDownLatch latch;
    private MultiTheradDownLoad multiTheradDownLoad;

    class TaskHandleRun implements Runnable {

        @SuppressLint("LongLogTag")
        @Override
        public void run() {
            List<BusMediaModel> busMediaModels = busMediaModelDao.queryBuilder().where(BusMediaModelDao.Properties.DownloadState.eq(0), BusMediaModelDao.Properties.FileResult.eq(0)).list();
            if ((busMediaModels != null) && busMediaModels.size() > 0) {
                BusMediaModel busMediaModel = busMediaModels.get(0);
                String downLoadPath = ApiManager.SERVER_PRODUCT + busMediaModel.getDownloadUrls().split(",")[0];
                if (busMediaModel.getDataState() == 0) {
                    List<DownLoadInfoModel> downLoadInfoModels = DownLoadManage.getInstance().getInfos(downLoadPath);
                    if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                        for (DownLoadInfoModel downLoadInfoModel : downLoadInfoModels) {
                            DownLoadManage.getInstance().deleInfos(downLoadInfoModel);
                        }
                    }
                    busMediaModel.setDataState(1);
                    busMediaModelDao.update(busMediaModel);
                }

                latch = new CountDownLatch(4);
                multiTheradDownLoad = new MultiTheradDownLoad(downLoadPath, latch, 4, busMediaModel.get_id(), downLoadCallback,
                        Constants.SD_ROOT + Constants.TMP_NETWORK_RES_PATH);
                multiTheradDownLoad.downloadPart();
            } else {
                AppApplication.uploadDownloadReqBody.setFileName("");
                AppApplication.uploadDownloadReqBody.setChannel("");
                AppApplication.uploadDownloadReqBody.setFilePercent("资源已经下载完成");
            }
            busMediaModels = null;
        }
    }

    private DownLoadCallback downLoadCallback = new DownLoadCallback() {
        @Override
        public void onDownLoadComplete(int operation) {
            if (operation > 0) {
                multiTheradDownLoad = null;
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
            latch = null;
        }

        if (executorService != null) {
            executorService.shutdownNow();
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
            latch = null;
        }
        if (executorService != null) {
            executorService.shutdownNow();
            executorService = null;
        }
    }

}
