package com.lhxy.istationdevice.ui.fragment.systemsetup;

import android.app.Activity;
import android.os.Bundle;
import android.os.PowerManager;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;

import com.lhxy.istationdevice.AppApplication;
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

public class SerialPortSetupFragment extends MvpFragment<BasisSetView, BasisSetPresenter> implements BasisSetView<String> {

    private final String TAG = "SerialPortSetupFragment";
    @Bind(R.id.butPortAffirm)
    Button butPortAffirm;
    @Bind(R.id.rlPortAffirm)
    RelativeLayout rlPortAffirm;
    @Bind(R.id.spPortBaud2321)
    Spinner spPortBaud2321;
    @Bind(R.id.spPortProtocol2321)
    Spinner spPortProtocol2321;
    @Bind(R.id.spPortBaud2322)
    Spinner spPortBaud2322;
    @Bind(R.id.spPortProtocol2322)
    Spinner spPortProtocol2322;
    @Bind(R.id.spPortBaud485)
    Spinner spPortBaud485;
    @Bind(R.id.spPortProtocol485)
    Spinner spPortProtocol485;
    @Bind(R.id.spPortProtocol)
    Spinner spPortProtocol;
    @Bind(R.id.spPortNumber1)
    Spinner spPortNumber1;
    @Bind(R.id.rbTxtType)
    RadioButton rbTxtType;
    @Bind(R.id.rbHexType)
    RadioButton rbHexType;
    @Bind(R.id.rgDataType)
    RadioGroup rgDataType;
    @Bind(R.id.butSend)
    Button butSend;
    @Bind(R.id.etPortData)
    EditText etPortData;

    private BasicSetupActivity basicSetupActivity;
    private int dataType = 0;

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
        View view = inflater.inflate(R.layout.f_serial_port, container, false);
        ButterKnife.bind(this, view);
        Log.d(TAG, "onCreateView()");
        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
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

        //串口RS232-1 波特率
        SpinnerAdapter portBaudAdapter2321 = ArrayAdapter.createFromResource(getActivity(), R.array.arraybaud, R.layout.spinner_item);
        ((ArrayAdapter) portBaudAdapter2321).setDropDownViewResource(R.layout.dropdown_stytle);
        spPortBaud2321.setAdapter(portBaudAdapter2321);
        int count = portBaudAdapter2321.getCount();
        portBaud2321 = (String) SPUserInfoUtils.get(getActivity(), "RS232-1Baud", "9600");
        for (int i = 0; i < count; i++) {
            if (portBaud2321.equals(portBaudAdapter2321.getItem(i).toString())) {
                spPortBaud2321.setSelection(i, true);
                break;
            }
        }

        //串口RS232-1 协议
        SpinnerAdapter portProtocolAdapter2321 = ArrayAdapter.createFromResource(getActivity(), R.array.arrayprotocol232, R.layout.spinner_item);
        ((ArrayAdapter) portProtocolAdapter2321).setDropDownViewResource(R.layout.dropdown_stytle);
        spPortProtocol2321.setAdapter(portProtocolAdapter2321);
        count = portProtocolAdapter2321.getCount();
        portProtocol2321 = (String) SPUserInfoUtils.get(getActivity(), "RS232-1Protocol", "无");
        for (int i = 0; i < count; i++) {
            if (portProtocol2321.equals(portProtocolAdapter2321.getItem(i).toString())) {
                spPortProtocol2321.setSelection(i, true);
                break;
            }
        }

        //串口RS232-2 协议
        SpinnerAdapter portProtocolAdapter2322 = ArrayAdapter.createFromResource(getActivity(), R.array.arrayprotocol232, R.layout.spinner_item);
        ((ArrayAdapter) portProtocolAdapter2322).setDropDownViewResource(R.layout.dropdown_stytle);
        spPortProtocol2322.setAdapter(portProtocolAdapter2322);
        count = portProtocolAdapter2322.getCount();
        portProtocol2322 = (String) SPUserInfoUtils.get(getActivity(), "RS232-2Protocol", "无");
        for (int i = 0; i < count; i++) {
            if (portProtocol2322.equals(portProtocolAdapter2322.getItem(i).toString())) {
                spPortProtocol2322.setSelection(i, true);
                break;
            }
        }

