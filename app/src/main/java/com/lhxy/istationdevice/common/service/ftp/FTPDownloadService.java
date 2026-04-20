package com.lhxy.istationdevice.common.service.ftp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;
import android.util.Log;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.Constants;
import com.lhxy.istationdevice.common.service.BaseService;
import com.lhxy.istationdevice.common.service.download.DownLoadManage;
import com.lhxy.istationdevice.common.service.download.MultiTheradDownLoad;
import com.lhxy.istationdevice.common.utils.FileUtils;
import com.lhxy.istationdevice.common.utils.FtpUtil;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.SilentInstall;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.common.utils.language.SPUtil;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModel;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.DownLoadFTPModel;
import com.lhxy.istationdevice.greendao.gen.DownLoadFTPModelDao;
import com.lhxy.istationdevice.greendao.gen.DownLoadInfoModel;
import com.lhxy.istationdevice.greendao.gen.ReportInfoModel;
import com.lhxy.istationdevice.retrofit.ApiManager;
import com.lhxy.istationdevice.socket.SocketManage;
import com.lhxy.istationdevice.socket.request.Generate808ReqPackage;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 处理FTP下载
 * <p>
 * Created by 李凯 on 2022/03/02.
 */
public class FTPDownloadService extends BaseService {

    private final String TAG = "FTPDownloadService";

