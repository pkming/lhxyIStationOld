package com.lhxy.istationdevice.ui.fragment.systemsetup;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.widget.DialogConfirmView;
import com.lhxy.istationdevice.mvp.MvpFragment;
import com.lhxy.istationdevice.mvp.basisset.BasisSetPresenter;
import com.lhxy.istationdevice.mvp.basisset.BasisSetView;
import com.lhxy.istationdevice.ui.activity.BasicSetupActivity;

import butterknife.Bind;
import butterknife.ButterKnife;
import butterknife.OnClick;

/**
 * --
 * Created by 李凯 on 2018/1/26.
 */

public class WirelessSetupFragment extends MvpFragment<BasisSetView, BasisSetPresenter> implements BasisSetView<String> {

    private final String TAG = "WirelessSetupFragment";
    @Bind(R.id.rlGotoSystemUp)
    RelativeLayout rlGotoSystemUp;


    private BasicSetupActivity basicSetupActivity;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (activity instanceof BasicSetupActivity) {
            basicSetupActivity = (BasicSetupActivity) activity;
        }
    }

    @Override
    public void onCreate(Bundle savedIntanceState) {
        super.onCreate(savedIntanceState);
        Log.d(TAG, "onCreate()");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.f_wireless_setup, container, false);
        ButterKnife.bind(this, view);
        Log.d(TAG, "onCreateView()");
        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mvpPresenter.detachView();
        ButterKnife.unbind(this);
    }

    @Override
    public void setPresenter(Object presenter) {

    }

    @Override
    protected BasisSetPresenter createPresenter() {
        return new BasisSetPresenter(this);
    }

    @Override
    public void initView() {
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {

    }

    @Override
    public void getDataSuccess(String s) {

    }

    @Override
    public void getDataFail(String msg) {

    }

    @Override
    public void showLoading(String msg) {

    }

    @Override
    public void showLoading() {

    }

    @Override
    public void hideLoading() {

    }

    @Override
    public void authorizationResult(int result, String msg) {

    }

    private volatile DialogConfirmView dialogConfirmView;

    @OnClick(R.id.rlGotoSystemUp)
    public void onViewClicked() {
        Intent intent = new Intent(Settings.ACTION_SETTINGS);
        startActivity(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
//        RefWatcher refWatcher = AppApplication.getRefWatcher(getActivity());//1
//        refWatcher.watch(this);
    }
}
