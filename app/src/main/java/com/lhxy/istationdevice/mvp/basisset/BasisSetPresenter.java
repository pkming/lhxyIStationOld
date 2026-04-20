package com.lhxy.istationdevice.mvp.basisset;


import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModel;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModelDao;
import com.lhxy.istationdevice.mvp.BasePresenter;
import com.lhxy.istationdevice.retrofit.ApiManager;
import com.lhxy.istationdevice.retrofit.MySubscriber;
import com.lhxy.istationdevice.retrofit.exception.ApiException;
import com.lhxy.istationdevice.retrofit.request.AuthorizReqBody;
import com.lhxy.istationdevice.retrofit.request.RegisterReqBody;

import io.reactivex.disposables.Disposable;

public class BasisSetPresenter extends BasePresenter<BasisSetView> {

    public BasisSetPresenter(BasisSetView view) {
        attachView(view);
    }


    public void upConfigData(ConfigInfoModel model) {
        ConfigInfoModelDao configInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getConfigInfoModelDao();
        ConfigInfoModel configInfoModel = configInfoModelDao.queryBuilder().where(ConfigInfoModelDao.Properties.ConfigItem.eq(model.getConfigItem())).unique();
        if (configInfoModel != null) {
            configInfoModel.setConfigValue(model.getConfigValue());
            configInfoModelDao.update(configInfoModel);
        } else {
            configInfoModelDao.insert(model);
        }
    }

    public void upBusLineInfoModel(BusLineInfoModel model) {
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
        BusLineInfoModel busLineInfoModel = busLineInfoModelDao.queryBuilder().where(BusLineInfoModelDao.Properties.LineName.eq(model.getLineName())).unique();
        busLineInfoModel.setAttribute(model.getAttribute());
        busLineInfoModelDao.update(busLineInfoModel);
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
        AuthorizReqBody authorizReqBody=new AuthorizReqBody();
        authorizReqBody.setAcitveStatus("2");
        addSubscription(ApiManager.apiManager.myInformation(macAddress,authorizReqBody), new MySubscriber() {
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

}
