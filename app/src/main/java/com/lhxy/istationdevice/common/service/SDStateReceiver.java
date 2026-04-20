package com.lhxy.istationdevice.common.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.lhxy.istationdevice.common.Constants;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.FileFilter;
import com.lhxy.istationdevice.common.utils.FileUtils;
import com.lhxy.istationdevice.common.utils.ZipUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;

import java.io.File;


/**
 * --
 * Created by 李凯 on 2018/8/12.
 */

public class SDStateReceiver extends BroadcastReceiver {

    private FileFilter fileFilter;

    private SDResourcesUIListenner sdResourcesUIListenner;

    @Override
    public void onReceive(Context context, Intent intent) {
        LogUtils.d(this, "onReceive Start");
        String[] paths = AndroidUtils.getPrimaryStoragePath();
        LogUtils.d(this, "onReceive paths size:" + paths.length);
        String fromFile = AndroidUtils.checkSD(paths,"","SourceFile.zip",false);
        LogUtils.d(this, "onReceive fromFile:" + fromFile);
        if (fromFile != null && !fromFile.trim().equals("")) {
            AnalysisResourcesThread resourcesThread = new AnalysisResourcesThread(fromFile);
            resourcesThread.start();
        }
    }

    public void setOnSDResourcesUIListenner(SDResourcesUIListenner sdResourcesUIListenner) {
        this.sdResourcesUIListenner = sdResourcesUIListenner;
    }

    private class AnalysisResourcesThread extends Thread {

        private String resFilePath = "";

        public AnalysisResourcesThread(String resFilePath) {
            this.resFilePath = resFilePath;
        }

        public void run() {
            LogUtils.d(this, "AnalysisResourcesThread Start");
            sdResourcesUIListenner.startUpdateUI();
            analysisSDDate(resFilePath);
            sdResourcesUIListenner.endUpdateUI();
            LogUtils.d(this, "AnalysisResourcesThread end");
        }
    }

    private boolean analysisSDDate(String fromFile) {
        LogUtils.d(this, "analysisSDDate Start");
        if (fromFile != null) {
            File file = new File(fromFile);
            if (file.exists()) {
                int index = fromFile.lastIndexOf("/");
                int index1 = fromFile.lastIndexOf(".");
                String fileName = fromFile.substring(index + 1, index1);
                String toPath = Constants.SD_ROOT + Constants.TMP_LOCAL_RES_PATH + File.separator + fileName + ".zip";
                String tmpPath = Constants.SD_ROOT
                        + Constants.TMP_LOCAL_RES_PATH;
                FileUtils.delAllFile(tmpPath);
                boolean isCopy = FileUtils.copySDToSD(fromFile, toPath);//复制文件

                if (isCopy) {
                    try {
                        String zipFile = Constants.SD_ROOT + Constants.BUS_RES_PATH;
                        FileUtils.delAllFile(zipFile);
                        ZipUtils.unManage(toPath, zipFile);

                        File fBus = new File(zipFile + "/SourceFile/Bus");
                        if (fBus.exists()) {
                            for (File fBusTmp : fBus.listFiles()) {

//                                File fileExcelS = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "S.csv");
//                                if (fileExcelS.exists()) {
//                                    FileUtils.readBusLineCsv(fileExcelS.getPath(),1, fBusTmp.getName(), fBusTmp.getPath());
//                                }
//
//                                File fileExcelX = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "X.csv");
//
//                                if (fileExcelX.exists()) {
//                                    FileUtils.readBusLineCsv(fileExcelX.getPath(),2, fBusTmp.getName(), fBusTmp.getPath());
//                                }
                            }

                        }

                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    } finally{
                        return true;
                    }
                }

            }
        }
        LogUtils.d(this, "analysisSDDate End");
        return false;
    }




}
