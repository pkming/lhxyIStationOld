package com.lhxy.istationdevice.mvp.sitelearn;


import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;
import com.lhxy.istationdevice.mvp.BaseView;
import com.lhxy.istationdevice.mvp.busset.LineNameModel;

import java.util.List;

public interface SiteLearnView extends BaseView {

    void getLineNameDataSuccess(List<LineNameModel> list);

    void getSiteNameDataSuccess(List<BusLineModel> list);

    void getLineFRDataSuccess(List<BusLineFriendRemindModel> list);

    void operationDataSuccess();

    void getDataFail(String msg);

    void showLoading(String msg);

    void showLoading();

    void hideLoading();

}
