package com.lhxy.istationdevice.mvp.basisset;


import com.lhxy.istationdevice.mvp.BaseView;

public interface BasisSetView<T> extends BaseView {

    void getDataSuccess(T t);

    void getDataFail(String msg);

    void showLoading(String msg);

    void showLoading();

    void hideLoading();

    void authorizationResult(int result,String msg);

}
