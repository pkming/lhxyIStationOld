package com.lhxy.istationdevice.ui.fragment.systemsetup;

import android.app.Activity;
import android.os.Bundle;
import android.os.PowerManager;
import android.support.annotation.Nullable;
import android.text.InputType;
import android.text.method.DigitsKeyListener;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Switch;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.widget.CompanyEdittext;
import com.lhxy.istationdevice.common.widget.DialogConfirmView;
import com.lhxy.istationdevice.common.widget.DialogloadView;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModel;
import com.lhxy.istationdevice.mvp.MvpFragment;
import com.lhxy.istationdevice.mvp.basisset.BasisSetPresenter;
import com.lhxy.istationdevice.mvp.basisset.BasisSetView;
import com.lhxy.istationdevice.retrofit.request.RegisterReqBody;
import com.lhxy.istationdevice.ui.activity.BasicSetupActivity;

import butterknife.Bind;
import butterknife.ButterKnife;
import butterknife.OnClick;

/**
 * --
 * Created by 李凯 on 2018/1/26.
 */

public class NetworkSetupFragment extends MvpFragment<BasisSetView, BasisSetPresenter> implements BasisSetView<String> {

    private final String TAG = "NetworkSetupFragment";
    @Bind(R.id.etLongInterval)
    CompanyEdittext etLongInterval;
    @Bind(R.id.etAdwordsIP)
    EditText etAdwordsIP;
    @Bind(R.id.etAdwordsPort)
    EditText etAdwordsPort;
    @Bind(R.id.etAdwordsInterval)
    CompanyEdittext etAdwordsInterval;
    @Bind(R.id.butNetWorkAffirm)
    Button butNetWorkAffirm;
    @Bind(R.id.etDispatchID)
    EditText etDispatchID;
    @Bind(R.id.etDispatchIP)
    EditText etDispatchIP;
    @Bind(R.id.etDispatchPort)
    EditText etDispatchPort;
    @Bind(R.id.etInfoInterval)
    CompanyEdittext etInfoInterval;
    @Bind(R.id.etAdwordsID)
    EditText etAdwordsID;
    @Bind(R.id.spDispatch)
    Spinner spDispatch;
    @Bind(R.id.etAdwordsUser)
    EditText etAdwordsUser;
    @Bind(R.id.sAdwordsSwitch)
    Switch sAdwordsSwitch;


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
        View view = inflater.inflate(R.layout.f_network, container, false);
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


    private String protocol = "无";
    private String iNetAdvert = "是";

