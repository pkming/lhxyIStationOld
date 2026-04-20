package com.lhxy.istationdevice.mvp.main;


import android.database.Cursor;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModelDao;
import com.lhxy.istationdevice.mvp.BasePresenter;
import com.lhxy.istationdevice.mvp.busset.LineNameModel;
import com.lhxy.istationdevice.retrofit.ApiManager;
import com.lhxy.istationdevice.retrofit.MySubscriber;
import com.lhxy.istationdevice.retrofit.exception.ApiException;
import com.lhxy.istationdevice.retrofit.request.AuthorizReqBody;
import com.lhxy.istationdevice.retrofit.request.RegisterReqBody;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

public class MainPresenter extends BasePresenter<MainView> {

    public MainPresenter(MainView view) {
        attachView(view);
    }


    public void test(Map<String, Object> map) {
        final CompositeDisposable compositeDisposable = new CompositeDisposable();
        addSubscription(null, new MySubscriber() {
            @Override
            public void onError(ApiException ex) {
                mvpView.get().getDataFail(ex.getDisplayMessage());
            }

            @Override
            public void onSubscribe(Disposable d) {
                compositeDisposable.add(d);
            }

            @Override
            public void onNext(Object o) {
            }

            @Override
            public void onComplete() {

            }
        });
        compositeDisposable.dispose();
    }


    public void register(RegisterReqBody registerReqBody) {
        mvpView.get().showLoading("Loading...");
        addSubscription(ApiManager.apiManager.register(registerReqBody), new MySubscriber() {
            @Override
            public void onError(ApiException ex) {
                if (isViewAttached()) {
                    mvpView.get().hideLoading();
                    mvpView.get().authorizationResult(ex.getCode(), ex.getDisplayMessage());
                }
            }

            @Override
            public void onSubscribe(Disposable d) {
                compositeDisposable.add(d);
            }

            @Override
            public void onNext(Object o) {
                authorization(registerReqBody.getMac());
            }

            @Override
            public void onComplete() {
            }
        });
    }

    public void authorization(String macAddress) {
        AuthorizReqBody authorizReqBody = new AuthorizReqBody();
        authorizReqBody.setAcitveStatus("2");
        addSubscription(ApiManager.apiManager.myInformation(macAddress, authorizReqBody), new MySubscriber() {
            @Override
            public void onError(ApiException ex) {
                if (isViewAttached()) {
                    mvpView.get().hideLoading();
                    mvpView.get().authorizationResult(ex.getCode(), ex.getDisplayMessage());
                }
            }

            @Override
            public void onSubscribe(Disposable d) {
                compositeDisposable.add(d);
            }

            @Override
            public void onNext(Object o) {
                if (isViewAttached()) {
                    mvpView.get().hideLoading();
                    mvpView.get().authorizationResult(1, "成功");
                }
            }

            @Override
            public void onComplete() {

            }
        });
    }

    public BusLineInfoModel queryLineInfo(String lineNumber) {
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
        List<BusLineInfoModel> busLineInfoModels = busLineInfoModelDao.queryBuilder().where(BusLineInfoModelDao.Properties.LineNumber.eq(lineNumber)).list();
        if (busLineInfoModels != null && busLineInfoModels.size() > 0) {
            return busLineInfoModels.get(0);
        }
        return null;
    }

