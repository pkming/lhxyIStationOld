package com.lhxy.istationdevice.mvp.sitelearn;


import android.database.Cursor;

import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModelDao;
import com.lhxy.istationdevice.mvp.BasePresenter;
import com.lhxy.istationdevice.mvp.busset.LineNameModel;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.Observable;
import io.reactivex.ObservableEmitter;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

public class SiteLearnPresenter extends BasePresenter<SiteLearnView> {

    public SiteLearnPresenter(SiteLearnView view) {
        attachView(view);
    }

    public void getLineList() {
        Observable
                .create(new ObservableOnSubscribe<List<LineNameModel>>() {
                    @Override
                    public void subscribe(ObservableEmitter<List<LineNameModel>> e) throws Exception {
                        e.onNext(queryArrayLine());
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<List<LineNameModel>>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(List<LineNameModel> lineNameModels) {
                        if (isViewAttached()) {
                            mvpView.get().getLineNameDataSuccess(lineNameModels);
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

    public void getSiteList(String busDirectionName) {
        Observable
                .create(new ObservableOnSubscribe<List<BusLineModel>>() {
                    @Override
                    public void subscribe(ObservableEmitter<List<BusLineModel>> e) throws Exception {
                        e.onNext(queryArraySiteName(busDirectionName));
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<List<BusLineModel>>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(List<BusLineModel> busLineModels) {
                        if (isViewAttached()) {
                            mvpView.get().getSiteNameDataSuccess(busLineModels);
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

    public void upSite(BusLineModel busLineModel) {
        Observable
                .create(new ObservableOnSubscribe<Boolean>() {
                    @Override
                    public void subscribe(ObservableEmitter<Boolean> e) throws Exception {
                        e.onNext(upSiteData(busLineModel));
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<Boolean>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(Boolean aBoolean) {
                        if (isViewAttached()) {
                            mvpView.get().operationDataSuccess();
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        if (isViewAttached()) {
                            mvpView.get().getDataFail("站点学习失败.");
                        }
                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }

    public void upLineFR(BusLineFriendRemindModel busLineFriendRemindModel) {
        Observable
                .create(new ObservableOnSubscribe<Boolean>() {
                    @Override
                    public void subscribe(ObservableEmitter<Boolean> e) throws Exception {
                        e.onNext(upLineFRData(busLineFriendRemindModel));
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<Boolean>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(Boolean aBoolean) {
                        if (isViewAttached()) {
                            mvpView.get().operationDataSuccess();
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        if (isViewAttached()) {
                            mvpView.get().getDataFail("站点学习失败.");
                        }
                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }

    public void getLineFRList(String busDirectionName) {
        Observable
                .create(new ObservableOnSubscribe<List<BusLineFriendRemindModel>>() {
                    @Override
                    public void subscribe(ObservableEmitter<List<BusLineFriendRemindModel>> e) throws Exception {
                        e.onNext(queryArrayLineFRName(busDirectionName));
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<List<BusLineFriendRemindModel>>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(List<BusLineFriendRemindModel> busLineFriendRemindModels) {
                        if (isViewAttached()) {
                            mvpView.get().getLineFRDataSuccess(busLineFriendRemindModels);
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


    private List<LineNameModel> queryArrayLine() {
        List<LineNameModel> result = new ArrayList<LineNameModel>();
        GreenDaoUtils.getSingleTon().getmDaoSession().clear();
        Cursor c = GreenDaoUtils.getSingleTon().getmDaoSession().getDatabase().rawQuery("SELECT " + BusLineModelDao.Properties.BusLineName.columnName + " FROM " + BusLineModelDao.TABLENAME + " GROUP BY " + BusLineModelDao.Properties.BusLineName.columnName, null);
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

    private List<BusLineModel> queryArraySiteName(String busDirectionName) {
        GreenDaoUtils.getSingleTon().getmDaoSession().clear();
        BusLineModelDao busLineModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineModelDao();
        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.DirectionName.eq(busDirectionName)).orderAsc(BusLineModelDao.Properties.BusNo).list();
        return lineModels;
    }

    private List<BusLineFriendRemindModel> queryArrayLineFRName(String busDirectionName) {
        GreenDaoUtils.getSingleTon().getmDaoSession().clear();
        BusLineFriendRemindModelDao busLineFriendRemindModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineFriendRemindModelDao();
        List<BusLineFriendRemindModel> busLineFriendRemindModels = busLineFriendRemindModelDao.queryBuilder().where(BusLineFriendRemindModelDao.Properties.DirectionName.eq(busDirectionName)).orderAsc(BusLineFriendRemindModelDao.Properties.FrNo).list();
        return busLineFriendRemindModels;
    }

    private boolean upSiteData(BusLineModel busLineModel) {
        GreenDaoUtils.getSingleTon().getmDaoSession().clear();
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
        BusLineInfoModel busLineInfoModel = busLineInfoModelDao.queryBuilder().where(BusLineInfoModelDao.Properties.LineName.eq(busLineModel.getBusLineName())).unique();
        if (busLineInfoModel != null) {
            BusLineModelDao busLineModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineModelDao();
            if (busLineInfoModel.getAttribute() != 2) {
                BusLineModel busLineModelTmp = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.BusNo.eq(busLineModel.getBusNo()), BusLineModelDao.Properties.BusName.eq(busLineModel.getBusName()),
                        BusLineModelDao.Properties.DirectionName.eq(busLineModel.getDirectionName())).unique();
                if (busLineModelTmp != null) {
                    busLineModelTmp.setLatitude(busLineModel.getLatitude());
                    busLineModelTmp.setLongitude(busLineModel.getLongitude());
                    busLineModelTmp.setAngle(busLineModel.getAngle());
                    busLineModelTmp.setSpeed(busLineModel.getSpeed());
                    busLineModelTmp.setAltitude(busLineModel.getAltitude());
                    busLineModelDao.update(busLineModelTmp);
                    busLineModelTmp = null;
                }
            } else {
                BusLineModel busLineModelTmp = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.BusNo.eq(busLineModel.getBusNo()), BusLineModelDao.Properties.BusName.eq(busLineModel.getBusName()),
                        BusLineModelDao.Properties.Direction.eq(1), BusLineModelDao.Properties.BusLineName.eq(busLineModel.getBusLineName())).unique();
                if (busLineModelTmp != null) {
                    busLineModelTmp.setLatitude(busLineModel.getLatitude());
                    busLineModelTmp.setLongitude(busLineModel.getLongitude());
                    busLineModelTmp.setAngle(busLineModel.getAngle());
                    busLineModelTmp.setSpeed(busLineModel.getSpeed());
                    busLineModelTmp.setAltitude(busLineModel.getAltitude());
                    busLineModelDao.update(busLineModelTmp);
                    busLineModelTmp = null;
                }

                BusLineModel busLineModelTmp1 = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.BusNo.eq(busLineModel.getBusNo()), BusLineModelDao.Properties.BusName.eq(busLineModel.getBusName()),
                        BusLineModelDao.Properties.Direction.eq(2), BusLineModelDao.Properties.BusLineName.eq(busLineModel.getBusLineName())).unique();
                if (busLineModelTmp1 != null) {
                    busLineModelTmp1.setLatitude(busLineModel.getLatitude());
                    busLineModelTmp1.setLongitude(busLineModel.getLongitude());
                    busLineModelTmp1.setAngle(busLineModel.getAngle());
                    busLineModelTmp1.setSpeed(busLineModel.getSpeed());
                    busLineModelTmp1.setAltitude(busLineModel.getAltitude());
                    busLineModelDao.update(busLineModelTmp1);
                    busLineModelTmp1 = null;
                }
            }

        }
        busLineModel = null;
        return true;
    }

    private boolean upLineFRData(BusLineFriendRemindModel busLineFriendRemindModel) {
        GreenDaoUtils.getSingleTon().getmDaoSession().clear();
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
        BusLineInfoModel busLineInfoModel = busLineInfoModelDao.queryBuilder().where(BusLineInfoModelDao.Properties.LineName.eq(busLineFriendRemindModel.getBusLineName())).unique();
        if (busLineInfoModel != null) {
            BusLineFriendRemindModelDao busLineFriendRemindModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineFriendRemindModelDao();
            if (busLineInfoModel.getAttribute() != 2) {
                BusLineFriendRemindModel busLineFriendRemindModelTmp = busLineFriendRemindModelDao.queryBuilder().where(BusLineFriendRemindModelDao.Properties.DirectionName.eq(busLineFriendRemindModel.getDirectionName()), BusLineFriendRemindModelDao.Properties.FrNo.eq(busLineFriendRemindModel.getFrNo()),
                        BusLineFriendRemindModelDao.Properties.FrVoice.eq(busLineFriendRemindModel.getFrVoice())).unique();
                if (busLineFriendRemindModelTmp != null) {
                    busLineFriendRemindModelTmp.setLatitude(busLineFriendRemindModel.getLatitude());
                    busLineFriendRemindModelTmp.setLongitude(busLineFriendRemindModel.getLongitude());
                    busLineFriendRemindModelTmp.setAngle(busLineFriendRemindModel.getAngle());
                    busLineFriendRemindModelTmp.setAltitude(busLineFriendRemindModel.getAltitude());
                    //busLineFriendRemindModelTmp.setSpeed(busLineModel.getSpeed());
                    busLineFriendRemindModelDao.update(busLineFriendRemindModelTmp);
                }
            } else {
                BusLineFriendRemindModel busLineFriendRemindModelTmp = busLineFriendRemindModelDao.queryBuilder().where(BusLineFriendRemindModelDao.Properties.Direction.eq(1), BusLineFriendRemindModelDao.Properties.BusLineName.eq(busLineFriendRemindModel.getBusLineName()), BusLineFriendRemindModelDao.Properties.FrNo.eq(busLineFriendRemindModel.getFrNo()),
                        BusLineFriendRemindModelDao.Properties.FrVoice.eq(busLineFriendRemindModel.getFrVoice())).unique();
                if (busLineFriendRemindModelTmp != null) {
                    busLineFriendRemindModelTmp.setLatitude(busLineFriendRemindModel.getLatitude());
                    busLineFriendRemindModelTmp.setLongitude(busLineFriendRemindModel.getLongitude());
                    busLineFriendRemindModelTmp.setAngle(busLineFriendRemindModel.getAngle());
                    busLineFriendRemindModelTmp.setAltitude(busLineFriendRemindModel.getAltitude());
                    //busLineFriendRemindModelTmp.setSpeed(busLineModel.getSpeed());
                    busLineFriendRemindModelDao.update(busLineFriendRemindModelTmp);
                }

                BusLineFriendRemindModel busLineFriendRemindModelTmp1 = busLineFriendRemindModelDao.queryBuilder().where(BusLineFriendRemindModelDao.Properties.Direction.eq(2), BusLineFriendRemindModelDao.Properties.BusLineName.eq(busLineFriendRemindModel.getBusLineName()), BusLineFriendRemindModelDao.Properties.FrNo.eq(busLineFriendRemindModel.getFrNo()),
                        BusLineFriendRemindModelDao.Properties.FrVoice.eq(busLineFriendRemindModel.getFrVoice())).unique();
                if (busLineFriendRemindModelTmp1 != null) {
                    busLineFriendRemindModelTmp1.setLatitude(busLineFriendRemindModel.getLatitude());
                    busLineFriendRemindModelTmp1.setLongitude(busLineFriendRemindModel.getLongitude());
                    busLineFriendRemindModelTmp1.setAngle(busLineFriendRemindModel.getAngle());
                    busLineFriendRemindModelTmp1.setAltitude(busLineFriendRemindModel.getAltitude());
                    //busLineFriendRemindModelTmp.setSpeed(busLineModel.getSpeed());
                    busLineFriendRemindModelDao.update(busLineFriendRemindModelTmp1);
                }

            }

        }
        return true;
    }

}