    private ScheduledExecutorService executorService = Executors.newScheduledThreadPool(5);
    private Intent intent = new Intent("com.lhxy.istationdevice.ui.activity.MsgReceiver");
    private DownLoadFTPModelDao downLoadFTPModelDao = null;
    private ReportInfoModel reportInfoModel;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        LogUtils.d(TAG, "进入FTPDownloadService");
        apkReconnection = 0;
        busReconnection = 0;
        downLoadManage = DownLoadManage.getInstance();
        downLoadFTPModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getDownLoadFTPModelDao();
        reportInfoModel = new ReportInfoModel();
        reportInfoModel.setTerminalID(((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", "")).trim());
        executorService.scheduleWithFixedDelay(new TaskHandleRun(), 3000, 3000, TimeUnit.MILLISECONDS);
        return null;
    }

    private CountDownLatch latch = null;
    MultiTheradDownLoad multiTheradDownLoad = null;
    private DownLoadFTPModel downLoadFTPModel = null;
    private DownLoadManage downLoadManage = null;
    private DownLoadInfoModel downLoadInfoModel = null;
    private FtpUtil ftpUtil = null;
    private int apkReconnection = 0;
    private int busReconnection = 0;

    class TaskHandleRun implements Runnable {

        @SuppressLint("LongLogTag")
        @Override
        public void run() {
            LogUtils.d(TAG, "进入TaskHandleRun");
            downLoadInfoModel = null;
            List<DownLoadFTPModel> downLoadFTPModels = downLoadFTPModelDao.queryBuilder().where(DownLoadFTPModelDao.Properties.Type.eq(2)).whereOr(DownLoadFTPModelDao.Properties.Status.eq(0), DownLoadFTPModelDao.Properties.AnalysisStatus.eq(0)).list();
            if (downLoadFTPModels != null && downLoadFTPModels.size() > 0) {
                if (!JavaUtils.isEmpty(downLoadFTPModels.get(0).getPlatform()) && downLoadFTPModels.get(0).getPlatform().toLowerCase().equals("al808")) {
                    LogUtils.d(TAG, "有apk要处理");
                    downLoadFTPModel = downLoadFTPModels.get(0);
                    LogUtils.d(TAG, "apk Status:" + downLoadFTPModel.getStatus() + ",AnalysisStatus:" + downLoadFTPModel.getAnalysisStatus());
                    if (downLoadFTPModel.getStatus() == 0) {
                        LogUtils.d(TAG, "apk未下载");
                        LogUtils.d(TAG, "服务器信息:" + downLoadFTPModel.getUrl() + downLoadFTPModel.getLoginName() +
                                downLoadFTPModel.getLoginPwd() + downLoadFTPModel.getServerAddress() + downLoadFTPModel.getServerAddressPort());
                        try {
                            List<DownLoadInfoModel> downLoadInfoModels = downLoadManage.getInfos(downLoadFTPModel.getServerAddress() + downLoadFTPModel.getServerAddressPort() + downLoadFTPModel.getUrl());
                            if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                                downLoadInfoModel = downLoadInfoModels.get(0);
                            }

                            createCountDownLatch();
                            ftpUtil = new FtpUtil(downLoadFTPModel.getServerAddress(), downLoadFTPModel.getServerAddressPort(), downLoadFTPModel.getLoginName(), downLoadFTPModel.getLoginPwd());
                            ftpUtil.downloadSingleFile(downLoadFTPModel.getUrl(), downLoadFTPModel.getLocalPath(),
                                    downLoadInfoModel != null ? downLoadInfoModel.getEnd_pos() : 0L, downLoadInfoModel != null ? downLoadInfoModel.getCompelete_size() : 0L, ftpProgressListener);
                            latch.await();//当你的计数器减为0之前，会在此处一直阻塞。
                        } catch (Exception exception) {
                            LogUtils.d(TAG, "服务器：" + exception.getMessage());
                            exception.printStackTrace();
                            latch.countDown();
                        }

                    } else {//未安装
                        LogUtils.d(TAG, "apk未安装");
                        downLoadFTPModel.setAnalysisStatus(1);
                        downLoadFTPModel.setStatus(1);
                        downLoadFTPModelDao.update(downLoadFTPModel);
                        intent.putExtra("operation", 2);
                        sendBroadcast(intent);
                        if (!AppApplication.iLocalUpdateApp) {
                            SilentInstall silentInstall = new SilentInstall();
                            if (new File(downLoadFTPModel.getLocalPath()).exists()) {
                                silentInstall.installSilent(downLoadFTPModel.getLocalPath());
                            }
                        }
                    }
                } else {
                    LogUtils.d(TAG, "有apk要处理");
                    downLoadFTPModel = downLoadFTPModels.get(0);
                    reportInfoModel.setSerialNumber(downLoadFTPModel.getMsgSerialNumber());
                    LogUtils.d(TAG, "apk Status:" + downLoadFTPModel.getStatus() + ",AnalysisStatus:" + downLoadFTPModel.getAnalysisStatus());
                    if (downLoadFTPModel.getStatus() == 0) {
                        LogUtils.d(TAG, "apk未下载");
                        LogUtils.d(TAG, "服务器信息:" + downLoadFTPModel.getUrl() + downLoadFTPModel.getLoginName() +
                                downLoadFTPModel.getLoginPwd() + downLoadFTPModel.getServerAddress() + downLoadFTPModel.getServerAddressPort());
                        try {
                            List<DownLoadInfoModel> downLoadInfoModels = downLoadManage.getInfos(downLoadFTPModel.getServerAddress() + downLoadFTPModel.getServerAddressPort() + downLoadFTPModel.getUrl());
                            if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                                downLoadInfoModel = downLoadInfoModels.get(0);
                            }

                            createCountDownLatch();
                            ftpUtil = new FtpUtil(downLoadFTPModel.getServerAddress(), downLoadFTPModel.getServerAddressPort(), downLoadFTPModel.getLoginName(), downLoadFTPModel.getLoginPwd());
                            ftpUtil.downloadSingleFile(downLoadFTPModel.getUrl(), downLoadFTPModel.getLocalPath(),
                                    downLoadInfoModel != null ? downLoadInfoModel.getEnd_pos() : 0L, downLoadInfoModel != null ? downLoadInfoModel.getCompelete_size() : 0L, ftpProgressListener);
                            latch.await();//当你的计数器减为0之前，会在此处一直阻塞。
                        } catch (Exception exception) {
                            LogUtils.d(TAG, "服务器：" + exception.getMessage());
                            exception.printStackTrace();
                            latch.countDown();
                        }

                    } else {//未安装
                        LogUtils.d(TAG, "apk未安装");
                        downLoadFTPModel.setAnalysisStatus(1);
                        downLoadFTPModel.setStatus(1);
                        downLoadFTPModelDao.update(downLoadFTPModel);
                        intent.putExtra("operation", 2);
                        sendBroadcast(intent);
                        reportInfoModel.setUpgradeStatus(9);
                        reportInfoModel.setUpgradeProgress(100);
                        SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                        if (!AppApplication.iLocalUpdateApp) {
                            SilentInstall silentInstall = new SilentInstall();
                            if (new File(downLoadFTPModel.getLocalPath()).exists()) {
                                silentInstall.installSilent(downLoadFTPModel.getLocalPath());
                            }
                        }
                    }
                }
                return;
            }

            downLoadFTPModels = downLoadFTPModelDao.queryBuilder().where(DownLoadFTPModelDao.Properties.Type.eq(1)).whereOr(DownLoadFTPModelDao.Properties.Status.eq(0), DownLoadFTPModelDao.Properties.AnalysisStatus.eq(0)).list();
            if (downLoadFTPModels != null && downLoadFTPModels.size() > 0) {
                if (!JavaUtils.isEmpty(downLoadFTPModels.get(0).getPlatform()) && downLoadFTPModels.get(0).getPlatform().toLowerCase().equals("al808")) {
                    LogUtils.d(TAG, "有Bus要处理");
                    downLoadFTPModel = downLoadFTPModels.get(0);
                    reportInfoModel.setSerialNumber(downLoadFTPModel.getMsgSerialNumber());
                    LogUtils.d(TAG, "Bus Status:" + downLoadFTPModel.getStatus() + ",AnalysisStatus:" + downLoadFTPModel.getAnalysisStatus());
                    if (downLoadFTPModel.getStatus() == 0) {
                        LogUtils.d(TAG, "Bus未下载");
                        try {
                            List<DownLoadInfoModel> downLoadInfoModels = downLoadManage.getInfos(downLoadFTPModel.getServerAddress() + downLoadFTPModel.getServerAddressPort() + downLoadFTPModel.getUrl());
                            if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                                downLoadInfoModel = downLoadInfoModels.get(0);
                            }

                            createCountDownLatch();
                            ftpUtil = new FtpUtil(downLoadFTPModel.getServerAddress(), downLoadFTPModel.getServerAddressPort(), downLoadFTPModel.getLoginName(), downLoadFTPModel.getLoginPwd());
                            ftpUtil.downloadSingleFile(downLoadFTPModel.getUrl(), downLoadFTPModel.getLocalPath(),
                                    downLoadInfoModel != null ? downLoadInfoModel.getEnd_pos() : 0L, downLoadInfoModel != null ? downLoadInfoModel.getCompelete_size() : 0L, ftpProgressListener);
                            latch.await();//当你的计数器减为0之前，会在此处一直阻塞。
                        } catch (Exception exception) {
                            exception.printStackTrace();
                            latch.countDown();
                        }

                    } else {//未解析
                        LogUtils.d(TAG, "Bus未解析");
                        if (!AppApplication.iLocalUpdate) {
                            analysisBusFile();
                        } else {
                            downLoadFTPModel.setAnalysisStatus(1);
                            downLoadFTPModelDao.update(downLoadFTPModel);
                        }
                    }
                }else {
                    LogUtils.d(TAG, "有Bus要处理");
                    downLoadFTPModel = downLoadFTPModels.get(0);
                    reportInfoModel.setSerialNumber(downLoadFTPModel.getMsgSerialNumber());
                    LogUtils.d(TAG, "Bus Status:" + downLoadFTPModel.getStatus() + ",AnalysisStatus:" + downLoadFTPModel.getAnalysisStatus());
                    if (downLoadFTPModel.getStatus() == 0) {
                        LogUtils.d(TAG, "Bus未下载");
                        try {
                            List<DownLoadInfoModel> downLoadInfoModels = downLoadManage.getInfos(downLoadFTPModel.getServerAddress() + downLoadFTPModel.getServerAddressPort() + downLoadFTPModel.getUrl());
                            if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                                downLoadInfoModel = downLoadInfoModels.get(0);
                            }

                            createCountDownLatch();
                            ftpUtil = new FtpUtil(downLoadFTPModel.getServerAddress(), downLoadFTPModel.getServerAddressPort(), downLoadFTPModel.getLoginName(), downLoadFTPModel.getLoginPwd());
                            ftpUtil.downloadSingleFile(downLoadFTPModel.getUrl(), downLoadFTPModel.getLocalPath(),
                                    downLoadInfoModel != null ? downLoadInfoModel.getEnd_pos() : 0L, downLoadInfoModel != null ? downLoadInfoModel.getCompelete_size() : 0L, ftpProgressListener);
                            latch.await();//当你的计数器减为0之前，会在此处一直阻塞。
                        } catch (Exception exception) {
                            exception.printStackTrace();
                            latch.countDown();
                        }

                    } else {//未解析
                        LogUtils.d(TAG, "Bus未解析");
                        if (!AppApplication.iLocalUpdate) {
                            analysisBusFile();
                        } else {
                            reportInfoModel.setUpgradeStatus(9);
                            reportInfoModel.setUpgradeProgress(100);
                            SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                            downLoadFTPModel.setAnalysisStatus(1);
                            downLoadFTPModelDao.update(downLoadFTPModel);
                        }
                    }
                }
                return;
            }