    public void getBusLineList(String busDirectionName) {
        Observable.just(queryArrayBusLineName(busDirectionName))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<Boolean>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(Boolean aBoolean) {
                        if (isViewAttached()) {
                            mvpView.get().getDataSuccess();
                        }
                    }

                    @Override
                    public void onError(Throwable e) {

                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }

    private boolean queryArrayBusLineName(String busDirectionName) {
        GreenDaoUtils.getSingleTon().getmDaoSession().clear();
        BusLineModelDao busLineModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineModelDao();
        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.DirectionName.eq(busDirectionName)).orderAsc(BusLineModelDao.Properties.BusNo).list();
        if (lineModels != null && lineModels.size() > 0) {
            AppApplication.mapBusLine.clear();
            AppApplication.listBusLine.clear();
            for (BusLineModel busLineModel : lineModels) {
                if (busLineModel.getLatitude() != null && !"".equals(busLineModel.getLatitude().trim()) &&
                        busLineModel.getLongitude() != null && !"".equals(busLineModel.getLongitude().trim())) {
                    String langitudeTmp = busLineModel.getLatitude().trim();
                    double ff = Double.valueOf(langitudeTmp) / 100;
                    String[] langitudes = String.valueOf(ff).split("\\.");
                    String dd = langitudes[1].substring(0, 2) + "." + langitudes[1].substring(2);
                    double latValue = ((Double.valueOf(dd) / 60) + Double.valueOf(langitudes[0]));

                    String longitudeTmp = busLineModel.getLongitude().trim();
                    ff = Double.valueOf(longitudeTmp) / 100;
                    langitudes = String.valueOf(ff).split("\\.");
                    dd = langitudes[1].substring(0, 2) + "." + langitudes[1].substring(2);
                    double longValue = ((Double.valueOf(dd) / 60) + Double.valueOf(langitudes[0]));


                    busLineModel.setLongitude(String.format(Locale.CHINA, "%.6f", longValue));
                    busLineModel.setLatitude(String.format(Locale.CHINA, "%.6f", latValue));
                }
                AppApplication.mapBusLine.put("" + busLineModel.getBusNo(), busLineModel);
                busLineModel = null;
            }
            AppApplication.currentBusLineModel = lineModels.get(0);
            AppApplication.listBusLine.addAll(lineModels);
            lineModels = null;
        } else {
            AppApplication.listBusLine.clear();
            AppApplication.currentBusLineModel = null;
            AppApplication.mapBusLine.clear();
        }
        queryArrayBusLineFR(busDirectionName);//查询线路友情提醒
        busLineModelDao = null;
        return true;
    }


