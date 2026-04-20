package com.lhxy.istationdevice.mvp;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.widget.Toast;


public abstract class MvpFragment<V, P extends BasePresenter> extends BaseFragment {
    private static final String TAG = "MvpFragment";
    protected P mvpPresenter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mvpPresenter = createPresenter();
        mvpPresenter.attachView((V) this);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initView();
    }

    public void toastShow(int resId) {
        Toast.makeText(getActivity(), resId, Toast.LENGTH_SHORT).show();
    }

    public void toastShow(String resId) {
        Toast.makeText(getActivity(), resId, Toast.LENGTH_SHORT).show();
    }

    protected abstract P createPresenter();

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mvpPresenter != null) {
            mvpPresenter.detachView();
        }
    }


    public abstract void initView();

    /**
     * 显示
     */
    public abstract void show();

    /**
     * 隐藏
     */
    public abstract void hide();
}
