package com.lhxy.istationdevice.common.service.download;


import android.util.Log;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.FileUtils;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.SilentInstall;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.common.utils.language.SPUtil;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.BusMediaModel;
import com.lhxy.istationdevice.greendao.gen.BusMediaModelDao;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModel;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.DownLoadInfoModel;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 多线程的断点下载程序，根据输入的url和指定线程数，来完成断点续传功能。
 */
public class MultiTheradDownLoad {

    private String downLoadPath = null;
    private String localFilePath = null;
    private int threadNum = 0;
    private CountDownLatch latch = null;//设置一个计数器，代码内主要用来完成对缓存文件的删除
    private long fileLength = 0l;
    private DownLoadManage downLoadManage;
    private URL url = null;
    private long busMediaId;
    private DownLoadCallback downLoadCallback;
    private String localFilePrefixPath = null;

    /**
     * 多线程的断点下载构造器
     *
     * @param downLoadPath        下载Url
     * @param latch               同步工具类
     * @param threadNum           分多少个线程下载
     * @param busMediaId          BusMediaModel表的ID
     * @param downLoadCallback    回调
     * @param localFilePrefixPath 保存在本地的前缀路径
     */
    public MultiTheradDownLoad(String downLoadPath, CountDownLatch latch, int threadNum, long busMediaId, DownLoadCallback downLoadCallback, String localFilePrefixPath) {
        this.downLoadPath = downLoadPath;
        this.threadNum = threadNum;
        this.downLoadManage = DownLoadManage.getInstance();
        this.latch = latch;
        this.busMediaId = busMediaId;
        this.downLoadCallback = downLoadCallback;
        this.localFilePrefixPath = localFilePrefixPath;
    }

