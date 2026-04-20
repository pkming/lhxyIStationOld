package com.lhxy.istationdevice.mvp;


import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.retrofit.Result;
import com.lhxy.istationdevice.retrofit.exception.ExceptionEngine;
import com.lhxy.istationdevice.retrofit.exception.ServerException;

import java.lang.ref.Reference;
import java.lang.ref.WeakReference;

import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MediaType;

/**
 * 业务层基类
 *
 * @param <V> View类型
 */

public class BasePresenter<V> {
    public Reference<V> mvpView;
    //    private CompositeSubscription mCompositeSubscription;
    protected CompositeDisposable compositeDisposable = new CompositeDisposable();
    public static final MediaType JSON = MediaType.parse("application/json;charset=utf-8");

    public void attachView(V mvpView) {
        this.mvpView = new WeakReference<V>(mvpView);
    }

    protected V getView() {
        return mvpView.get();
    }

    public boolean isViewAttached() {
        return mvpView != null && mvpView.get() != null;
    }

    public void detachView() {
        if (mvpView != null) {
            compositeDisposable.dispose();
            compositeDisposable.clear();
            mvpView.clear();
            mvpView = null;
        }
    }


    public void addSubscription(Observable<Result> observable, Observer observer) {
        observable
                .map(new ServerResultFunc())
                .onErrorResumeNext(new HttpResultFunc())
                .subscribeOn(Schedulers.io())
                .unsubscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(observer);
    }

    private class ServerResultFunc<T> implements Function<Result<T>, Result<T>> {

        @Override
        public Result<T> apply(Result<T> httpResult) throws Exception {
            LogUtils.d(this, "Result:" + httpResult.getResult() + ",Message:" + httpResult.getMessage());
            if (httpResult.getResult() == null || httpResult.getResult().trim().equals("0")) {
                throw new ServerException(httpResult.getResult(), httpResult.getMessage());
            }
            return httpResult;
        }
    }

    private class HttpResultFunc<T> implements Function<Throwable, ObservableSource<T>> {

        @Override
        public ObservableSource<T> apply(Throwable throwable) throws Exception {
            return Observable.error(ExceptionEngine.handleException(throwable));
        }
    }
}