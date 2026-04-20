package com.lhxy.istationdevice.mvp.busset;


import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModelDao;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.mvp.BasePresenter;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

public class BusSetPresenter extends BasePresenter<BusSetView> {

    public BusSetPresenter(BusSetView view) {
        attachView(view);
    }

    public void getLineList() {
        Observable.just(queryArrayLine())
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

    public void upBusLineInfo(BusLineInfoModel busLineInfoModel){
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
        BusLineInfoModel busLineInfoModel1=busLineInfoModelDao.queryBuilder().where(BusLineInfoModelDao.Properties.LineName.eq(busLineInfoModel.getLineName())).unique();
        busLineInfoModel1.setISelect(busLineInfoModel.getISelect());
        busLineInfoModelDao.update(busLineInfoModel1);
    }

    private List<LineNameModel> queryArrayLine() {
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
        BusLineModelDao busLineModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineModelDao();
        List<LineNameModel> result = new ArrayList<LineNameModel>();

        List<BusLineInfoModel> busLineInfoModels = busLineInfoModelDao.loadAll();
        if (busLineInfoModels != null && busLineInfoModels.size() > 0) {
            for (BusLineInfoModel busLineInfoModel : busLineInfoModels) {
                LineNameModel lineNameModel = new LineNameModel();
                lineNameModel.setBusName(busLineInfoModel.getLineName());
//                lineNameModel.setDirection(busLineInfoModel.);
                lineNameModel.setAttribute(busLineInfoModel.getAttribute());

                //筛选上行线路的起点站和终点站
                List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.Direction.eq(1), BusLineModelDao.Properties.BusLineName.eq(lineNameModel.getBusName())).orderAsc(BusLineModelDao.Properties.BusNo).list();
                if (lineModels != null && lineModels.size() > 0) {
                    lineNameModel.setUpStartName(lineModels.get(0).getBusName());
                    lineNameModel.setUpEndName(lineModels.get(lineModels.size() - 1).getBusName());
                }

                //筛选下行线路的起点站和终点站
                lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.Direction.eq(2), BusLineModelDao.Properties.BusLineName.eq(lineNameModel.getBusName())).orderAsc(BusLineModelDao.Properties.BusNo).list();
                if (lineModels != null && lineModels.size() > 0) {
                    lineNameModel.setDownStartName(lineModels.get(0).getBusName());
                    lineNameModel.setDownEndName(lineModels.get(lineModels.size() - 1).getBusName());
                }

                if (busLineInfoModel.getISelect()) {
                    lineNameModel.setChecked(true);
                } else {
                    lineNameModel.setChecked(false);
                }
                result.add(lineNameModel);
                lineNameModel=null;
                if(lineModels!=null){
                    lineModels.clear();
                    lineModels=null;
                }
            }
            busLineInfoModels=null;
        }
        busLineInfoModelDao=null;
        busLineModelDao=null;
        return result;
    }

}
