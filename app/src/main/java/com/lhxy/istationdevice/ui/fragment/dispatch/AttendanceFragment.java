package com.lhxy.istationdevice.ui.fragment.dispatch;

import android.app.Activity;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.mvp.MvpFragment;
import com.lhxy.istationdevice.mvp.main.MainPresenter;
import com.lhxy.istationdevice.mvp.main.MainView;
import com.lhxy.istationdevice.ui.activity.DispatchCenterActivity;

import butterknife.Bind;
import butterknife.ButterKnife;

/**
 * --
 * Created by 李凯 on 2018/1/26.
 */

public class AttendanceFragment extends MvpFragment<MainView, MainPresenter> implements MainView {

    private final String TAG = "AttendanceFragment";
    @Bind(R.id.tvDriverID)
    TextView tvDriverID;
    @Bind(R.id.tvDriverName)
    TextView tvDriverName;
    @Bind(R.id.rb_radio_goto_signin)
    RadioButton rbRadioGotoSignin;
    @Bind(R.id.rb_radio_gooff_signin)
    RadioButton rbRadioGooffSignin;
    @Bind(R.id.rg_radio_signin)
    RadioGroup rgRadioSignin;
    @Bind(R.id.butAffirmOperation)
    Button butAffirmOperation;

    private DispatchCenterActivity dispatchCenterActivity;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (activity instanceof DispatchCenterActivity) {
            dispatchCenterActivity = (DispatchCenterActivity) activity;
        }
    }

    @Override
    public void onCreate(Bundle savedIntanceState) {
        super.onCreate(savedIntanceState);
        Log.d(TAG, "onCreate()");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.f_attendance, container, false);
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
        dispatchCenterActivity = null;
        ButterKnife.unbind(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
//        RefWatcher refWatcher = AppApplication.getRefWatcher(getActivity());//1
//        refWatcher.watch(this);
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
        String driverName = (String) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.DRIVERNAME, "");
        String driverID = (String) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.DRIVERID, "");
        if (driverName != null && !driverName.trim().equals("")) {
            tvDriverName.setText(driverName);
        }
        if (driverID != null && !driverID.trim().equals("")) {
            tvDriverID.setText(driverID);
        }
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
}
