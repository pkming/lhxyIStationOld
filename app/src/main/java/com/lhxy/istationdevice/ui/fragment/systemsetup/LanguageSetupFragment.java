package com.lhxy.istationdevice.ui.fragment.systemsetup;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.language.SPUtil;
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

public class LanguageSetupFragment extends MvpFragment<BasisSetView, BasisSetPresenter> implements BasisSetView<String> {

    private final String TAG = "LanguageSetupFragment";
    @Bind(R.id.rb_radio_language_ch)
    RadioButton rbRadioLanguageCh;
    @Bind(R.id.rb_radio_language_en)
    RadioButton rbRadioLanguageEn;
    @Bind(R.id.rg_radio_language)
    RadioGroup rgRadioLanguage;
    @Bind(R.id.rb_radio_language_auto)
    RadioButton rbRadioLanguageAuto;
    @Bind(R.id.butAffirm)
    Button butAffirm;
    @Bind(R.id.rb_radio_language_tr)
    RadioButton rbRadioLanguageTr;
    @Bind(R.id.rb_radio_language_ko)
    RadioButton rbRadioLanguageKo;

    private BasicSetupActivity basicSetupActivity;
    private String seleLanguage = "0";

    @TargetApi(23)
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BasicSetupActivity) {
            basicSetupActivity = (BasicSetupActivity) context;
        }
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            if (activity instanceof BasicSetupActivity) {
                basicSetupActivity = (BasicSetupActivity) activity;
            }
        }
    }

    @Override
    public void onCreate(Bundle savedIntanceState) {
        super.onCreate(savedIntanceState);
        Log.d(TAG, "onCreate()");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.f_language, container, false);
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
        seleLanguage = "" + SPUtil.getInstance(getActivity()).getSelectLanguage();
        switch (Integer.valueOf(seleLanguage)) {
            case 0:
                rgRadioLanguage.check(R.id.rb_radio_language_auto);
                break;
            case 1:
                rgRadioLanguage.check(R.id.rb_radio_language_ch);
            case 2:
                rgRadioLanguage.check(R.id.rb_radio_language_tr);
                break;
            case 3:
                rgRadioLanguage.check(R.id.rb_radio_language_en);
                break;
            case 4:
                rgRadioLanguage.check(R.id.rb_radio_language_ko);
                break;
            case 5:
                rgRadioLanguage.check(R.id.rb_radio_language_es);
                break;
        }

        rgRadioLanguage.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup grou, int checkedId) {
                switch (checkedId) {
                    case R.id.rb_radio_language_auto:
                        seleLanguage = "" + 0;
                        break;
                    case R.id.rb_radio_language_ch:
                        seleLanguage = "" + 1;
                        break;
                    case R.id.rb_radio_language_tr:
                        seleLanguage = "" + 2;
                        break;
                    case R.id.rb_radio_language_en:
                        seleLanguage = "" + 3;
                        break;
                    case R.id.rb_radio_language_ko:
                        seleLanguage = "" + 4;
                        break;
                    case R.id.rb_radio_language_es:
                        seleLanguage = "" + 5;
                        break;
                }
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
            dialogConfirmView = new DialogConfirmView.Builder(getActivity()).setContent(getResources().getString(R.string.language_tip)).setButOkTxt(getResources().getString(R.string.restart)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                @Override
                public void onOKClick() {
                    SPUtil.getInstance(getActivity()).saveLanguage(seleLanguage);
                    ConfigInfoModel configInfoModel = new ConfigInfoModel();
                    configInfoModel.setConfigItem("LanguageSettings");
                    configInfoModel.setConfigValue(seleLanguage);
                    mvpPresenter.upConfigData(configInfoModel);
                    configInfoModel=null;
                    dialogConfirmView.dismiss();
                    PowerManager pManager = (PowerManager) getActivity().getSystemService(getActivity().POWER_SERVICE);
                    pManager.reboot("重启");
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
