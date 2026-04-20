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
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.Switch;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.widget.DialogConfirmView;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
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

public class NewspaperSetupFragment extends MvpFragment<BasisSetView, BasisSetPresenter> implements BasisSetView<String> {

    private final String TAG = "NewspaperSetupFragment";
    @Bind(R.id.sbInnerVolume)
    SeekBar sbInnerVolume;
    @Bind(R.id.sbOutsideVolume)
    SeekBar sbOutsideVolume;
    @Bind(R.id.rbUpAndDown)
    RadioButton rbUpAndDown;
    @Bind(R.id.rbLoopLine)
    RadioButton rbLoopLine;
    @Bind(R.id.rbAntiReverse)
    RadioButton rbAntiReverse;
    @Bind(R.id.rgLineProperty)
    RadioGroup rgLineProperty;
    @Bind(R.id.sBroadcastDialect)
    Switch sBroadcastDialect;
    @Bind(R.id.sBroadcastEnglish)
    Switch sBroadcastEnglish;
    @Bind(R.id.sExternalSound)
    Switch sExternalSound;
    @Bind(R.id.sNowTime)
    Switch sNowTime;
    @Bind(R.id.sOpenSpeeding)
    Switch sOpenSpeeding;
    @Bind(R.id.butAffirm)
    Button butAffirm;
    @Bind(R.id.rlAffirm)
    RelativeLayout rlAffirm;
    @Bind(R.id.sAngle)
    Switch sAngle;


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
        View view = inflater.inflate(R.layout.f_newspaper_setup, container, false);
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
        basicSetupActivity=null;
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
        innerVolume = (String) SPUserInfoUtils.get(getActivity(), "InnerVolume", "7");
        sbInnerVolume.setProgress(Integer.valueOf(innerVolume));
        outsideVolume = (String) SPUserInfoUtils.get(getActivity(), "ExternalVolume", "7");
        sbOutsideVolume.setProgress(Integer.valueOf(outsideVolume));

        iAngle = (String) SPUserInfoUtils.get(getActivity(), "IfAngle", "否");
        if (iAngle.trim().equals("是")) {
            sAngle.setChecked(true);
        } else {
            sAngle.setChecked(false);
        }

        iExternalSound = (String) SPUserInfoUtils.get(getActivity(), "IfSound", "否");
        if (iExternalSound.trim().equals("是")) {
            sExternalSound.setChecked(true);
        } else {
            sExternalSound.setChecked(false);
        }

        iBroadcastDialect = (String) SPUserInfoUtils.get(getActivity(), "IfDialect", "否");
        if (iBroadcastDialect.trim().equals("是")) {
            sBroadcastDialect.setChecked(true);
        } else {
            sBroadcastDialect.setChecked(false);
        }

        iBroadcastEnglish = (String) SPUserInfoUtils.get(getActivity(), "IfEnglish", "否");
        if (iBroadcastEnglish.trim().equals("是")) {
            sBroadcastEnglish.setChecked(true);
        } else {
            sBroadcastEnglish.setChecked(false);
        }

        iOpenSpeeding = (String) SPUserInfoUtils.get(getActivity(), "IfSpeed", "否");
        if (iOpenSpeeding.trim().equals("是")) {
            sOpenSpeeding.setChecked(true);
        } else {
            sOpenSpeeding.setChecked(false);
        }

        iNowTime = (String) SPUserInfoUtils.get(getActivity(), "IfIntegralPoint", "否");
        if (iNowTime.trim().equals("是")) {
            sNowTime.setChecked(true);
        } else {
            sNowTime.setChecked(false);
        }

        this.lineProperty = (int) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.LINEATTRIBUTE, 1);
        switch (lineProperty) {
            case 1:
                rgLineProperty.check(R.id.rbUpAndDown);
                break;
            case 2:
                rgLineProperty.check(R.id.rbLoopLine);
                break;
            case 3:
                rgLineProperty.check(R.id.rbAntiReverse);
                break;
        }

        initEvent();
    }

    private int lineProperty = 0;
    private String innerVolume = "";
    private String outsideVolume = "";
    private int stationSpeech = 0;

    private String iAngle = "";//是否开角度
    private String iExternalSound = "";//是否开外音
    private String iBroadcastDialect = "";//是否播报方言
    private String iBroadcastEnglish = "";//是否播报英文
    private String iNowTime = "";//是否整点播报
    private String iOpenSpeeding = "";//是否报超速音

    private void initEvent() {

        sbInnerVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                innerVolume = String.valueOf(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        sbOutsideVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                outsideVolume = String.valueOf(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        sAngle.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            if (isChecked) {
                iAngle = "是";
            } else {
                iAngle = "否";
            }
        });

        sExternalSound.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            if (isChecked) {
                iExternalSound = "是";
            } else {
                iExternalSound = "否";
            }
        });

        sBroadcastDialect.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            if (isChecked) {
                iBroadcastDialect = "是";
            } else {
                iBroadcastDialect = "否";
            }
        });

        sBroadcastEnglish.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            if (isChecked) {
                iBroadcastEnglish = "是";
            } else {
                iBroadcastEnglish = "否";

            }
        });

        sOpenSpeeding.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            if (isChecked) {
                iOpenSpeeding = "是";
            } else {
                iOpenSpeeding = "否";
            }
        });

        sNowTime.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            if (isChecked) {
                iNowTime = "是";
            } else {
                iNowTime = "否";
            }
        });


        rgLineProperty.setOnCheckedChangeListener((RadioGroup group, int checkedId) -> {
            switch (checkedId) {
                case R.id.rbUpAndDown:
                    lineProperty = 1;
                    break;
                case R.id.rbLoopLine:
                    lineProperty = 2;
                    break;
                case R.id.rbAntiReverse:
                    lineProperty = 3;
                    break;
            }
        });

