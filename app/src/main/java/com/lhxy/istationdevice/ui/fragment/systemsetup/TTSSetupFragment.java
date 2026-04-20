package com.lhxy.istationdevice.ui.fragment.systemsetup;

import android.app.Activity;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Switch;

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

public class TTSSetupFragment extends MvpFragment<BasisSetView, BasisSetPresenter> implements BasisSetView<String> {

    private final String TAG = "TTSSetupFragment";
    @Bind(R.id.sTTS)
    Switch sTTS;
    @Bind(R.id.sbTTSInnerVolume)
    SeekBar sbTTSInnerVolume;
    @Bind(R.id.sbTTSOutsideVolume)
    SeekBar sbTTSOutsideVolume;
    @Bind(R.id.butAffirm)
    Button butAffirm;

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
        View view = inflater.inflate(R.layout.f_tts_setup, container, false);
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

    private String ttsSWITCH = "否";
    private String ttsInnerVolume = "7";
    private String ttsOutsideVolume = "7";

    @Override
    public void initView() {
        ttsInnerVolume = (String) SPUserInfoUtils.get(getActivity(), "TTSInnerVolume", "7");
        sbTTSInnerVolume.setProgress(Integer.valueOf(ttsInnerVolume));
        ttsOutsideVolume = (String) SPUserInfoUtils.get(getActivity(), "TTSExternalVolume", "7");
        sbTTSOutsideVolume.setProgress(Integer.valueOf(ttsOutsideVolume));

        ttsSWITCH = (String) SPUserInfoUtils.get(getActivity(), "IfTTSReportStation", "否");
        if (ttsSWITCH.trim().equals("是")) {
            sTTS.setChecked(true);
        } else {
            sTTS.setChecked(false);
        }

        initEvent();
    }

    private void initEvent() {
        sTTS.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            if (isChecked) {
                ttsSWITCH = "是";
            } else {
                ttsSWITCH = "否";
            }
        });

        sbTTSInnerVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                ttsInnerVolume = String.valueOf(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        sbTTSOutsideVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                ttsOutsideVolume = String.valueOf(progress);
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

    private DialogConfirmView dialogConfirmView;

    @OnClick(R.id.butAffirm)
    public void onViewClicked() {
        String directionNameTmp = (String) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.BUSDIRECTIONNAME, "");
        if (directionNameTmp != null && !directionNameTmp.equals("")) {
            dialogConfirmView = new DialogConfirmView.Builder(getActivity()).setContent(getResources().getString(R.string.tts_ok_tip)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                @Override
                public void onOKClick() {
                    SPUserInfoUtils.put(getActivity(), "TTSInnerVolume", ttsInnerVolume);
                    ConfigInfoModel configInfoModel = new ConfigInfoModel();
                    configInfoModel.setConfigItem("TTSInnerVolume");
                    configInfoModel.setConfigValue(ttsInnerVolume);
                    mvpPresenter.upConfigData(configInfoModel);
                    configInfoModel=null;

                    SPUserInfoUtils.put(getActivity(), "TTSExternalVolume", ttsOutsideVolume);
                    ConfigInfoModel configInfoModel1 = new ConfigInfoModel();
                    configInfoModel1.setConfigItem("TTSExternalVolume");
                    configInfoModel1.setConfigValue(ttsOutsideVolume);
                    mvpPresenter.upConfigData(configInfoModel1);
                    configInfoModel1=null;

                    SPUserInfoUtils.put(getActivity(), "IfTTSReportStation", ttsSWITCH);
                    ConfigInfoModel configInfoModel2 = new ConfigInfoModel();
                    configInfoModel2.setConfigItem("IfTTSReportStation");
                    configInfoModel2.setConfigValue(ttsSWITCH);
                    mvpPresenter.upConfigData(configInfoModel2);
                    configInfoModel2=null;

                    toastShow(R.string.tts_ok);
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