    /**
     * 检查资源下载情况
     *
     * @param operation 操作类型 0:初始资源下载情况处理 1:下载公交资源完处理 2: 下载Apk资源完处理
     * @return
     */
    private List<DownLoadInfoModel> checkUpFile(int operation) {
        if (operation == 0) {
            File file = new File(localFilePath);
            if (file.exists()) {
                List<DownLoadInfoModel> downLoadInfoModels = downLoadManage.getInfos(downLoadPath);
                if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                    long compeleteSize = 0;
                    for (DownLoadInfoModel info : downLoadInfoModels) {
                        compeleteSize += info.getCompelete_size();
                    }

                    if (compeleteSize >= downLoadInfoModels.get((downLoadInfoModels.size() - 1)).getEnd_pos()) {
                        return null;
                    }
                    return downLoadInfoModels;
                } else {
                    return initDownLoadInfo();
                }
            } else {
                List<DownLoadInfoModel> downLoadInfoModels = downLoadManage.getInfos(downLoadPath);
                if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                    for (DownLoadInfoModel downLoadInfoModel : downLoadInfoModels) {
                        downLoadManage.deleInfos(downLoadInfoModel);
                    }
                }
                return initDownLoadInfo();
            }
        } else if (operation == 1) {
            List<DownLoadInfoModel> downLoadInfoModels = downLoadManage.getInfos(downLoadPath);
            if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                long compeleteSize = 0;
                for (DownLoadInfoModel info : downLoadInfoModels) {
                    compeleteSize += info.getCompelete_size();
                }

                if (compeleteSize >= downLoadInfoModels.get((downLoadInfoModels.size() - 1)).getEnd_pos()) {
                    if (!AppApplication.iLocalUpdate) {
                        downLoadCallback.onDownLoadComplete(0);
                        if (FileUtils.analysisBusFile(localFilePath)) {

                            //更新下载公交资源文件信息表
                            BusMediaModelDao busMediaModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusMediaModelDao();
                            BusMediaModel busMediaModel = busMediaModelDao.load(busMediaId);
                            if (busMediaModel != null) {
                                busMediaModel.setDownloadState(1);
                                busMediaModelDao.update(busMediaModel);
                            }

                            //读取配置表数据
                            List<ConfigInfoModel> configInfoModels = queryArrayConfigInfo();
                            if (configInfoModels != null && configInfoModels.size() > 0) {
                                for (ConfigInfoModel configInfoModel : configInfoModels) {
                                    if (!configInfoModel.getConfigItem().trim().equals("LanguageSettings")) {
                                        SPUserInfoUtils.put(AppApplication.getContext(), configInfoModel.getConfigItem(), configInfoModel.getConfigValue());
                                    } else {
                                        if (!JavaUtils.isEmpty(configInfoModel.getConfigValue())) {
                                            SPUtil.getInstance(AppApplication.getContext()).saveLanguage(configInfoModel.getConfigValue());
                                        } else {
                                            SPUtil.getInstance(AppApplication.getContext()).saveLanguage("0");
                                        }
                                    }
                                    configInfoModel = null;
                                }
                                configInfoModels = null;
                            }

                            queryArraySelectLineInfo();
                        }
                        downLoadCallback.onDownLoadComplete(1);
                    } else {
                        BusMediaModelDao busMediaModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusMediaModelDao();
                        BusMediaModel busMediaModel = busMediaModelDao.load(busMediaId);
                        if (busMediaModel != null) {
                            busMediaModel.setDownloadState(1);
                            busMediaModelDao.update(busMediaModel);
                        }
                    }
                }
            }
            return downLoadInfoModels;
        } else {
            List<DownLoadInfoModel> downLoadInfoModels = downLoadManage.getInfos(downLoadPath);
            if (downLoadInfoModels != null && downLoadInfoModels.size() > 0) {
                long compeleteSize = 0;
                for (DownLoadInfoModel info : downLoadInfoModels) {
                    compeleteSize += info.getCompelete_size();
                }

                if (compeleteSize >= downLoadInfoModels.get((downLoadInfoModels.size() - 1)).getEnd_pos()) {
                    downLoadCallback.onDownLoadComplete(3);
                    if (!AppApplication.iLocalUpdateApp) {
                        SilentInstall silentInstall = new SilentInstall();
                        if (new File(localFilePath).exists()) {
                            downLoadCallback.onDownLoadComplete(2);
                            silentInstall.installSilent(localFilePath);
                        }
                    }
                } else {
                    downLoadCallback.onDownLoadComplete(3);
                }
            } else {
                downLoadCallback.onDownLoadComplete(3);
            }
            return downLoadInfoModels;
        }

    }

    private List<DownLoadInfoModel> initDownLoadInfo() {
        long range = fileLength / threadNum;
        List<DownLoadInfoModel> insertDownLoadInfoModels = new ArrayList<>();
        String timeMillis = String.valueOf(System.currentTimeMillis());
        for (int i = 0; i < threadNum - 1; i++) {
            DownLoadInfoModel downLoadInfoModel = new DownLoadInfoModel();
            downLoadInfoModel.setThread_id(i);
            downLoadInfoModel.setStart_pos(i * range);
            downLoadInfoModel.setEnd_pos((i + 1) * range - 1);
            downLoadInfoModel.setCompelete_size(0l);
            downLoadInfoModel.setUrl(downLoadPath);
            downLoadInfoModel.setFile_createtime(timeMillis);
            insertDownLoadInfoModels.add(downLoadInfoModel);
            downLoadInfoModel = null;
        }

        DownLoadInfoModel downLoadInfoModel = new DownLoadInfoModel();
        downLoadInfoModel.setThread_id(threadNum - 1);
        downLoadInfoModel.setStart_pos((threadNum - 1) * range);
        downLoadInfoModel.setEnd_pos(fileLength);
        downLoadInfoModel.setCompelete_size(0l);
        downLoadInfoModel.setUrl(downLoadPath);
        downLoadInfoModel.setFile_createtime(timeMillis);
        insertDownLoadInfoModels.add(downLoadInfoModel);
        downLoadInfoModel = null;

        downLoadManage.saveInfos(insertDownLoadInfoModels);
        FileUtils.deleteByPath(localFilePath);
        initDownloadFile();
        return insertDownLoadInfoModels;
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
            SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.ISSWITCHBUSLINE, true);
            SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.LINEATTRIBUTE, busLineInfoModel.getAttribute());
        }
    }

    private List<ConfigInfoModel> queryArrayConfigInfo() {
        ConfigInfoModelDao configInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getConfigInfoModelDao();
        List<ConfigInfoModel> configInfoModels = configInfoModelDao.loadAll();
        return configInfoModels;
    }

    private void initDownloadFile() {
        try {
            if (!new File(localFilePrefixPath).exists()) {
                new File(localFilePrefixPath).mkdirs();
            }
            RandomAccessFile accessFile = new RandomAccessFile(new File(localFilePath), "rwd");
            accessFile.setLength(fileLength);
            accessFile.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*
     * 组织断点续传功能的方法
     */
    public void downloadPart() {
        //在请求url内获取文件资源的名称；此处没考虑文件名为空的情况，此种情况可能需使用UUID来生成一个唯一数来代表文件名。
        String filename = downLoadPath.substring(downLoadPath.lastIndexOf('/') + 1, downLoadPath
                .contains("?") ? downLoadPath.lastIndexOf('?') : downLoadPath.length());

        localFilePath = localFilePrefixPath + "/" + filename;

        try {
            String urlPath = URLEncoder.encode(downLoadPath, "UTF-8").replaceAll("\\+", "%20");
            urlPath = urlPath.replaceAll("%3A", ":").replaceAll("%2F", "/");
            url = new URL(urlPath);
            HttpURLConnection httpcon = (HttpURLConnection) url.openConnection();
            httpcon.setConnectTimeout(5000 * 4);
            httpcon.setRequestMethod("GET");
            fileLength = httpcon.getContentLength();//获取请求资源的总长度。
            httpcon.disconnect();

            List<DownLoadInfoModel> loadInfoModels = checkUpFile(0);
            if (loadInfoModels != null && loadInfoModels.size() > 0) {

                AppApplication.uploadDownloadReqBody.setUrl(downLoadPath);
                AppApplication.uploadDownloadReqBody.setFileName(new File(downLoadPath).getName());
                AppApplication.uploadDownloadReqBody.setFileSize(String.valueOf(fileLength));

                ExecutorService exec = Executors.newCachedThreadPool();
                for (DownLoadInfoModel downLoadInfoModel : loadInfoModels) {
                    if ((downLoadInfoModel.getStart_pos() + downLoadInfoModel.getCompelete_size()) < downLoadInfoModel.getEnd_pos()) {
                        exec.execute(new DownLoadThread(localFilePath, downLoadPath, latch, downLoadInfoModel, "1"));
                    } else {
                        latch.countDown();
                    }
                }
                latch.await();//当你的计数器减为0之前，会在此处一直阻塞。
                exec.shutdown();
            }

            checkUpFile(1);
            downLoadManage = null;
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /*
     * 组织断点续传功能的方法
     */
    public void downloadAPK() {
        //在请求url内获取文件资源的名称；此处没考虑文件名为空的情况，此种情况可能需使用UUID来生成一个唯一数来代表文件名。
        String filename = downLoadPath.substring(downLoadPath.lastIndexOf('/') + 1, downLoadPath
                .contains("?") ? downLoadPath.lastIndexOf('?') : downLoadPath.length());

        localFilePath = localFilePrefixPath + "/" + filename;

        try {
            String urlPath = URLEncoder.encode(downLoadPath, "UTF-8").replaceAll("\\+", "%20");
            urlPath = urlPath.replaceAll("%3A", ":").replaceAll("%2F", "/");

            Log.d("UpAppService", "localFilePath:" + localFilePath);
            Log.d("UpAppService", "urlPath:" + urlPath);

            url = new URL(urlPath);
            HttpURLConnection httpcon = (HttpURLConnection) url.openConnection();
            httpcon.setConnectTimeout(5000 * 4);
            httpcon.setRequestMethod("GET");
            fileLength = httpcon.getContentLength();//获取请求资源的总长度。
            httpcon.disconnect();

            List<DownLoadInfoModel> loadInfoModels = checkUpFile(0);
            if (loadInfoModels != null && loadInfoModels.size() > 0) {

                ExecutorService exec = Executors.newCachedThreadPool();
                for (DownLoadInfoModel downLoadInfoModel : loadInfoModels) {
                    Log.d("UpAppService", "Compelete:" + downLoadInfoModel.getCompelete_size() + ",End:" + downLoadInfoModel.getEnd_pos());
                    exec.execute(new DownLoadThread(localFilePath, downLoadPath, latch, downLoadInfoModel, "2"));
                }
                latch.await();//当你的计数器减为0之前，会在此处一直阻塞。
                exec.shutdown();
            }

            checkUpFile(2);
            downLoadManage = null;
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
