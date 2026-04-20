package com.lhxy.istationdevice.mvp.file;


import android.database.Cursor;
import android.content.res.AssetManager;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.Constants;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.FileUtils;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.SilentInstall;
import com.lhxy.istationdevice.common.utils.ZipUtils;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.common.utils.language.SPUtil;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModelDao;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModel;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModelDao;
import com.lhxy.istationdevice.mvp.BasePresenter;
import com.lhxy.istationdevice.mvp.busset.LineNameModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import io.reactivex.Observable;
import io.reactivex.ObservableEmitter;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

public class FilePresenter extends BasePresenter<FileView> {
    private static final String BUNDLED_RESOURCE_ASSET_PATH = "station-resources/SourceFile.zip";

    public FilePresenter(FileView view) {
        attachView(view);
    }


    public void fileImport() {
        AppApplication.iLocalUpdate = true;
        mvpView.get().showLoading(AppApplication.getContext().getResources().getString(R.string.file_import_load_tip));
        Observable
                .create(new ObservableOnSubscribe<String>() {
                    @Override
                    public void subscribe(ObservableEmitter<String> e) throws Exception {
                        e.onNext(fileImportExport(1));
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<String>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(String s) {
                        AppApplication.iLocalUpdate = false;
                        if (isViewAttached()) {
                            mvpView.get().hideLoading();
                            if (s.equals("0")) {
                                mvpView.get().getDataSuccess(1, 0, AppApplication.getContext().getResources().getString(R.string.file_import_complete_suss));
                            } else if (s.equals("1")) {
                                mvpView.get().getDataSuccess(1, 1, AppApplication.getContext().getResources().getString(R.string.file_import_complete_fail));
                            } else {
                                mvpView.get().getDataSuccess(1, 1, AppApplication.getContext().getResources().getString(R.string.file_import_complete_fail1));
                            }
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        AppApplication.iLocalUpdate = false;
                        if (isViewAttached()) {
                            mvpView.get().hideLoading();
                            mvpView.get().getDataSuccess(1, 1, e.getMessage());
                        }
                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }

    public void fileExportLog() {
        mvpView.get().showLoading(AppApplication.getContext().getResources().getString(R.string.file_export_log_load_tip));
        Observable.create(new ObservableOnSubscribe<String>() {
            @Override
            public void subscribe(ObservableEmitter<String> e) throws Exception {
                e.onNext(fileImportExport(3));
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<String>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(String s) {
                        if (isViewAttached()) {
                            mvpView.get().hideLoading();
                            if (s.equals("0")) {
                                mvpView.get().getDataSuccess(2, 0, AppApplication.getContext().getResources().getString(R.string.file_export_log_complete_suss));
                            } else if (s.equals("1")) {
                                mvpView.get().getDataSuccess(2, 1, AppApplication.getContext().getResources().getString(R.string.file_export_log_complete_fail));
                            } else if (s.equals("2")) {
                                mvpView.get().getDataSuccess(2, 1, AppApplication.getContext().getResources().getString(R.string.file_export_log_complete_fail1));
                            } else {
                                mvpView.get().getDataSuccess(2, 1, AppApplication.getContext().getResources().getString(R.string.file_export_complete_fail1));
                            }
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        if (isViewAttached()) {
                            mvpView.get().hideLoading();
                            mvpView.get().getDataSuccess(2, 1, e.getMessage());
                        }
                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }

    public void fileExport() {
        AppApplication.iLocalUpdate = true;
        mvpView.get().showLoading(AppApplication.getContext().getResources().getString(R.string.file_export_load_tip));
        Observable.create(new ObservableOnSubscribe<String>() {
            @Override
            public void subscribe(ObservableEmitter<String> e) throws Exception {
                e.onNext(fileImportExport(2));
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<String>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(String s) {
                        AppApplication.iLocalUpdate = false;
                        if (isViewAttached()) {
                            mvpView.get().hideLoading();
                            if (s.equals("0")) {
                                mvpView.get().getDataSuccess(2, 0, AppApplication.getContext().getResources().getString(R.string.file_export_complete_suss));
                            } else if (s.equals("1")) {
                                mvpView.get().getDataSuccess(2, 1, AppApplication.getContext().getResources().getString(R.string.file_export_complete_fail));
                            } else {
                                mvpView.get().getDataSuccess(2, 1, AppApplication.getContext().getResources().getString(R.string.file_export_complete_fail1));
                            }

                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        AppApplication.iLocalUpdate = false;
                        if (isViewAttached()) {
                            mvpView.get().hideLoading();
                            mvpView.get().getDataSuccess(2, 1, e.getMessage());
                        }
                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }

    public String readApk() {
        String[] paths = AndroidUtils.getPrimaryStoragePath();
        String fromFile = AndroidUtils.checkSD(paths, "/BusRes/ApkRes", "K80.apk", true);
        if (fromFile != null && !fromFile.trim().equals("")) {
            return fromFile.substring(fromFile.lastIndexOf("/") + 1);
        }
        return "";
    }

    /**
     * 检查TF卡是否有/BusRes/Log目录
     *
     * @return
     */
    public boolean checkTFLogCatalogue() {
        String[] paths = AndroidUtils.getPrimaryStoragePath();
        String fromFile = AndroidUtils.checkSD(paths, "/BusRes", "Log", false);
        if (fromFile != null && !fromFile.trim().equals("")) {
            return true;
        }
        return false;
    }

    public void apkUpgrade() {
        AppApplication.iLocalUpdateApp = true;
        mvpView.get().showLoading(AppApplication.getContext().getResources().getString(R.string.file_upgrade_load_tip));
        Observable.create(new ObservableOnSubscribe<Integer>() {
            @Override
            public void subscribe(ObservableEmitter<Integer> e) throws Exception {
                e.onNext(handleApkUpgrade());
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<Integer>() {
                    @Override
                    public void onSubscribe(Disposable d) {
                    }

                    @Override
                    public void onNext(Integer s) {
                        AppApplication.iLocalUpdateApp = false;
                        if (isViewAttached()) {
                            mvpView.get().hideLoading();
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        AppApplication.iLocalUpdateApp = false;
                        if (isViewAttached()) {
                            mvpView.get().hideLoading();
                            mvpView.get().getDataSuccess(3, 1, e.getMessage());
                        }
                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }

    private int handleApkUpgrade() {
        String[] paths = AndroidUtils.getPrimaryStoragePath();
        String fromFile = AndroidUtils.checkSD(paths, "/BusRes/ApkRes", "K80.apk", true);
        if (fromFile != null && !fromFile.trim().equals("")) {
            SilentInstall silentInstall = new SilentInstall();
            if (new File(fromFile).exists()) {
                return silentInstall.installSilent(fromFile);
            }
        }
        return 2;
    }

    private String fileImportExport(int operation) {
        LogUtils.d(this, "fileImportExport StartNew operation:" + operation);
        String[] paths = AndroidUtils.getPrimaryStoragePath();
        if (operation == 1) {
            String fromFile = AndroidUtils.checkSD(paths, "/BusRes/BusImport", "SourceFile.zip", false);
            if (fromFile == null || fromFile.trim().equals("")) {
                fromFile = AndroidUtils.checkSD(paths, "/BusRes/BusImport", "SourceFile.rar", false);
            }
            if (fromFile == null || fromFile.trim().equals("")) {
                fromFile = extractBundledStationResource();
            }

            if (fromFile != null && !fromFile.trim().equals("")) {
                if (ImportAnalysisSDDate(fromFile, Constants.SD_ROOT + Constants.TMP_LOCAL_RES_PATH)) {
//                    queryLineName();
                    queryArraySelectLineInfo();
                    return "0";
                } else {
                    return "1";
                }
            } else {
                return "2";
            }
        } else if (operation == 3) {
            String toPath = AndroidUtils.checkSD(paths, "/BusRes", "Log", false);
            if (toPath != null && !toPath.trim().equals("")) {
                FileUtils.delAllFile(toPath);
                String fromFile = Constants.SD_ROOT + Constants.LOG_RES_PATH + "/info.log";
                if (new File(fromFile).exists()) {
                    toPath += "/info.log";
                    boolean isCopy = FileUtils.copySDToSD(fromFile, toPath);//复制文件
                    if (isCopy) {
                        new File(fromFile).delete();
                        return "0";
                    }
                    return "1";//导出日志失败
                }
                return "2";//没有可导出的日志
            }
            return "3";//没有检查到可导出U盘！
        } else {
            String fromFile = AndroidUtils.checkSD(paths, "", "BusRes", false);

            if (fromFile != null && !fromFile.trim().equals("")) {
                LogUtils.d(this, "fromFile2:" + fromFile);
                List<LineNameModel> lineNameModels = queryArrayLineName();

                LogUtils.d(this, "lineNameModels:" + lineNameModels.size());

                List<BusLineInfoModel> busLineInfoModels = queryArrayLineInfo();
                String fileFormat = "csv";
                if (busLineInfoModels != null && busLineInfoModels.size() > 0) {
                    fileFormat = busLineInfoModels.get(0).getFileFormat();
                    if (fileFormat != null && !fileFormat.trim().equals("") && fileFormat.trim().equals("xls")) {
                        File fileBus = new File(busLineInfoModels.get(0).getFilePath() + "/lineInfo.xls");
                        if (fileBus.exists()) {
                            FileUtils.deleteByPath(fileBus.getPath());
                        }
                        FileUtils.writeLineInfoXls(busLineInfoModels, fileBus);
                    } else {
                        File fileBus = new File(busLineInfoModels.get(0).getFilePath() + "/lineInfo.csv");
                        if (fileBus.exists()) {
                            FileUtils.deleteByPath(fileBus.getPath());
                        }
                        FileUtils.writeLineInfoCsv(busLineInfoModels, fileBus);
                    }
                    busLineInfoModels.clear();
                    busLineInfoModels = null;
                }

                List<ConfigInfoModel> configInfoModels = queryArrayConfigInfo();
                if (configInfoModels != null && configInfoModels.size() > 0) {
                    if (fileFormat != null && !fileFormat.trim().equals("") && fileFormat.trim().equals("xls")) {
                        File fileBus = new File(configInfoModels.get(0).getFilePath() + "/config.xls");
                        if (fileBus.exists()) {
                            FileUtils.deleteByPath(fileBus.getPath());
                        }
                        FileUtils.writeConfigInfoXls(configInfoModels, fileBus);
                    } else {
                        File fileBus = new File(configInfoModels.get(0).getFilePath() + "/config.csv");
                        if (fileBus.exists()) {
                            FileUtils.deleteByPath(fileBus.getPath());
                        }
                        FileUtils.writeConfigInfoCsv(configInfoModels, fileBus);
                    }
                    configInfoModels.clear();
                    configInfoModels = null;
                }

                if ((lineNameModels != null) && lineNameModels.size() > 0) {
                    for (LineNameModel lineNameModel : lineNameModels) {

                        LogUtils.d(this, "getBusName:" + lineNameModel.getBusName());
                        List<BusLineModel> lineModels = queryArrayBusLineName(lineNameModel.getBusName());
                        LogUtils.d(this, "lineModels:" + lineModels.size());
                        if ((lineModels != null) && lineModels.size() > 0) {

                            if (fileFormat != null && !fileFormat.trim().equals("") && fileFormat.trim().equals("xls")) {
                                File fileBus = new File(lineModels.get(0).getBusFilePath() + "/" + lineModels.get(0).getDirectionName() + ".xls");
                                if (fileBus.exists()) {
                                    FileUtils.deleteByPath(fileBus.getPath());
                                }
                                FileUtils.writeBusLineXls(lineModels, fileBus);
                            } else {
                                File fileBus = new File(lineModels.get(0).getBusFilePath() + "/" + lineModels.get(0).getDirectionName() + ".csv");
                                if (fileBus.exists()) {
                                    FileUtils.deleteByPath(fileBus.getPath());
                                }
                                FileUtils.writeBusLineCsv(lineModels, fileBus);
                            }
                            lineModels.clear();
                            lineModels = null;
                        }

                        List<BusLineFriendRemindModel> busLineFriendRemindModels = queryArrayBusLineFR(lineNameModel.getBusName());
                        if (busLineFriendRemindModels != null && busLineFriendRemindModels.size() > 0) {

                            if (fileFormat != null && !fileFormat.trim().equals("") && fileFormat.trim().equals("xls")) {
                                File fileBus = new File(busLineFriendRemindModels.get(0).getFilePath() + "/" + busLineFriendRemindModels.get(0).getDirectionName() + "Remind.xls");
                                if (fileBus.exists()) {
                                    FileUtils.deleteByPath(fileBus.getPath());
                                }
                                FileUtils.writeBusLineFRXls(busLineFriendRemindModels, fileBus);
                            } else {
                                File fileBus = new File(busLineFriendRemindModels.get(0).getFilePath() + "/" + busLineFriendRemindModels.get(0).getDirectionName() + "Remind.csv");
                                if (fileBus.exists()) {
                                    FileUtils.deleteByPath(fileBus.getPath());
                                }
                                FileUtils.writeBusLineFRCsv(busLineFriendRemindModels, fileBus);
                            }
                            busLineFriendRemindModels.clear();
                            busLineFriendRemindModels = null;

                        }
                    }
                    lineNameModels.clear();
                    lineNameModels = null;
                }

                //压缩到此处
                String path = fromFile + "/BusExport/";

                //创建文件夹
                File filePath = new File(path);
                if (!filePath.exists())
                    filePath.mkdirs();

                path += "SourceFile.zip";
                if (new File(path).exists())
                    FileUtils.deleteByPath(path);

                try {
                    ZipUtils.ZipFolder(Constants.SD_ROOT + Constants.BUS_RES_SFile_PATH, path);
                } catch (Exception e) {
                    e.printStackTrace();
                    return "1";
                }

                try {
                    Thread.sleep(8000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                return "0";
            } else {
                return "2";
            }
        }
    }

    private List<LineNameModel> queryArrayLineName() {
        List<LineNameModel> result = new ArrayList<LineNameModel>();
        Cursor c = GreenDaoUtils.getSingleTon().getmDaoSession().getDatabase().rawQuery("SELECT " + BusLineModelDao.Properties.DirectionName.columnName + " FROM " + BusLineModelDao.TABLENAME + " GROUP BY " + BusLineModelDao.Properties.DirectionName.columnName, null);
        try {
            if (c.moveToFirst()) {
                do {
                    LineNameModel lineNameModel = new LineNameModel();
                    lineNameModel.setBusName(c.getString(0));
                    result.add(lineNameModel);
                    lineNameModel = null;
                } while (c.moveToNext());
            }
        } finally {
            c.close();
        }
        return result;
    }

    private List<BusLineInfoModel> queryArrayLineInfo() {
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
        List<BusLineInfoModel> lineInfoModels = busLineInfoModelDao.loadAll();
        return lineInfoModels;
    }

    private List<BusLineModel> queryArrayBusLineName(String busDirectionName) {
        BusLineModelDao busLineModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineModelDao();
        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.DirectionName.eq(busDirectionName)).orderAsc(BusLineModelDao.Properties.BusNo).list();
        return lineModels;
    }

    private List<BusLineFriendRemindModel> queryArrayBusLineFR(String busDirectionName) {
        BusLineFriendRemindModelDao busLineFriendRemindModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineFriendRemindModelDao();
        List<BusLineFriendRemindModel> busLineFriendRemindModels = busLineFriendRemindModelDao.queryBuilder().where(BusLineFriendRemindModelDao.Properties.DirectionName.eq(busDirectionName)).orderAsc(BusLineFriendRemindModelDao.Properties.FrNo).list();
        return busLineFriendRemindModels;
    }

    private boolean ImportAnalysisSDDate(String fromFile, String tmpFromFile) {
        LogUtils.d(this, "analysisSDDate Start fromFile:" + fromFile + ",tmpFromFile:" + tmpFromFile);
        if (fromFile != null) {
            File file = new File(fromFile);
            if (file.exists()) {
                int index = fromFile.lastIndexOf("/");
                String fileName = fromFile.substring(index);
                String toPath = tmpFromFile + fileName;
                FileUtils.delAllFile(tmpFromFile);
                boolean isCopy = FileUtils.copySDToSD(fromFile, toPath);//复制文件
                if (isCopy) {
                    if (FileUtils.analysisBusFile(toPath)) {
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
                        }
                        configInfoModels = null;
                        return true;
                    }
                    return false;
                }
            }
        }
        LogUtils.d(this, "analysisSDDate End");
        return false;
    }

    private String extractBundledStationResource() {
        AssetManager assetManager = AppApplication.getContext().getAssets();
        if (assetManager == null) {
            return null;
        }
        File bundledDir = new File(AppApplication.getContext().getCacheDir(), "bundled-station-resources");
        if (!bundledDir.exists() && !bundledDir.mkdirs()) {
            return null;
        }
        File bundledZip = new File(bundledDir, "SourceFile.zip");
        try (InputStream inputStream = assetManager.open(BUNDLED_RESOURCE_ASSET_PATH);
             FileOutputStream outputStream = new FileOutputStream(bundledZip, false)) {
            byte[] buffer = new byte[4096];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.flush();
            return bundledZip.getAbsolutePath();
        } catch (Exception e) {
            LogUtils.e(this, "extractBundledStationResource fail:" + e.getMessage());
            return null;
        }
    }

    private void queryLineName() {
        List<LineNameModel> result = new ArrayList<LineNameModel>();
        String lineName = "";
        Cursor c = GreenDaoUtils.getSingleTon().getmDaoSession().getDatabase().rawQuery("SELECT " + BusLineModelDao.Properties.BusLineName.columnName + " FROM " + BusLineModelDao.TABLENAME + " GROUP BY " + BusLineModelDao.Properties.BusLineName.columnName, null);
        try {
            if (c.moveToFirst()) {
                lineName = c.getString(0);
                if (lineName != null && !lineName.equals("")) {
                    SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.BUSLINENAME, lineName);
                    SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.BUSDIRECTIONNAME, lineName + "S");
                    SPUserInfoUtils.put(AppApplication.getInstance(), SPUserInfoUtils.ISSWITCHBUSLINE, true);
                }
            }
        } finally {
            c.close();
        }
    }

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

}
