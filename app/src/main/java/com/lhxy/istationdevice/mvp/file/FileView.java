package com.lhxy.istationdevice.mvp.file;


import com.lhxy.istationdevice.mvp.BaseView;

public interface FileView extends BaseView {

    void getDataSuccess(int type,int result,String msg);

    void getDataFail(String msg);

    void showLoading(String msg);

    void showLoading();

    void hideLoading();

}