        //串口RS232-2 波特率
        SpinnerAdapter portBaudAdapter2322 = ArrayAdapter.createFromResource(getActivity(), R.array.arraybaud, R.layout.spinner_item);
        ((ArrayAdapter) portBaudAdapter2322).setDropDownViewResource(R.layout.dropdown_stytle);
        spPortBaud2322.setAdapter(portBaudAdapter2322);
        count = portBaudAdapter2322.getCount();
        portBaud2322 = (String) SPUserInfoUtils.get(getActivity(), "RS232-2Baud", "9600");
        for (int i = 0; i < count; i++) {
            if (portBaud2322.equals(portBaudAdapter2322.getItem(i).toString())) {
                spPortBaud2322.setSelection(i, true);
                break;
            }
        }

        //串口RS485 协议
        SpinnerAdapter portProtocolAdapter485 = ArrayAdapter.createFromResource(getActivity(), R.array.arrayprotocoltype, R.layout.spinner_item);
        ((ArrayAdapter) portProtocolAdapter485).setDropDownViewResource(R.layout.dropdown_stytle);
        spPortProtocol485.setAdapter(portProtocolAdapter485);
        count = portProtocolAdapter485.getCount();
        portProtocol485 = (String) SPUserInfoUtils.get(getActivity(), "RS485Protocol", "无");
        for (int i = 0; i < count; i++) {
            if (portProtocol485.equals(portProtocolAdapter485.getItem(i).toString())) {
                spPortProtocol485.setSelection(i, true);
                break;
            }
        }

        //串口RS485 波特率
        SpinnerAdapter portBaudAdapter485 = ArrayAdapter.createFromResource(getActivity(), R.array.arraybaud, R.layout.spinner_item);
        ((ArrayAdapter) portBaudAdapter485).setDropDownViewResource(R.layout.dropdown_stytle);
        spPortBaud485.setAdapter(portBaudAdapter485);
        count = portBaudAdapter485.getCount();
        portBaud485 = (String) SPUserInfoUtils.get(getActivity(), "RS485Baud", "9600");
        for (int i = 0; i < count; i++) {
            if (portBaud485.equals(portBaudAdapter485.getItem(i).toString())) {
                spPortBaud485.setSelection(i, true);
                break;
            }
        }

