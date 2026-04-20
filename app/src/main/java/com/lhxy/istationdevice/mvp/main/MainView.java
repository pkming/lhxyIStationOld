package com.lhxy.istationdevice.mvp.main;


import com.lhxy.istationdevice.mvp.BaseView;

public interface MainView extends BaseView {

    void getDataSuccess();

    void getDataFail(String msg);

    void showLoading(String msg);

    void showLoading();

    void hideLoading();

    void authorizationResult(int result,String msg);

}