            intent.putExtra("operation", 9);
            sendBroadcast(intent);
        }
    }

    private void analysisBusFile() {
        intent.putExtra("operation", 0);
        sendBroadcast(intent);
        if (FileUtils.analysisBusFile(downLoadFTPModel.getLocalPath())) {
            ConfigInfoModel configInfoModel = queryConfigInfoModel("IfConfigEffectiveImmediately");
            if (configInfoModel != null) {
                if (configInfoModel.getConfigValue().trim().equals("是")) {
                    effectiveImmediately();
                } else {
                    List<ConfigInfoModel> configInfoModels = queryArrayConfigInfo();
                    if (configInfoModels != null && configInfoModels.size() > 0) {
                        for (ConfigInfoModel configInfoModelTmp : configInfoModels) {
                            switch (configInfoModelTmp.getConfigItem().trim()) {
                                case "NetDispatchIP":
                                case "NetDispatchPort":
                                case "IfNetAdvert":
                                case "NetAdvertUser":
                                case "NetAdvertIP":
                                case "NetAdvertPort":
                                case "NetAdvertID":
                                    SPUtil.getInstance(AppApplication.getContext()).saveLanguage(configInfoModelTmp.getConfigValue());
                                    break;
                                case "LanguageSettings":
                                    if (!JavaUtils.isEmpty(configInfoModelTmp.getConfigValue())) {
                                        SPUtil.getInstance(AppApplication.getContext()).saveLanguage(configInfoModelTmp.getConfigValue());
                                    } else {
                                        SPUtil.getInstance(AppApplication.getContext()).saveLanguage("0");
                                    }
                                    break;
                            }
                        }
                        configInfoModels = null;
                    }
                    SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.ISCONFIGVALID, false);
                }
            } else {
                effectiveImmediately();
            }

            downLoadFTPModel.setAnalysisStatus(1);
            downLoadFTPModelDao.update(downLoadFTPModel);

            if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                reportInfoModel.setUpgradeStatus(9);
                reportInfoModel.setUpgradeProgress(100);
                SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
            }

            intent.putExtra("operation", 1);
            sendBroadcast(intent);
        } else {
            String downLoadPath = downLoadFTPModel.getServerAddress() + downLoadFTPModel.getServerAddressPort() + downLoadFTPModel.getUrl();
            String statistics = AppApplication.fileAnalyticStatistics.get(downLoadPath);
            if (statistics != null) {
                int intStatistics = Integer.parseInt(statistics) + 1;
                AppApplication.fileAnalyticStatistics.put(downLoadPath, String.valueOf(intStatistics));
                if (intStatistics > 2) {
                    downLoadFTPModel.setAnalysisStatus(2);
                    downLoadFTPModelDao.update(downLoadFTPModel);
                    if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                        reportInfoModel.setUpgradeStatus(5);
                        reportInfoModel.setUpgradeProgress(0);
                        SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                    }
                    intent.putExtra("operation", 7);
                    sendBroadcast(intent);
                }
            } else {
                AppApplication.fileAnalyticStatistics.put(downLoadPath, "1");
            }
        }
    }

    private ConfigInfoModel queryConfigInfoModel(String keyName) {
        ConfigInfoModelDao configInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getConfigInfoModelDao();
        ConfigInfoModel configInfoModel = configInfoModelDao.queryBuilder().where(ConfigInfoModelDao.Properties.ConfigItem.eq(keyName)).unique();
        return configInfoModel;
    }

    private void effectiveImmediately() {
        //读取配置表数据
        List<ConfigInfoModel> configInfoModels = queryArrayConfigInfo();
        if (configInfoModels != null && configInfoModels.size() > 0) {
            for (ConfigInfoModel configInfoModelTmp : configInfoModels) {
                if (!configInfoModelTmp.getConfigItem().trim().equals("LanguageSettings")) {
                    SPUserInfoUtils.put(AppApplication.getContext(), configInfoModelTmp.getConfigItem(), configInfoModelTmp.getConfigValue());
                } else {
                    if (!JavaUtils.isEmpty(configInfoModelTmp.getConfigValue())) {
                        SPUtil.getInstance(AppApplication.getContext()).saveLanguage(configInfoModelTmp.getConfigValue());
                    } else {
                        SPUtil.getInstance(AppApplication.getContext()).saveLanguage("0");
                    }
                }
            }
            configInfoModels = null;
        }
        queryArraySelectLineInfo();
        SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.ISCONFIGVALID, true);
    }

    private List<ConfigInfoModel> queryArrayConfigInfo() {
        ConfigInfoModelDao configInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getConfigInfoModelDao();
        List<ConfigInfoModel> configInfoModels = configInfoModelDao.loadAll();
        return configInfoModels;
    }

    /**
     * 查询公交信息，初始化全局数据
     */
    private void queryArraySelectLineInfo() {
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
        BusLineInfoModel busLineInfoModel = busLineInfoModelDao.queryBuilder().where(BusLineInfoModelDao.Properties.ISelect.in(1)).unique();
        if (busLineInfoModel != null) {
            SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.BUSLINENAME, busLineInfoModel.getLineName());
            SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.BUSDIRECTIONNAME, busLineInfoModel.getLineName() + "S");
            SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.LINEATTRIBUTE, busLineInfoModel.getAttribute());
        }
    }

    private void createCountDownLatch() {
        if (latch != null && latch.getCount() > 0) {
            latch.countDown();
        }
        latch = new CountDownLatch(1);
    }

    private long noticeTime = 0l;
    private FtpUtil.FtpProgressListener ftpProgressListener = new FtpUtil.FtpProgressListener() {
        @Override
        public void onFtpProgress(int currentStatus, long process, long fileSize, long compeleteSize, File targetFile) {
            reportInfoModel.setSerialNumber(downLoadFTPModel.getMsgSerialNumber());
            switch (currentStatus) {
                case Constants.FTP_CONNECT_SUCCESS:
                    LogUtils.d(TAG, "下载连接成功");
                    reportInfoModel.setUpgradeStatus(1);
                    reportInfoModel.setUpgradeProgress(0);
                    if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                        SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                    }
                    if (downLoadFTPModel.getType() == 2) {
                        intent.putExtra("operation", 4);
                        sendBroadcast(intent);
                    }else {
                        intent.putExtra("operation", 10);
                        sendBroadcast(intent);
                    }
                    break;
                case Constants.FTP_CONNECT_FAIL:
                    connectFailAnalysis();
                    latch.countDown();
                    break;
                case Constants.FTP_DISCONNECT_SUCCESS:
                    latch.countDown();
                    break;
                case Constants.FTP_FILE_NOTEXISTS:
                    LogUtils.d(TAG, "下载文件不存在");
                    if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                        reportInfoModel.setUpgradeStatus(3);
                        reportInfoModel.setUpgradeProgress(0);
                        SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                    }
                    downLoadFTPModel.setStatus(2);
                    downLoadFTPModelDao.update(downLoadFTPModel);
                    intent.putExtra("operation", 3);
                    sendBroadcast(intent);
                    latch.countDown();
                    break;
                case Constants.FTP_DOWN_LOADING:
                    if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                        long lNoticeTime = System.currentTimeMillis() - noticeTime;
                        if (lNoticeTime >= 5000) {
                            noticeTime = System.currentTimeMillis();
                            reportInfoModel.setUpgradeStatus(8);
                            reportInfoModel.setUpgradeProgress((int) process);
                            SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                        }
                    }
                    if (downLoadInfoModel != null) {
                        downLoadInfoModel.setCompelete_size(compeleteSize);
                        downLoadManage.updataInfos(downLoadInfoModel);
                    }

                    if (downLoadFTPModel.getType() == 2) {
                        intent.putExtra("operation", 12);
                        intent.putExtra("operationmsg", (int) process);
                    } else {
                        intent.putExtra("operation", 13);
                        intent.putExtra("operationmsg", (int) process);
                    }
                    sendBroadcast(intent);
                    break;
                case Constants.FTP_DOWN_SUCCESS:
                    if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                        reportInfoModel.setUpgradeStatus(8);
                        reportInfoModel.setUpgradeProgress(100);
                        SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                    }

                    if (downLoadFTPModel.getType() == 2) {
                        downLoadFTPModel.setAnalysisStatus(1);
                        downLoadFTPModel.setStatus(1);
                        downLoadFTPModelDao.update(downLoadFTPModel);
                        intent.putExtra("operation", 2);
                        sendBroadcast(intent);
                        if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                            reportInfoModel.setUpgradeStatus(9);
                            reportInfoModel.setUpgradeProgress(100);
                            SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                        }
                        if (!AppApplication.iLocalUpdateApp) {
                            SilentInstall silentInstall = new SilentInstall();
                            if (new File(downLoadFTPModel.getLocalPath()).exists()) {
                                silentInstall.installSilent(downLoadFTPModel.getLocalPath());
                            }
                        }
                    } else {
                        downLoadFTPModel.setStatus(1);
                        downLoadFTPModelDao.update(downLoadFTPModel);
                        intent.putExtra("operation", 11);
                        sendBroadcast(intent);
                    }
                    latch.countDown();
                    break;
                case Constants.FTP_DOWN_FAIL:
//                    reportInfoModel.setUpgradeStatus(4);
//                    reportInfoModel.setUpgradeProgress(0);
//                    SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                    latch.countDown();
                    break;
                case Constants.FTP_DOWN_INIT:
                    initDownLoadInfo(fileSize);
                    break;
            }
        }
    };

    private void connectFailAnalysis() {
        if (downLoadFTPModel.getType() == 2) {
            if (apkReconnection >= 4) {
                apkReconnection = 0;
                downLoadFTPModel.setStatus(2);
                downLoadFTPModelDao.update(downLoadFTPModel);

                if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                    reportInfoModel.setUpgradeStatus(4);
                    reportInfoModel.setUpgradeProgress(0);
                    SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                }

                intent.putExtra("operation", 3);
                sendBroadcast(intent);
            } else {
                if (apkReconnection == 0) {
                    if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                        reportInfoModel.setUpgradeStatus(2);
                        reportInfoModel.setUpgradeProgress(0);
                        SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                    }
                }
                apkReconnection++;
            }
        } else {
            if (busReconnection >= 4) {
                busReconnection = 0;
                downLoadFTPModel.setStatus(2);
                downLoadFTPModelDao.update(downLoadFTPModel);

                if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                    reportInfoModel.setUpgradeStatus(4);
                    reportInfoModel.setUpgradeProgress(0);
                    SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                }
                intent.putExtra("operation", 11);
                sendBroadcast(intent);
            } else {
                if (busReconnection == 0) {
                    if (JavaUtils.isEmpty(downLoadFTPModel.getPlatform()) || !downLoadFTPModel.getPlatform().toLowerCase().equals("al808")) {
                        reportInfoModel.setUpgradeStatus(2);
                        reportInfoModel.setUpgradeProgress(0);
                        SocketManage.getInstance().sendReq(Generate808ReqPackage.generateUpgradeNotification(reportInfoModel));
                    }
                }
                busReconnection++;
            }
        }
    }

    private void initDownLoadInfo(long fileSize) {
        if (downLoadInfoModel != null) {
            downLoadInfoModel.setStart_pos(0l);
            downLoadInfoModel.setCompelete_size(0l);
            downLoadInfoModel.setEnd_pos(fileSize);
            downLoadManage.updataInfos(downLoadInfoModel);
        } else {
            DownLoadInfoModel downLoadInfoModelTmp = new DownLoadInfoModel();
            downLoadInfoModelTmp.setThread_id(1);
            downLoadInfoModelTmp.setStart_pos(0l);
            downLoadInfoModelTmp.setEnd_pos(fileSize);
            downLoadInfoModelTmp.setCompelete_size(0l);
            downLoadInfoModelTmp.setUrl(downLoadFTPModel.getServerAddress() + downLoadFTPModel.getServerAddressPort() + downLoadFTPModel.getUrl());
            String timeMillis = String.valueOf(System.currentTimeMillis());
            downLoadInfoModelTmp.setFile_createtime(timeMillis);
            downLoadManage.saveInfo(downLoadInfoModelTmp);
            List<DownLoadInfoModel> downLoadInfoModels = downLoadManage.getInfos(downLoadInfoModelTmp.getUrl());
            if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                downLoadInfoModel = downLoadInfoModels.get(0);
            }
        }
    }

    @Override
    public boolean onUnbind(Intent intent) {
        // TODO Auto-generated method stub
        if (ftpUtil != null) {
            ftpUtil.isFtpClose = true;
            ftpUtil = null;
        }
        if (latch != null) {
            while (latch.getCount() > 0) {
                latch.countDown();
            }
            latch = null;
        }
        if (executorService != null) {
            executorService.shutdown();
            executorService = null;
        }
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        if (ftpUtil != null) {
            ftpUtil.isFtpClose = true;
            ftpUtil = null;
        }
        if (latch != null) {
            while (latch.getCount() > 0) {
                latch.countDown();
            }
            latch = null;
        }
        if (executorService != null) {
            executorService.shutdown();
            executorService = null;
        }
    }


}