        initEvent();

//        SpinnerAdapter portProtocolAdapter = spPortProtocol.getAdapter();
//        count = portProtocolAdapter.getCount();
//        String protocolType = (String) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.PROTOCOLTYPE, "");
//        for (int i = 0; i < count; i++) {
//            if (protocolType.equals(portProtocolAdapter.getItem(i).toString())) {
//                spPortProtocol.setSelection(i, true);
//                break;
//            }
//        }

//        if ((boolean) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.IPORTINTERFACE485, false)) {
//            cbInterface485.setChecked(true);
//        } else {
//            cbInterface485.setChecked(false);
//        }

//        if ((boolean) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.ISERIALPORTSWITCH, false)) {
//            vMask1.setVisibility(View.VISIBLE);
//            vMask2.setVisibility(View.VISIBLE);
//            vMask3.setVisibility(View.VISIBLE);
//            vMask4.setVisibility(View.VISIBLE);
//            openSerialPort();
//        } else {
//            vMask1.setVisibility(View.GONE);
//            vMask2.setVisibility(View.GONE);
//            vMask3.setVisibility(View.GONE);
//            vMask4.setVisibility(View.GONE);
//            closeSerialPort();
//        }

    }

    private String portProtocol2321 = "无";
    private String portBaud2321 = "9600";
    private String portProtocol2322 = "无";
    private String portBaud2322 = "9600";
    private String portProtocol485 = "无";
    private String portBaud485 = "9600";

    private void initEvent() {

        spPortProtocol2321.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                portProtocol2321 = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        spPortBaud2321.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                portBaud2321 = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spPortProtocol2322.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                portProtocol2322 = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        spPortBaud2322.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                portBaud2322 = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spPortProtocol485.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                portProtocol485 = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        spPortBaud485.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                portBaud485 = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

//        spPortProtocol.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                SPUserInfoUtils.put(getActivity(), SPUserInfoUtils.PROTOCOLTYPE, parent.getItemAtPosition(position).toString());
//            }
//
//            @Override
//            public void onNothingSelected(AdapterView<?> parent) {
//
//            }
//        });

        rgDataType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.rbTxtType:
                        dataType = 0;
                        break;
                    case R.id.rbHexType:
                        dataType = 1;
                        break;
                }
            }
        });
    }

    private volatile DialogConfirmView dialogConfirmView;

    @OnClick({R.id.butPortAffirm, R.id.butSend})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.butPortAffirm:
                String directionNameTmp = (String) SPUserInfoUtils.get(AppApplication.getInstance(), SPUserInfoUtils.BUSDIRECTIONNAME, "");
                if (directionNameTmp != null && !directionNameTmp.equals("")) {
                    dialogConfirmView = new DialogConfirmView.Builder(getActivity()).setButOkTxt(getResources().getString(R.string.restart)).setContent(getResources().getString(R.string.port_ok_tip)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                        @Override
                        public void onOKClick() {
                            SPUserInfoUtils.put(getActivity(), "RS232-1Protocol", portProtocol2321);
                            ConfigInfoModel configInfoModel = new ConfigInfoModel();
                            configInfoModel.setConfigItem("RS232-1Protocol");
                            configInfoModel.setConfigValue(portProtocol2321);
                            mvpPresenter.upConfigData(configInfoModel);
                            configInfoModel=null;

                            if (!portProtocol2321.trim().equals("") && !portProtocol2321.trim().equals("无")) {
                                SPUserInfoUtils.put(getActivity(), "NetDispatchProtocol", "无");
                                ConfigInfoModel configInfoModel1 = new ConfigInfoModel();
                                configInfoModel1.setConfigItem("NetDispatchProtocol");
                                configInfoModel1.setConfigValue("无");
                                mvpPresenter.upConfigData(configInfoModel1);
                                configInfoModel1=null;
                            }

                            SPUserInfoUtils.put(getActivity(), "RS232-1Baud", portBaud2321);
                            ConfigInfoModel configInfoModel2 = new ConfigInfoModel();
                            configInfoModel2.setConfigItem("RS232-1Baud");
                            configInfoModel2.setConfigValue(portBaud2321);
                            mvpPresenter.upConfigData(configInfoModel2);
                            configInfoModel2=null;

                            SPUserInfoUtils.put(getActivity(), "RS232-2Protocol", portProtocol2322);
                            ConfigInfoModel configInfoModel3 = new ConfigInfoModel();
                            configInfoModel3.setConfigItem("RS232-2Protocol");
                            configInfoModel3.setConfigValue(portProtocol2322);
                            mvpPresenter.upConfigData(configInfoModel3);
                            configInfoModel3=null;

                            SPUserInfoUtils.put(getActivity(), "RS232-2Baud", portBaud2322);
                            ConfigInfoModel configInfoModel4 = new ConfigInfoModel();
                            configInfoModel4.setConfigItem("RS232-2Baud");
                            configInfoModel4.setConfigValue(portBaud2322);
                            mvpPresenter.upConfigData(configInfoModel4);
                            configInfoModel4=null;

                            SPUserInfoUtils.put(getActivity(), "RS485Protocol", portProtocol485);
                            ConfigInfoModel configInfoModel5 = new ConfigInfoModel();
                            configInfoModel5.setConfigItem("RS485Protocol");
                            configInfoModel5.setConfigValue(portProtocol485);
                            mvpPresenter.upConfigData(configInfoModel5);
                            configInfoModel5=null;

                            SPUserInfoUtils.put(getActivity(), "RS485Baud", portBaud485);
                            ConfigInfoModel configInfoModel6 = new ConfigInfoModel();
                            configInfoModel6.setConfigItem("RS485Baud");
                            configInfoModel6.setConfigValue(portBaud485);
                            mvpPresenter.upConfigData(configInfoModel6);
                            configInfoModel6=null;

                            toastShow(R.string.port_ok);
                            dialogConfirmView.dismiss();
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

                        @Override
                        public void onCancelClick() {
                            dialogConfirmView.dismiss();
                        }
                    }).build();
                    dialogConfirmView.show();
                } else {
                    toastShow("请先导入报站器资源.");
                }
                break;
            case R.id.butSend:
                break;
        }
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
    public void onDestroyView() {
        super.onDestroyView();
        mvpPresenter.detachView();
        ButterKnife.unbind(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        dialogConfirmView=null;
//        RefWatcher refWatcher = AppApplication.getRefWatcher(getActivity());//1
//        refWatcher.watch(this);
    }


}
