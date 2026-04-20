package com.lhxy.istationdevice.ui.fragment.systemsetup;

import android.app.Activity;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.SeekBar;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.widget.DialogConfirmView;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModel;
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

public class OtherSetupFragment extends MvpFragment<BasisSetView, BasisSetPresenter> implements BasisSetView<String> {

    private final String TAG = "NewspaperSetupFragment";
    @Bind(R.id.sbShoutingVolume)
    SeekBar sbShoutingVolume;
    @Bind(R.id.butAffirm)
    Button butAffirm;
    @Bind(R.id.sbDispatchVolume)
    SeekBar sbDispatchVolume;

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
        View view = inflater.inflate(R.layout.f_other_setup, container, false);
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
        shoutVolume = (String) SPUserInfoUtils.get(getActivity(), "ShoutingVolume", "50");
        sbShoutingVolume.setProgress(Integer.valueOf(shoutVolume));

        dispatchVolume = (String) SPUserInfoUtils.get(getActivity(), "DispatchVolume", "7");
        sbDispatchVolume.setProgress(Integer.valueOf(dispatchVolume));
        initEvent();
    }

    private String shoutVolume = "50";
    private String dispatchVolume = "7";

    private void initEvent() {
        sbShoutingVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                shoutVolume = "" + progress;
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        sbDispatchVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                dispatchVolume = "" + progress;
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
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

    @OnClick(R.id.butAffirm)
    public void onViewClicked() {
        String directionNameTmp = (String) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.BUSDIRECTIONNAME, "");
        if (directionNameTmp != null && !directionNameTmp.equals("")) {
            dialogConfirmView = new DialogConfirmView.Builder(getActivity()).setContent(getResources().getString(R.string.other_ok_tip)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                @Override
                public void onOKClick() {
                    SPUserInfoUtils.put(getActivity(), "ShoutingVolume", shoutVolume);
                    ConfigInfoModel configInfoModel = new ConfigInfoModel();
                    configInfoModel.setConfigItem("ShoutingVolume");
                    configInfoModel.setConfigValue(shoutVolume);
                    mvpPresenter.upConfigData(configInfoModel);
                    configInfoModel=null;

                    SPUserInfoUtils.put(getActivity(), "DispatchVolume", dispatchVolume);
                    ConfigInfoModel configInfoModel1 = new ConfigInfoModel();
                    configInfoModel1.setConfigItem("DispatchVolume");
                    configInfoModel1.setConfigValue(dispatchVolume);
                    mvpPresenter.upConfigData(configInfoModel1);
                    configInfoModel1=null;

                    toastShow(R.string.newspaper_ok);
                    dialogConfirmView.dismiss();
                }

                @Override
                public void onCancelClick() {
                    dialogConfirmView.dismiss();
                }
            }).build();
            dialogConfirmView.show();
        } else {
            toastShow("请先导入报站器资源.");
        }

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        dialogConfirmView=null;
//        RefWatcher refWatcher = AppApplication.getRefWatcher(getActivity());//1
//        refWatcher.watch(this);
    }
}