    @Override
    public void initView() {
        etAdwordsIP.setInputType(InputType.TYPE_CLASS_NUMBER);
        String digits = "0123456789.";
        etAdwordsIP.setKeyListener(DigitsKeyListener.getInstance(digits));

        String dispatchID = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetDispatchID", ""));
        etDispatchID.setText(dispatchID);

        //协议
        SpinnerAdapter protocolAdapter = ArrayAdapter.createFromResource(getActivity(), R.array.arrayprotocoldispatch, R.layout.spinner_item);
        ((ArrayAdapter) protocolAdapter).setDropDownViewResource(R.layout.dropdown_stytle);
        spDispatch.setAdapter(protocolAdapter);
        int count = protocolAdapter.getCount();
        protocol = (String) SPUserInfoUtils.get(getActivity(), "NetDispatchProtocol", "无");
        for (int i = 0; i < count; i++) {
            if (protocol.equals(protocolAdapter.getItem(i).toString())) {
                spDispatch.setSelection(i, true);
                break;
            }
        }
        spDispatch.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                protocol = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        String dispatchIP = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetDispatchIP", "211.154.159.34"));
        etDispatchIP.setText(dispatchIP.trim().length() > 0 ? dispatchIP : "39.104.66.194");
        String dispatchPort = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetDispatchPort", "7000"));
        etDispatchPort.setText(dispatchPort.trim().length() > 0 ? dispatchPort : "8081");
        String longInterval = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetDdispatchHeartbeatInterval", "5"));
        etLongInterval.setText(longInterval);
        String infoInterval = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetDispatchInfoInterval", "5"));
        etInfoInterval.setText(infoInterval);

        String advertID = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetAdvertID", ""));
        etAdwordsID.setText(advertID);
        String advertUser = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetAdvertUser", "admin"));
        etAdwordsUser.setText(advertUser);
        String advertIP = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetAdvertIP", "39.104.66.194"));
        etAdwordsIP.setText(advertIP.trim().length() > 0 ? advertIP : "39.104.66.194");
        String advertPort = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetAdvertPort", "8081"));
        etAdwordsPort.setText(advertPort.trim().length() > 0 ? advertPort : "8081");
        String adwordsInterval = String.valueOf(SPUserInfoUtils.get(getActivity(), "NetAdvertInterfaceInterval", "10"));
        etAdwordsInterval.setText(adwordsInterval);

        iNetAdvert = (String) SPUserInfoUtils.get(getActivity(), "IfNetAdvert", "否");
        if (iNetAdvert.trim().equals("是")) {
            sAdwordsSwitch.setChecked(true);
        } else {
            sAdwordsSwitch.setChecked(false);
        }

        sAdwordsSwitch.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            if (isChecked) {
                iNetAdvert = "是";
            } else {
                iNetAdvert = "否";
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

    private volatile DialogConfirmView dialogConfirmView;

    @OnClick(R.id.butNetWorkAffirm)
    public void onViewClicked() {
        if (JavaUtils.isEmpty(etLongInterval.getText()) || JavaUtils.isEmpty(etAdwordsIP.getText()) ||
                JavaUtils.isEmpty(etAdwordsPort.getText()) || JavaUtils.isEmpty(etAdwordsInterval.getText()) || JavaUtils.isEmpty(etDispatchIP.getText()) || JavaUtils.isEmpty(etDispatchPort.getText()) || JavaUtils.isEmpty(etInfoInterval.getText()) ) {
            toastShow(R.string.network_errer_tip);
            return;
        }

        String directionNameTmp = (String) SPUserInfoUtils.get(AppApplication.getInstance(), SPUserInfoUtils.BUSDIRECTIONNAME, "");
        if (directionNameTmp != null && !directionNameTmp.equals("")) {
            dialogConfirmView = new DialogConfirmView.Builder(getActivity()).setButOkTxt(getResources().getString(R.string.restart)).setContent(getResources().getString(R.string.network_dialog_tip)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                @Override
                public void onOKClick() {
                    SPUserInfoUtils.put(getActivity(), "NetDispatchID", etDispatchID.getText().toString());
                    ConfigInfoModel configInfoModel = new ConfigInfoModel();
                    configInfoModel.setConfigItem("NetDispatchID");
                    configInfoModel.setConfigValue(etDispatchID.getText().toString());
                    mvpPresenter.upConfigData(configInfoModel);

                    SPUserInfoUtils.put(getActivity(), "NetDispatchIP", etDispatchIP.getText().toString());
                    ConfigInfoModel configInfoModel1 = new ConfigInfoModel();
                    configInfoModel1.setConfigItem("NetDispatchIP");
                    configInfoModel1.setConfigValue(etDispatchIP.getText().toString());
                    mvpPresenter.upConfigData(configInfoModel1);

                    SPUserInfoUtils.put(getActivity(), "NetDispatchPort", etDispatchPort.getText().toString());
                    ConfigInfoModel configInfoModel2 = new ConfigInfoModel();
                    configInfoModel2.setConfigItem("NetDispatchPort");
                    configInfoModel2.setConfigValue(etDispatchPort.getText().toString());
                    mvpPresenter.upConfigData(configInfoModel2);

                    String strHeartbeatInterval = etLongInterval.getText().toString().substring(0, etLongInterval.getText().toString().trim().length() - 1);
                    SPUserInfoUtils.put(getActivity(), "NetDdispatchHeartbeatInterval", strHeartbeatInterval);
                    ConfigInfoModel configInfoModel3 = new ConfigInfoModel();
                    configInfoModel3.setConfigItem("NetDdispatchHeartbeatInterval");
                    configInfoModel3.setConfigValue(strHeartbeatInterval);
                    mvpPresenter.upConfigData(configInfoModel3);

                    String strInfoInterval = etInfoInterval.getText().toString().substring(0, etInfoInterval.getText().toString().trim().length() - 1);
                    SPUserInfoUtils.put(getActivity(), "NetDispatchInfoInterval", strInfoInterval);
                    ConfigInfoModel configInfoModel4 = new ConfigInfoModel();
                    configInfoModel4.setConfigItem("NetDispatchInfoInterval");
                    configInfoModel4.setConfigValue(strInfoInterval);
                    mvpPresenter.upConfigData(configInfoModel4);

                    SPUserInfoUtils.put(getActivity(), "NetDispatchProtocol", protocol);
                    ConfigInfoModel configInfoModel10 = new ConfigInfoModel();
                    configInfoModel10.setConfigItem("NetDispatchProtocol");
                    configInfoModel10.setConfigValue(protocol);
                    mvpPresenter.upConfigData(configInfoModel10);

                    if (protocol != null && !protocol.trim().equals("") && !protocol.trim().equals("无")) {
                        SPUserInfoUtils.put(getActivity(), "RS232-1Protocol", "无");
                        ConfigInfoModel configInfoModel9 = new ConfigInfoModel();
                        configInfoModel9.setConfigItem("RS232-1Protocol");
                        configInfoModel9.setConfigValue("无");
                        mvpPresenter.upConfigData(configInfoModel9);
                    }

                    boolean authorization = true;
                    if(iNetAdvert.equals("是")) {
                        if (!JavaUtils.isEmpty(etAdwordsID.getText().toString())) {
                            RegisterReqBody registerReqBody = new RegisterReqBody();
                            if (!((String) SPUserInfoUtils.get(getActivity(), "NetAdvertID", "")).equals(etAdwordsID.getText().toString())) {
                                registerReqBody.setIp(AndroidUtils.getIP());
                                registerReqBody.setKey(AndroidUtils.getMacAddress());
                                registerReqBody.setMac(AndroidUtils.getMacAddress());
                                registerReqBody.setOs("Android");
                                registerReqBody.setName(etAdwordsID.getText().toString());
                                registerReqBody.setUName(etAdwordsUser.getText().toString());
                                if (JavaUtils.isEmpty(etAdwordsUser.getText().toString())) {
                                    registerReqBody.setUName("admin");
                                }
                                authorization = false;
                                mvpPresenter.register(registerReqBody);
                            } else if (!((String) SPUserInfoUtils.get(getActivity(), "NetAdvertUser", "admin")).equals(etAdwordsUser.getText().toString())) {
                                registerReqBody.setIp(AndroidUtils.getIP());
                                registerReqBody.setKey(AndroidUtils.getMacAddress());
                                registerReqBody.setMac(AndroidUtils.getMacAddress());
                                registerReqBody.setOs("Android");
                                registerReqBody.setName(etAdwordsID.getText().toString());
                                registerReqBody.setUName(etAdwordsUser.getText().toString());
                                if (JavaUtils.isEmpty(etAdwordsUser.getText().toString())) {
                                    registerReqBody.setUName("admin");
                                }
                                authorization = false;
                                mvpPresenter.register(registerReqBody);
                            }
                        }
                    }

                    SPUserInfoUtils.put(getActivity(), "IfNetAdvert", iNetAdvert);
                    SPUserInfoUtils.put(getActivity(), "NetAdvertID", etAdwordsID.getText().toString());
                    SPUserInfoUtils.put(getActivity(), "NetAdvertUser", etAdwordsUser.getText().toString());
                    ConfigInfoModel configInfoModel5 = new ConfigInfoModel();
                    configInfoModel5.setConfigItem("IfNetAdvert");
                    configInfoModel5.setConfigValue(iNetAdvert);
                    mvpPresenter.upConfigData(configInfoModel5);

//                    ConfigInfoModel configInfoModel11 = new ConfigInfoModel();
//                    configInfoModel11.setConfigItem("NetAdvertID");
//                    configInfoModel11.setConfigValue(etAdwordsID.getText().toString());
//                    mvpPresenter.upConfigData(configInfoModel11);

                    ConfigInfoModel configInfoModel12 = new ConfigInfoModel();
                    configInfoModel12.setConfigItem("NetAdvertUser");
                    configInfoModel12.setConfigValue(etAdwordsUser.getText().toString());
                    mvpPresenter.upConfigData(configInfoModel12);

                    SPUserInfoUtils.put(getActivity(), "NetAdvertIP", etAdwordsIP.getText().toString());
                    ConfigInfoModel configInfoModel6 = new ConfigInfoModel();
                    configInfoModel6.setConfigItem("NetAdvertIP");
                    configInfoModel6.setConfigValue(etAdwordsIP.getText().toString());
                    mvpPresenter.upConfigData(configInfoModel6);

                    SPUserInfoUtils.put(getActivity(), "NetAdvertPort", etAdwordsPort.getText().toString());
                    ConfigInfoModel configInfoModel7 = new ConfigInfoModel();
                    configInfoModel7.setConfigItem("NetAdvertPort");
                    configInfoModel7.setConfigValue(etAdwordsPort.getText().toString());
                    mvpPresenter.upConfigData(configInfoModel7);

                    String strInterfaceInterval = etAdwordsInterval.getText().toString().substring(0, etAdwordsInterval.getText().toString().trim().length() - 1);
                    SPUserInfoUtils.put(getActivity(), "NetAdvertInterfaceInterval", strInterfaceInterval);
                    ConfigInfoModel configInfoModel8 = new ConfigInfoModel();
                    configInfoModel8.setConfigItem("NetAdvertInterfaceInterval");
                    configInfoModel8.setConfigValue(strInterfaceInterval);
                    mvpPresenter.upConfigData(configInfoModel8);
                    dialogConfirmView.dismiss();
                    if (authorization) {
                        new Thread() {
                            @Override
                            public void run() {
                                super.run();
                                try {
                                    Thread.sleep(1000);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                                getActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        PowerManager pManager = (PowerManager) getActivity().getSystemService(getActivity().POWER_SERVICE);
                                        pManager.reboot("重启");
                                    }
                                });

                            }
                        }.start();
                    }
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
    public void getDataSuccess(String s) {

    }

    @Override
    public void getDataFail(String msg) {

    }

    private DialogloadView dialogloadView;

    @Override
    public void showLoading(String msg) {
        dialogloadView = new DialogloadView(getActivity());
        dialogloadView.setTipTextView(msg);
        dialogloadView.show();
    }

    @Override
    public void hideLoading() {
        if (dialogloadView != null) {
            dialogloadView.dismiss();
            dialogloadView=null;
        }
    }

    @Override
    public void authorizationResult(int result, String msg) {
        if (result == 1) {
            SPUserInfoUtils.put(getActivity(), SPUserInfoUtils.ISAUTHORIZATION, true);
            toastShow(R.string.main_dlg_author_suss);

            new Thread() {
                @Override
                public void run() {
                    super.run();
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            PowerManager pManager = (PowerManager) getActivity().getSystemService(getActivity().POWER_SERVICE);
                            pManager.reboot("重启");
                        }
                    });

                }
            }.start();

        } else if (result == 0) {
            SPUserInfoUtils.put(getActivity(), SPUserInfoUtils.ISAUTHORIZATION, false);
            toastShow(R.string.main_dlg_author_errer_tip);
        } else {
            SPUserInfoUtils.put(getActivity(), SPUserInfoUtils.ISAUTHORIZATION, false);
            toastShow("code:" + result + ",msg:" + msg);
        }
    }

    @Override
    public void showLoading() {

    }

    @Override
    public void onDestroy() {
        super.onDestroy();

//        RefWatcher refWatcher = AppApplication.getRefWatcher(getActivity());//1
//        refWatcher.watch(this);
    }
}