    public List<BusLineModel> queryArrayBusLine(String busDirectionName) {
        GreenDaoUtils.getSingleTon().getmDaoSession().clear();
        BusLineModelDao busLineModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineModelDao();
        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.DirectionName.eq(busDirectionName)).orderAsc(BusLineModelDao.Properties.BusNo).list();
        return lineModels;
    }

    private void queryArrayBusLineFR(String busDirectionName) {
        GreenDaoUtils.getSingleTon().getmDaoSession().clear();
        BusLineFriendRemindModelDao busLineFriendRemindModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineFriendRemindModelDao();
        List<BusLineFriendRemindModel> busLineFriendRemindModels = busLineFriendRemindModelDao.queryBuilder().where(BusLineFriendRemindModelDao.Properties.DirectionName.eq(busDirectionName)).orderAsc(BusLineFriendRemindModelDao.Properties.FrNo).list();
        AppApplication.listBusLineFriendRemindModel.clear();
        if (busLineFriendRemindModels != null && busLineFriendRemindModels.size() > 0) {
            String langitudeTmp = null;
            String longitudeTmp = null;
            String dd = null;
            for (BusLineFriendRemindModel busLineFriendRemindModel : busLineFriendRemindModels) {
                if (busLineFriendRemindModel.getLatitude() != null && !"".equals(busLineFriendRemindModel.getLatitude().trim()) &&
                        busLineFriendRemindModel.getLongitude() != null && !"".equals(busLineFriendRemindModel.getLongitude().trim())) {
                    langitudeTmp = busLineFriendRemindModel.getLatitude().trim();
                    double ff = Double.valueOf(langitudeTmp) / 100;
                    String[] langitudes = String.valueOf(ff).split("\\.");
                    dd = langitudes[1].substring(0, 2) + "." + langitudes[1].substring(2);
                    double latValue = ((Double.valueOf(dd) / 60) + Double.valueOf(langitudes[0]));

                    longitudeTmp = busLineFriendRemindModel.getLongitude().trim();
                    ff = Double.valueOf(longitudeTmp) / 100;
                    langitudes = String.valueOf(ff).split("\\.");
                    dd = langitudes[1].substring(0, 2) + "." + langitudes[1].substring(2);
                    double longValue = ((Double.valueOf(dd) / 60) + Double.valueOf(langitudes[0]));

                    busLineFriendRemindModel.setLongitude(String.format(Locale.CHINA, "%.6f", longValue));
                    busLineFriendRemindModel.setLatitude(String.format(Locale.CHINA, "%.6f", latValue));
                }
            }

            AppApplication.listBusLineFriendRemindModel.addAll(busLineFriendRemindModels);
            busLineFriendRemindModels = null;
        }
        busLineFriendRemindModelDao = null;
    }

    public String queryLineName() {
        List<LineNameModel> result = new ArrayList<LineNameModel>();
        String lineName = "";
        Cursor c = GreenDaoUtils.getSingleTon().getmDaoSession().getDatabase().rawQuery("SELECT " + BusLineModelDao.Properties.BusLineName.columnName + " FROM " + BusLineModelDao.TABLENAME + " GROUP BY " + BusLineModelDao.Properties.BusLineName.columnName, null);
        try {
            if (c.moveToFirst()) {
                lineName = c.getString(0) + "S";
            }
        } finally {
            c.close();
        }
        return lineName;
    }

    // 删除ArrayList中重复元素
    public void removeDuplicateWithOrder(List listData) {
        Set set = new HashSet();
        List newList = new ArrayList();
        for (Iterator iter = listData.iterator(); iter.hasNext(); ) {
            Object element = iter.next();
            if (set.add(element))
                newList.add(element);
        }
        listData.clear();
        listData.addAll(newList);
        newList = null;
    }

    private List<String> busLineNoTmp = new ArrayList<>();

    /**
     * 获取GPS报站信息
     *
     * @param gpsOperationParam
     * @return
     */
    public GPSReportStationResult getGpsRStationInfo(GPSOperationParam gpsOperationParam) {
        GPSReportStationResult gpsReportStationResult = new GPSReportStationResult();
        int attribut = (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.LINEATTRIBUTE, 1);
        switch (attribut) {
            case 1://对开
                duikaiRStationHandle(gpsOperationParam, gpsReportStationResult);
                break;
            case 2://环线
                annularRStationHandle(gpsOperationParam, gpsReportStationResult);
                break;
            case 3://防反
                antiReverseRStationHandle(gpsOperationParam, gpsReportStationResult);
                break;
        }
        return gpsReportStationResult;
    }


    /**
     * 对开报站处理
     *
     * @param gpsOperationParam
     * @param gpsReportStationResult
     * @return
     */
    private void duikaiRStationHandle(GPSOperationParam gpsOperationParam, GPSReportStationResult gpsReportStationResult) {

        checkPosition(gpsOperationParam, gpsReportStationResult);

        switch (gpsReportStationResult.getOperationType()) {
            case 0:
                if (gpsReportStationResult.getBusLineModel() != null) {
                    double distance = AndroidUtils.getDistance(gpsOperationParam.getcLong(), gpsOperationParam.getcLat(), Double.valueOf(gpsReportStationResult.getBusLineModel().getLongitude().trim()), Double.valueOf(gpsReportStationResult.getBusLineModel().getLatitude().trim()));
                    if (distance >= (Double.valueOf(gpsReportStationResult.getBusLineModel().getMileage().trim()) + 20)) {
                        if (gpsOperationParam.getBusLineModel().getBusNo() == gpsReportStationResult.getBusLineModel().getBusNo()) {
                            if (gpsReportStationResult.getBusLineModel().getBusNo() == 0 && gpsOperationParam.isiInitSite()) {
                                gpsReportStationResult.setOperationType(2);
                            } else if (gpsOperationParam.isiStationInner()) {//当前进站
                                if (gpsReportStationResult.getBusLineModel().getBusNo() + 1 < AppApplication.listBusLine.size()) {
                                    gpsReportStationResult.setBusLineModel(AppApplication.listBusLine.get(gpsReportStationResult.getBusLineModel().getBusNo() + 1));
                                    busLineNoTmp.clear();
                                    LogUtils.d("MainPresenter", "出站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                            gpsReportStationResult.getBusLineModel().getLatitude() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName() + ",BusNo:" + gpsReportStationResult.getBusLineModel().getBusNo());

                                } else {
                                    gpsReportStationResult.setOperationType(2);
                                }
                            } else {
                                gpsReportStationResult.setOperationType(2);
                            }
                        } else {
                            busLineNoTmp.add("" + gpsReportStationResult.getBusLineModel().getBusNo());
                            removeDuplicateWithOrder(busLineNoTmp);
                            if (busLineNoTmp.size() < 3) {
                                gpsReportStationResult.setOperationType(2);
                            } else {
                                busLineNoTmp.clear();
                                gpsReportStationResult.setOperationType(3);
                                LogUtils.d("MainPresenter", "自动切换方向 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                        gpsReportStationResult.getBusLineModel().getLatitude() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName() + ",BusNo:" + gpsReportStationResult.getBusLineModel().getBusNo());
                            }
                        }
                        gpsReportStationResult.setStationType(1);
                    } else {
                        if (gpsReportStationResult.getBusLineModel().getBusNo() == 0) {
                            gpsOperationParam.setiInitSite(false);
                        }

                        if (gpsOperationParam.isiStationInner()) {//当前进站
                            if (gpsOperationParam.getBusLineModel().getBusNo() == gpsReportStationResult.getBusLineModel().getBusNo()) {
                                gpsReportStationResult.setOperationType(2);
                            } else if ((gpsOperationParam.getBusLineModel().getBusNo() + 1) == gpsReportStationResult.getBusLineModel().getBusNo()) {
                                gpsReportStationResult.setOperationType(2);
                            }
                        }
                        gpsReportStationResult.setStationType(0);

                        if (gpsReportStationResult.getOperationType() == 0) {
                            LogUtils.d("MainPresenter", "进站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                    gpsReportStationResult.getBusLineModel().getLatitude() + ",paramcLong:" + gpsOperationParam.getcLong() + ",paramcLat:" + gpsOperationParam.getcLat() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName() + ",表格Altitude:" + gpsReportStationResult.getBusLineModel().getAltitude() + ",实时Altitude:" + gpsOperationParam.getAltitude());
                        }

                        if (gpsReportStationResult.getBusLineModel().getBusNo() < (AppApplication.listBusLine.size() - 1)) {
                            if (((String) SPUserInfoUtils.get(AppApplication.getContext(), "IfAngle", "否")).equals("是")) {
                                if (!JavaUtils.isEmpty(gpsReportStationResult.getBusLineModel().getAngle())) {
                                    if (!gpsReportStationResult.getBusLineModel().getAngle().toLowerCase().equals("n")) {
                                        int angle = (int) Math.abs(Double.valueOf(gpsReportStationResult.getBusLineModel().getAngle()) - gpsOperationParam.getAngle());
                                        if (angle > 60 && angle < 300) {
                                            LogUtils.d("MainPresenter", "角度不对 进站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                                    gpsReportStationResult.getBusLineModel().getLatitude() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName() + ",BusNo:" + gpsReportStationResult.getBusLineModel().getBusNo() + ",采集角度:" + gpsReportStationResult.getBusLineModel().getAngle() + ",实时角度:" + gpsOperationParam.getAngle());

                                            gpsReportStationResult.setOperationType(2);
                                        }
                                    }
                                }
                            }

                            if (gpsReportStationResult.getOperationType() < 2) {
                                if (!JavaUtils.isEmpty(gpsReportStationResult.getBusLineModel().getAltitude()) && !JavaUtils.isEmpty(gpsOperationParam.getAltitude())) {
                                    double dAltitude = Double.valueOf(gpsOperationParam.getAltitude()) - Double.valueOf(gpsReportStationResult.getBusLineModel().getAltitude());
                                    LogUtils.d("MainPresenter", "dAltitude:" + dAltitude);
                                    if (dAltitude >= -100 || dAltitude <= 100) {
                                        gpsReportStationResult.setOperationType(2);
                                    }
                                }
                            }
                        }

                        if (gpsReportStationResult.getOperationType() == 0) {
                            busLineNoTmp.clear();
                            LogUtils.d("MainPresenter", "进站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                    gpsReportStationResult.getBusLineModel().getLatitude() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName() + ",BusNo:" + gpsReportStationResult.getBusLineModel().getBusNo());
                        }

                    }
                }
                break;
            case 1:
                if (((String) SPUserInfoUtils.get(AppApplication.getContext(), "IfAngle", "否")).equals("是")) {
                    if (!JavaUtils.isEmpty(gpsReportStationResult.getBusLineFriendRemindModel().getAngle())) {
                        if (!gpsReportStationResult.getBusLineFriendRemindModel().getAngle().toLowerCase().equals("n")) {
                            int angle = (int) Math.abs(Double.valueOf(gpsReportStationResult.getBusLineFriendRemindModel().getAngle()) - gpsOperationParam.getAngle());
                            if (angle > 60 && angle < 300) {
                                gpsReportStationResult.setOperationType(2);
                            }
                        }
                    }
                }
                break;
        }
    }

    /**
     * 环形报站处理
     *
     * @param gpsOperationParam
     * @param gpsReportStationResult
     * @return
     */
    private void annularRStationHandle(GPSOperationParam gpsOperationParam, GPSReportStationResult gpsReportStationResult) {
        checkPosition(gpsOperationParam, gpsReportStationResult);
        switch (gpsReportStationResult.getOperationType()) {
            case 0:
                if (gpsReportStationResult.getBusLineModel() != null) {
                    double distance = AndroidUtils.getDistance(gpsOperationParam.getcLong(), gpsOperationParam.getcLat(), Double.valueOf(gpsReportStationResult.getBusLineModel().getLongitude().trim()), Double.valueOf(gpsReportStationResult.getBusLineModel().getLatitude().trim()));
                    if (distance >= (Double.valueOf(gpsReportStationResult.getBusLineModel().getMileage().trim()) + 20)) {
                        if (gpsOperationParam.getBusLineModel().getBusNo() == gpsReportStationResult.getBusLineModel().getBusNo()) {
                            if (gpsReportStationResult.getBusLineModel().getBusNo() == 0 && gpsOperationParam.isiInitSite()) {
                                gpsReportStationResult.setOperationType(2);
                            } else if (gpsOperationParam.isiStationInner()) {//当前进站
                                if (gpsReportStationResult.getBusLineModel().getBusNo() + 1 < AppApplication.listBusLine.size()) {
                                    gpsReportStationResult.setBusLineModel(AppApplication.listBusLine.get(gpsReportStationResult.getBusLineModel().getBusNo() + 1));
                                    LogUtils.d("MainPresenter", "出站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                            gpsReportStationResult.getBusLineModel().getLatitude() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName() + ",BusNo:" + gpsReportStationResult.getBusLineModel().getBusNo());
                                } else {
                                    gpsReportStationResult.setOperationType(2);
                                }
                            } else {
                                gpsReportStationResult.setOperationType(2);
                            }
                        } else {
                            gpsReportStationResult.setOperationType(2);
                        }
                        gpsReportStationResult.setStationType(1);
                    } else {
                        if (gpsReportStationResult.getBusLineModel().getBusNo() == 0) {
                            gpsOperationParam.setiInitSite(false);
                        }

                        if (gpsOperationParam.isiStationInner()) {//当前进站
                            if (gpsOperationParam.getBusLineModel().getBusNo() == gpsReportStationResult.getBusLineModel().getBusNo()) {
                                gpsReportStationResult.setOperationType(2);
                            }
//                            else if ((gpsOperationParam.getBusLineModel().getBusNo() + 1) == gpsReportStationResult.getBusLineModel().getBusNo()) {
//                                gpsReportStationResult.setOperationType(2);
//                            }
                        }
                        gpsReportStationResult.setStationType(0);

                        if (gpsReportStationResult.getOperationType() == 0) {
                            LogUtils.d("MainPresenter", "进站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                    gpsReportStationResult.getBusLineModel().getLatitude() + ",paramcLong:" + gpsOperationParam.getcLong() + ",paramcLat:" + gpsOperationParam.getcLat() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName() + ",表格Altitude:" + gpsReportStationResult.getBusLineModel().getAltitude() + ",实时Altitude:" + gpsOperationParam.getAltitude());
                        }

                        if (((String) SPUserInfoUtils.get(AppApplication.getContext(), "IfAngle", "否")).equals("是")) {
                            if (!JavaUtils.isEmpty(gpsReportStationResult.getBusLineModel().getAngle())) {
                                if (!gpsReportStationResult.getBusLineModel().getAngle().toLowerCase().equals("n")) {
                                    int angle = (int) Math.abs(Double.valueOf(gpsReportStationResult.getBusLineModel().getAngle()) - gpsOperationParam.getAngle());
                                    if (angle > 60 && angle < 300) {
                                        gpsReportStationResult.setOperationType(2);
                                    }
                                }
                            }
                        }

                        if (gpsReportStationResult.getOperationType() < 2) {
                            if (!JavaUtils.isEmpty(gpsReportStationResult.getBusLineModel().getAltitude()) && !JavaUtils.isEmpty(gpsOperationParam.getAltitude())) {
                                double dAltitude = Double.valueOf(gpsOperationParam.getAltitude()) - Double.valueOf(gpsReportStationResult.getBusLineModel().getAltitude());
                                LogUtils.d("MainPresenter", "dAltitude:" + dAltitude);
                                if (dAltitude >= -100 || dAltitude <= 100) {
                                    gpsReportStationResult.setOperationType(2);
                                }
                            }
                        }

                        if (gpsReportStationResult.getOperationType() == 0) {
                            LogUtils.d("MainPresenter", "进站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                    gpsReportStationResult.getBusLineModel().getLatitude() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName() + ",BusNo:" + gpsReportStationResult.getBusLineModel().getBusNo());
                        }
                    }
                }
                break;
            case 1:
                if (((String) SPUserInfoUtils.get(AppApplication.getContext(), "IfAngle", "否")).equals("是")) {
                    if (!JavaUtils.isEmpty(gpsReportStationResult.getBusLineFriendRemindModel().getAngle())) {
                        if (!gpsReportStationResult.getBusLineFriendRemindModel().getAngle().toLowerCase().equals("n")) {
                            int angle = (int) Math.abs(Double.valueOf(gpsReportStationResult.getBusLineFriendRemindModel().getAngle()) - gpsOperationParam.getAngle());
                            if (angle > 60 && angle < 300) {
                                gpsReportStationResult.setOperationType(2);
                            }
                        }
                    }
                }
                break;
        }
    }

    /**
     * 防反报站处理
     *
     * @param gpsOperationParam
     * @param gpsReportStationResult
     * @return
     */
    private void antiReverseRStationHandle(GPSOperationParam gpsOperationParam, GPSReportStationResult gpsReportStationResult) {
        checkPosition(gpsOperationParam, gpsReportStationResult);

        switch (gpsReportStationResult.getOperationType()) {
            case 0:
                if (gpsReportStationResult.getBusLineModel() != null) {
                    double distance = AndroidUtils.getDistance(gpsOperationParam.getcLong(), gpsOperationParam.getcLat(), Double.valueOf(gpsReportStationResult.getBusLineModel().getLongitude().trim()), Double.valueOf(gpsReportStationResult.getBusLineModel().getLatitude().trim()));
                    if (distance >= (Double.valueOf(gpsReportStationResult.getBusLineModel().getMileage().trim()) + 20)) {
                        if (gpsOperationParam.getBusLineModel().getBusNo() == gpsReportStationResult.getBusLineModel().getBusNo()) {
                            if (gpsReportStationResult.getBusLineModel().getBusNo() == 0 && gpsOperationParam.isiInitSite()) {
                                gpsReportStationResult.setOperationType(2);
                            } else if (gpsOperationParam.isiStationInner()) {//当前进站
                                if (gpsReportStationResult.getBusLineModel().getBusNo() + 1 < AppApplication.listBusLine.size()) {
                                    gpsReportStationResult.setBusLineModel(AppApplication.listBusLine.get(gpsReportStationResult.getBusLineModel().getBusNo() + 1));
                                    LogUtils.d("MainPresenter", "出站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                            gpsReportStationResult.getBusLineModel().getLatitude() + ",paramcLong:" + gpsOperationParam.getcLong() + ",paramcLat:" + gpsOperationParam.getcLat() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName());
                                } else {
                                    gpsReportStationResult.setOperationType(2);
                                }
                            } else {
                                gpsReportStationResult.setOperationType(2);
                            }
                        } else {
                            gpsReportStationResult.setOperationType(2);
                        }
                        gpsReportStationResult.setStationType(1);
                    } else {
                        if (gpsReportStationResult.getBusLineModel().getBusNo() == 0) {
                            gpsOperationParam.setiInitSite(false);
                        }

                        if (gpsOperationParam.isiStationInner()) {//当前进站
                            if (gpsOperationParam.getBusLineModel().getBusNo() == gpsReportStationResult.getBusLineModel().getBusNo()) {
                                gpsReportStationResult.setOperationType(2);
                            } else if ((gpsOperationParam.getBusLineModel().getBusNo() + 1) == gpsReportStationResult.getBusLineModel().getBusNo()) {
                                gpsReportStationResult.setOperationType(2);
                            }
                        } else {
                            if (gpsOperationParam.getBusLineModel().getBusNo() != gpsReportStationResult.getBusLineModel().getBusNo()) {
                                gpsReportStationResult.setOperationType(2);
                            }
                        }
                        gpsReportStationResult.setStationType(0);


                        if (gpsReportStationResult.getOperationType() == 0) {
                            LogUtils.d("MainPresenter", "进站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                    gpsReportStationResult.getBusLineModel().getLatitude() + ",paramcLong:" + gpsOperationParam.getcLong() + ",paramcLat:" + gpsOperationParam.getcLat() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName() + ",表格Altitude:" + gpsReportStationResult.getBusLineModel().getAltitude() + ",实时Altitude:" + gpsOperationParam.getAltitude());
                        }

                        if (gpsReportStationResult.getBusLineModel().getBusNo() < (AppApplication.listBusLine.size() - 1)) {
                            if (((String) SPUserInfoUtils.get(AppApplication.getContext(), "IfAngle", "否")).equals("是")) {
                                if (!JavaUtils.isEmpty(gpsReportStationResult.getBusLineModel().getAngle())) {
                                    if (!gpsReportStationResult.getBusLineModel().getAngle().toLowerCase().equals("n")) {
                                        int angle = (int) Math.abs(Double.valueOf(gpsReportStationResult.getBusLineModel().getAngle()) - gpsOperationParam.getAngle());
                                        if (angle > 60 && angle < 300) {
                                            gpsReportStationResult.setOperationType(2);
                                        }

                                        if (gpsReportStationResult.getOperationType() == 0) {
                                            LogUtils.d("MainPresenter", "打开角度判断 进站 resultLongitude:" + gpsReportStationResult.getBusLineModel().getLongitude().trim() + ",resultLatitude:" +
                                                    gpsReportStationResult.getBusLineModel().getLatitude() + ",paramcLong:" + gpsOperationParam.getcLong() + ",paramcLat:" + gpsOperationParam.getcLat() + ",distance:" + distance + ",busName:" + gpsReportStationResult.getBusLineModel().getBusName());
                                        }
                                    }
                                }

                            }

                            if (gpsReportStationResult.getOperationType() < 2) {
                                if (!JavaUtils.isEmpty(gpsReportStationResult.getBusLineModel().getAltitude()) && !JavaUtils.isEmpty(gpsOperationParam.getAltitude())) {
                                    double dAltitude = Double.valueOf(gpsOperationParam.getAltitude()) - Double.valueOf(gpsReportStationResult.getBusLineModel().getAltitude());
                                    LogUtils.d("MainPresenter", "dAltitude:" + dAltitude);
                                    if (dAltitude >= -100 || dAltitude <= 100) {
                                        gpsReportStationResult.setOperationType(2);
                                    }
                                }
                            }
                        }

                    }


                }
                break;
            case 1:
                if (((String) SPUserInfoUtils.get(AppApplication.getContext(), "IfAngle", "否")).equals("是")) {
                    if (!JavaUtils.isEmpty(gpsReportStationResult.getBusLineFriendRemindModel().getAngle())) {
                        if (!gpsReportStationResult.getBusLineFriendRemindModel().getAngle().toLowerCase().equals("n")) {
                            int angle = (int) Math.abs(Double.valueOf(gpsReportStationResult.getBusLineFriendRemindModel().getAngle()) - gpsOperationParam.getAngle());
                            if (angle > 60 && angle < 300) {
                                gpsReportStationResult.setOperationType(2);
                            }
                        }
                    }
                }
                break;
        }
    }

    /**
     * 检查公交位置
     *
     * @param gpsOperationParam
     * @param gpsReportStationResult
     */
    private void checkPosition(GPSOperationParam gpsOperationParam, GPSReportStationResult gpsReportStationResult) {
        gpsReportStationResult.setOperationType(2);
        BusLineFriendRemindModel busLineFriendRemindModelTmp = null;
        if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
            gpsReportStationResult.setBusLineModel(AppApplication.listBusLine.get(0));

            if (gpsReportStationResult.getBusLineModel().getLatitude() != null && !"".equals(gpsReportStationResult.getBusLineModel().getLatitude().trim()) &&
                    gpsReportStationResult.getBusLineModel().getLongitude() != null && !"".equals(gpsReportStationResult.getBusLineModel().getLongitude().trim())) {

                gpsReportStationResult.setOperationType(0);

                double distance = AndroidUtils.getDistance(gpsOperationParam.getcLong(), gpsOperationParam.getcLat(), Double.valueOf(gpsReportStationResult.getBusLineModel().getLongitude().trim()), Double.valueOf(gpsReportStationResult.getBusLineModel().getLatitude()));
                double minDistance = distance;

//                LogUtils.d("MainPresenter", "第0次 minDistance:" + minDistance);

                for (int i = 1; i < AppApplication.listBusLine.size(); i++) {
                    BusLineModel busLineModel = AppApplication.listBusLine.get(i);
                    if (busLineModel.getLatitude() != null && !"".equals(busLineModel.getLatitude().trim()) &&
                            busLineModel.getLongitude() != null && !"".equals(busLineModel.getLongitude().trim())) {
                        double distance1 = AndroidUtils.getDistance(gpsOperationParam.getcLong(), gpsOperationParam.getcLat(), Double.valueOf(busLineModel.getLongitude().trim()), Double.valueOf(busLineModel.getLatitude().trim()));
//                        LogUtils.d("MainPresenter", "第" + i + "次 distance1:" + distance1);
//                        LogUtils.d("MainPresenter", "第" + i + "次 getLongitude:" + busLineModel.getLongitude().trim() + ",getLatitude:" +
//                                busLineModel.getLatitude() + ",getcLong:" + gpsOperationParam.getcLong() + ",getcLat:" + gpsOperationParam.getcLat());
                        if (minDistance > distance1) {
                            minDistance = distance1;
                            gpsReportStationResult.setBusLineModel(busLineModel);
//                            LogUtils.d("MainPresenter", "getLongitude2:" + gpsReportStationResult.getBusLineModel().getLongitude().trim());
                        }
                    }
                    busLineModel = null;
                }

                for (int i = 0; i < AppApplication.listBusLineFriendRemindModel.size(); i++) {
                    BusLineFriendRemindModel busLineFriendRemindModel = AppApplication.listBusLineFriendRemindModel.get(i);
                    if (busLineFriendRemindModel.getLatitude() != null && !"".equals(busLineFriendRemindModel.getLatitude().trim()) &&
                            busLineFriendRemindModel.getLongitude() != null && !"".equals(busLineFriendRemindModel.getLongitude().trim())) {
                        double distance1 = AndroidUtils.getDistance(Double.valueOf(busLineFriendRemindModel.getLongitude().trim()), Double.valueOf(busLineFriendRemindModel.getLatitude()), gpsOperationParam.getcLong(), gpsOperationParam.getcLat());
                        if (minDistance > distance1) {
                            minDistance = distance1;
                            gpsReportStationResult.setOperationType(1);
                            busLineFriendRemindModelTmp = busLineFriendRemindModel;
                        }
                    }
                    busLineFriendRemindModel = null;
                }
            }
        }

        if (gpsReportStationResult.getOperationType() == 1) {
            if (busLineFriendRemindModelTmp != null) {
                if (gpsOperationParam.getBusLineFriendRemindModel() != null) {
                    if (busLineFriendRemindModelTmp != null) {
                        if (gpsOperationParam.getBusLineFriendRemindModel().getFrNo() == busLineFriendRemindModelTmp.getFrNo()) {
                            gpsReportStationResult.setOperationType(2);
                        }
                    }
                }

                if (busLineFriendRemindModelTmp.getMileage() != null && !busLineFriendRemindModelTmp.getMileage().trim().equals("")) {
                    double distance = AndroidUtils.getDistance(Double.valueOf(busLineFriendRemindModelTmp.getLongitude().trim()), Double.valueOf(busLineFriendRemindModelTmp.getLatitude()), gpsOperationParam.getcLong(), gpsOperationParam.getcLat());
                    if (distance > Double.valueOf(busLineFriendRemindModelTmp.getMileage().trim()) + 20) {
                        gpsReportStationResult.setOperationType(2);
                    }
                }
            } else {
                gpsReportStationResult.setOperationType(2);
            }
        }
        gpsReportStationResult.setBusLineFriendRemindModel(busLineFriendRemindModelTmp);
    }

    public List<BusLineModel> queryArrayBusLineName(String busDirectionName, int busNo) {
        BusLineModelDao busLineModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineModelDao();
        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.DirectionName.eq(busDirectionName), BusLineModelDao.Properties.BusNo.gt(busNo)).orderAsc(BusLineModelDao.Properties.BusNo).list();
        return lineModels;
    }


}
