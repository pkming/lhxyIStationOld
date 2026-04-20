package com.lhxy.istationdevice.ui.fragment.systeminfo;

import android.app.Activity;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.mvp.MvpFragment;
import com.lhxy.istationdevice.mvp.main.MainPresenter;
import com.lhxy.istationdevice.mvp.main.MainView;
import com.lhxy.istationdevice.ui.activity.SystemInfoActivity;

import butterknife.Bind;
import butterknife.ButterKnife;

/**
 * --
 * Created by 李凯 on 2018/1/26.
 */

public class VersionInfoFragment extends MvpFragment<MainView, MainPresenter> implements MainView {

    private final String TAG = "VersionInfoFragment";
    @Bind(R.id.tvVersionCode)
    TextView tvVersionCode;
    @Bind(R.id.tvVersionName)
    TextView tvVersionName;
    @Bind(R.id.tvSVersionCode)
    TextView tvSVersionCode;
    @Bind(R.id.tvDataVersionCode)
    TextView tvDataVersionCode;

    private SystemInfoActivity systemInfoActivity;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (activity instanceof SystemInfoActivity) {
            systemInfoActivity = (SystemInfoActivity) activity;
        }
    }

    @Override
    public void onCreate(Bundle savedIntanceState) {
        super.onCreate(savedIntanceState);
        Log.d(TAG, "onCreate()");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.f_versioninfo, container, false);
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
        systemInfoActivity = null;
        ButterKnife.unbind(this);
    }

    @Override
    public void setPresenter(Object presenter) {

    }

    @Override
    protected MainPresenter createPresenter() {
        return new MainPresenter(this);
    }

    @Override
    public void initView() {
        String versionhardware = getResources().getString(R.string.version_hardware);
        tvSVersionCode.setText(String.format(versionhardware, "ALA618V2"));
        String versionCode = getResources().getString(R.string.version_software_number);
        tvVersionCode.setText(String.format(versionCode, "" + AndroidUtils.getLocalVersion()));
        String versionName = getResources().getString(R.string.version_software_name);
        tvVersionName.setText(String.format(versionName, "" + AndroidUtils.getLocalVersionName()));
        tvDataVersionCode.setText(String.format(versionhardware, "" + GreenDaoUtils.getSingleTon().getDb().getVersion()));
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
    public void getDataSuccess() {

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

    @Override
    public void onDestroy() {
        super.onDestroy();
//        RefWatcher refWatcher = AppApplication.getRefWatcher(getActivity());//1
//        refWatcher.watch(this);
    }
}
