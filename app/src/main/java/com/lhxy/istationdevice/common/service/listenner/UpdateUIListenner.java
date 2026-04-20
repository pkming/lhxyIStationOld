package com.lhxy.istationdevice.common.service.listenner;

/**
 * --
 * Created by 李凯 on 2019/9/8.
 */
public interface UpdateUIListenner {
    void startUpdateUI(int operation, String msg);

    void errorUpdateUI(int operation, String msg);

    void successUpdateUI(int operation, String msg);
}