//        rgDirectionChoice.setOnCheckedChangeListener((RadioGroup group, int checkedId) -> {
//            switch (checkedId) {
//                case R.id.rbUpstream:
//                    SPUserInfoUtils.put(getActivity(), SPUserInfoUtils.DIRECTIONCHOICE, 1);
//                    break;
//                case R.id.rbDown:
//                    SPUserInfoUtils.put(getActivity(), SPUserInfoUtils.DIRECTIONCHOICE, 2);
//                    break;
//            }
//        });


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
            dialogConfirmView = new DialogConfirmView.Builder(getActivity()).setContent(getResources().getString(R.string.newspaper_ok_tip)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                @Override
                public void onOKClick() {

                    SPUserInfoUtils.put(getActivity(), SPUserInfoUtils.LINEATTRIBUTE, lineProperty);
                    BusLineInfoModel busLineInfoModel = new BusLineInfoModel();
                    busLineInfoModel.setAttribute(lineProperty);
                    busLineInfoModel.setLineName((String) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.BUSLINENAME,""));
                    mvpPresenter.upBusLineInfoModel(busLineInfoModel);
                    busLineInfoModel=null;

                    SPUserInfoUtils.put(getActivity(), "InnerVolume", innerVolume);
                    ConfigInfoModel configInfoModel6 = new ConfigInfoModel();
                    configInfoModel6.setConfigItem("InnerVolume");
                    configInfoModel6.setConfigValue(innerVolume);
                    mvpPresenter.upConfigData(configInfoModel6);
                    configInfoModel6=null;

                    SPUserInfoUtils.put(getActivity(), "ExternalVolume", outsideVolume);
                    ConfigInfoModel configInfoModel7 = new ConfigInfoModel();
                    configInfoModel7.setConfigItem("ExternalVolume");
                    configInfoModel7.setConfigValue(outsideVolume);
                    mvpPresenter.upConfigData(configInfoModel7);
                    configInfoModel7=null;

                    SPUserInfoUtils.put(getActivity(), "IfAngle", iAngle);
                    ConfigInfoModel configInfoModel5 = new ConfigInfoModel();
                    configInfoModel5.setConfigItem("IfAngle");
                    configInfoModel5.setConfigValue(iAngle);
                    mvpPresenter.upConfigData(configInfoModel5);
                    configInfoModel5=null;

                    SPUserInfoUtils.put(getActivity(), "IfSound", iExternalSound);
                    ConfigInfoModel configInfoModel = new ConfigInfoModel();
                    configInfoModel.setConfigItem("IfSound");
                    configInfoModel.setConfigValue(iExternalSound);
                    mvpPresenter.upConfigData(configInfoModel);
                    configInfoModel=null;

                    SPUserInfoUtils.put(getActivity(), "IfDialect", iBroadcastDialect);
                    ConfigInfoModel configInfoModel1 = new ConfigInfoModel();
                    configInfoModel1.setConfigItem("IfDialect");
                    configInfoModel1.setConfigValue(iBroadcastDialect);
                    mvpPresenter.upConfigData(configInfoModel1);
                    configInfoModel1=null;

                    SPUserInfoUtils.put(getActivity(), "IfEnglish", iBroadcastEnglish);
                    ConfigInfoModel configInfoModel2 = new ConfigInfoModel();
                    configInfoModel2.setConfigItem("IfEnglish");
                    configInfoModel2.setConfigValue(iBroadcastEnglish);
                    mvpPresenter.upConfigData(configInfoModel2);
                    configInfoModel2=null;

                    SPUserInfoUtils.put(getActivity(), "IfSpeed", iOpenSpeeding);
                    ConfigInfoModel configInfoModel3 = new ConfigInfoModel();
                    configInfoModel3.setConfigItem("IfSpeed");
                    configInfoModel3.setConfigValue(iOpenSpeeding);
                    mvpPresenter.upConfigData(configInfoModel3);
                    configInfoModel3=null;

                    SPUserInfoUtils.put(getActivity(), "IfIntegralPoint", iNowTime);
                    ConfigInfoModel configInfoModel4 = new ConfigInfoModel();
                    configInfoModel4.setConfigItem("IfIntegralPoint");
                    configInfoModel4.setConfigValue(iNowTime);
                    mvpPresenter.upConfigData(configInfoModel4);
                    configInfoModel4=null;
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
//        RefWatcher refWatcher = AppApplication.getRefWatcher(getActivity());//1
//        refWatcher.watch(this);
    }
}
