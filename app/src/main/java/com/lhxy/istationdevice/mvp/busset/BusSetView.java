package com.lhxy.istationdevice.mvp.busset;


import com.lhxy.istationdevice.mvp.BaseView;

import java.util.List;

public interface BusSetView extends BaseView {

    void getLineNameDataSuccess(List<LineNameModel> list);

    void getDataFail(String msg);

    void showLoading(String msg);

    void showLoading();

    void hideLoading();

}
