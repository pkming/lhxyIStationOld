package com.lhxy.istationdevice.ui.fragment.sitelearn;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import com.aigestudio.wheelpicker.WheelPicker;
import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.gps.Function;
import com.lhxy.istationdevice.gps.GPSMonitor;
import com.lhxy.istationdevice.gps.GPSSerialPortResultListener;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;
import com.lhxy.istationdevice.mvp.MvpFragment;
import com.lhxy.istationdevice.mvp.busset.LineNameModel;
import com.lhxy.istationdevice.mvp.sitelearn.SiteLearnPresenter;
import com.lhxy.istationdevice.mvp.sitelearn.SiteLearnView;
import com.lhxy.istationdevice.ui.activity.SiteCollectionActivity;

import java.util.ArrayList;
import java.util.List;

import butterknife.Bind;
import butterknife.ButterKnife;
import butterknife.OnClick;

/**
 * --
 * Created by 李凯 on 2018/1/26.
 */

public class OtherCollectionFragment extends MvpFragment<SiteLearnView, SiteLearnPresenter> implements SiteLearnView {

    private final String TAG = "OtherCollectionFragment";
    @Bind(R.id.butCollectionOtherOperation)
    Button butCollectionOtherOperation;
    @Bind(R.id.tvCollectionOtherLineName)
    TextView tvCollectionOtherLineName;
    @Bind(R.id.rbOtherDirectionUpstream)
    RadioButton rbOtherDirectionUpstream;
    @Bind(R.id.rbOtherDirectionDown)
    RadioButton rbOtherDirectionDown;
    @Bind(R.id.rgCollectionOtherDirection)
    RadioGroup rgCollectionOtherDirection;
    @Bind(R.id.tvCollectionOtherSiteName)
    TextView tvCollectionOtherSiteName;
    @Bind(R.id.tvOtherSiteGpsTitle)
    TextView tvOtherSiteGpsTitle;
    @Bind(R.id.tvOtherLongitude)
    TextView tvOtherLongitude;
    @Bind(R.id.vOtherLineSite1)
    View vOtherLineSite1;
    @Bind(R.id.tvOtherLatitude)
    TextView tvOtherLatitude;
    @Bind(R.id.vOtherLineSite2)
    View vOtherLineSite2;
    @Bind(R.id.tvOtherSpeed)
    TextView tvOtherSpeed;
    @Bind(R.id.vOtherLineSite3)
    View vOtherLineSite3;
    @Bind(R.id.tvOtherAngle)
    TextView tvOtherAngle;
    @Bind(R.id.tvOtherCurrentGpsTitle)
    TextView tvOtherCurrentGpsTitle;
    @Bind(R.id.tvOtherCurrentLongitude)
    TextView tvOtherCurrentLongitude;
    @Bind(R.id.vOtherLineCurrent1)
    View vOtherLineCurrent1;
    @Bind(R.id.tvOtherCurrentLatitude)
    TextView tvOtherCurrentLatitude;
    @Bind(R.id.vOtherLineCurrent2)
    View vOtherLineCurrent2;
    @Bind(R.id.tvOtherCurrentSpeed)
    TextView tvOtherCurrentSpeed;
    @Bind(R.id.vOtherLineCurrent3)
    View vOtherLineCurrent3;
    @Bind(R.id.tvOtherCurrentAngle)
    TextView tvOtherCurrentAngle;
    @Bind(R.id.tvCollectionOtherOrderNumber)
    TextView tvCollectionOtherOrderNumber;
    @Bind(R.id.tvOtherAltitude)
    TextView tvOtherAltitude;
    @Bind(R.id.tvOtherCurrentAltitude)
    TextView tvOtherCurrentAltitude;

    private SiteCollectionActivity siteCollectionActivity;

    private String busLineName = "";
    private String direction = "S";
    private List<LineNameModel> lineNameModelList = new ArrayList<LineNameModel>();
    private List<BusLineFriendRemindModel> busLineFriendRemindModels = new ArrayList<BusLineFriendRemindModel>();
    private Dialog lineDialog = null;
    private WheelPicker lineWheelPicker = null;
    private List<String> lineWheelList = null;
    private Dialog attributeDialog = null;
    private WheelPicker attributeWheelPicker = null;
    private List<String> attributeWheelList = null;
    private List<Integer> busFRNoWheelList = null;

    boolean Running = true;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (activity instanceof SiteCollectionActivity) {
            siteCollectionActivity = (SiteCollectionActivity) activity;
        }

    }

    @Override
    public void onCreate(Bundle savedIntanceState) {
        super.onCreate(savedIntanceState);
        Log.d(TAG, "onCreate()");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.f_other_collection, container, false);
        ButterKnife.bind(this, view);
        Log.d(TAG, "onCreateView()");
        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated()");
    }

    @Override
    public void onStart() {
        super.onStart();
        openGPSPort();
    }

    @Override
    public void onStop() {
        super.onStop();
        Running = false;
    }

    @Override
    public void onPause() {
        super.onPause();
        Running = false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Running = false;
        siteCollectionActivity = null;
        ButterKnife.unbind(this);
    }

    @Override
    public void setPresenter(Object presenter) {

    }

    @Override
    protected SiteLearnPresenter createPresenter() {
        return new SiteLearnPresenter(this);
    }

    @Override
    public void initView() {
        rgCollectionOtherDirection.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.rbOtherDirectionUpstream:
                        direction = "S";
                        mvpPresenter.getLineFRList(busLineName + "S");
                        break;
                    case R.id.rbOtherDirectionDown:
                        direction = "X";
                        mvpPresenter.getLineFRList(busLineName + "X");
                        break;
                }
            }
        });

        busLineName = (String) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.BUSDIRECTIONNAME, "");
        if (!"".equals(busLineName)) {
            if (busLineName.endsWith("S")) {
                direction = "S";
                busLineName = busLineName.substring(0, busLineName.length() - 1);
                rgCollectionOtherDirection.check(R.id.rbOtherDirectionUpstream);
            } else {
                direction = "X";
                busLineName = busLineName.substring(0, busLineName.length() - 1);
                rgCollectionOtherDirection.check(R.id.rbOtherDirectionDown);
            }

            ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_ffffff);
            tvCollectionOtherLineName.setText(busLineName);
            tvCollectionOtherLineName.setTextColor(csl);
//            mvpPresenter.getLineFRList(busLineName + direction);//查询线路站点属性
        }
        mvpPresenter.getLineList();//请求线路名称数据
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
    public void getLineNameDataSuccess(List<LineNameModel> list) {
        if (list != null && list.size() > 0) {
            lineNameModelList.clear();
            lineNameModelList.addAll(list);
            initLineWheelDialog(list);
            list = null;
        }
    }

    @Override
    public void getSiteNameDataSuccess(List<BusLineModel> list) {

    }

    @Override
    public void getLineFRDataSuccess(List<BusLineFriendRemindModel> list) {
        if (list != null && list.size() > 0) {
            busLineFriendRemindModels.clear();
            busLineFriendRemindModels.addAll(list);
            initAttributeWheelDialog(list);
            list.clear();
            list = null;
        }
    }

    @Override
    public void operationDataSuccess() {
        if (busLineFriendRemindModels.size() > attributeWPCurrentIndex + 1) {
            //复盖之前经纬度
            BusLineFriendRemindModel busLineFriendRemindModel = busLineFriendRemindModels.get(attributeWPCurrentIndex);
            busLineFriendRemindModel.setLatitude(busLineFriendRemindModelTmp.getLatitude());
            busLineFriendRemindModel.setLongitude(busLineFriendRemindModelTmp.getLongitude());
//            busLineFriendRemindModel.setSpeed(busLineFriendRemindModelTmp.getSpeed());
//            busLineFriendRemindModel.setAngle(busLineFriendRemindModelTmp.getAngle());

            attributeWPCurrentIndex++;
            BusLineFriendRemindModel busLineFriendRemindModel1 = busLineFriendRemindModels.get(attributeWPCurrentIndex);
            tvCollectionOtherSiteName.setText(busLineFriendRemindModel1.getFrVoice());
            tvCollectionOtherOrderNumber.setText(String.valueOf((busLineFriendRemindModel1.getFrNo() + 1)));
            setLineFRLocation(busLineFriendRemindModel1);
        } else {
            if (direction.equals("S")) {
                direction = "X";
                rgCollectionOtherDirection.check(R.id.rbOtherDirectionDown);
            } else {
                direction = "S";
                rgCollectionOtherDirection.check(R.id.rbOtherDirectionUpstream);
            }
            mvpPresenter.getLineFRList(busLineName + direction);
        }
    }

    /**
     * 线路选择器
     *
     * @param list
     */
    private void initLineWheelDialog(List<LineNameModel> list) {
        lineDialog = new Dialog(getActivity(), R.style.wheelDialogStyle);
        lineDialog.setCanceledOnTouchOutside(true);
        lineDialog.setCancelable(true);
        Window window = lineDialog.getWindow();
        window.setGravity(Gravity.BOTTOM);
        window.setWindowAnimations(R.style.wheelDialogAnimation);
        View view = View.inflate(getActivity(), R.layout.dlg_wheel_picker, null);
        lineWheelPicker = (WheelPicker) view.findViewById(R.id.wPicker);
        ((TextView) view.findViewById(R.id.tvWheelTitle)).setText(getResources().getString(R.string.collection_line_wp_hint));
        lineWheelList = new ArrayList<>();
        int n = 0;
        for (LineNameModel lineNameModel : list) {
            if (!"".equals(busLineName) && busLineName.equals(lineNameModel.getBusName())) {
                lineWheelPicker.setSelectedItemPosition(n);
                lineWPCurrentIndex = n;
            }
            lineWheelList.add(lineNameModel.getBusName());
            n++;
        }

        lineWheelPicker.setData(lineWheelList);

        ((TextView) view.findViewById(R.id.tvConfirm)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (lineWPCurrentIndex != lineWheelPicker.getCurrentItemPosition()) {
                    lineWPCurrentIndex = lineWheelPicker.getCurrentItemPosition();
                    busLineName = lineWheelList.get(lineWPCurrentIndex);
                    ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_ffffff);
                    tvCollectionOtherLineName.setText(busLineName);
                    tvCollectionOtherLineName.setTextColor(csl);
                    rgCollectionOtherDirection.check(R.id.rbOtherDirectionUpstream);
                    direction = "S";
                    mvpPresenter.getLineFRList(busLineName + "S");
                }
                lineDialog.dismiss();
            }
        });

        window.setContentView(view);
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);//设置横向全屏
    }

    /**
     * 站点属性选择器
     */
    private void initAttributeWheelDialog(List<BusLineFriendRemindModel> list) {
        attributeDialog = new Dialog(getActivity(), R.style.wheelDialogStyle);
        attributeDialog.setCanceledOnTouchOutside(true);
        attributeDialog.setCancelable(true);
        Window window = attributeDialog.getWindow();
        window.setGravity(Gravity.BOTTOM);
        window.setWindowAnimations(R.style.wheelDialogAnimation);
        View view = View.inflate(getActivity(), R.layout.dlg_wheel_picker, null);
        attributeWheelPicker = (WheelPicker) view.findViewById(R.id.wPicker);
        ((TextView) view.findViewById(R.id.tvWheelTitle)).setText(getResources().getString(R.string.collection_attribute_wp_hint));
        if (attributeWheelList == null) {
            attributeWheelList = new ArrayList<>();
        }
        attributeWheelList.clear();

        if (busFRNoWheelList == null) {
            busFRNoWheelList = new ArrayList<>();
        }
        busFRNoWheelList.clear();

        ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_ffffff);
        tvCollectionOtherSiteName.setText(list.get(0).getFrVoice());
        tvCollectionOtherSiteName.setTextColor(csl);
        tvCollectionOtherOrderNumber.setText(String.valueOf((list.get(0).getFrNo() + 1)));
        setLineFRLocation(list.get(0));
        for (BusLineFriendRemindModel busLineFriendRemindModel : list) {
            attributeWheelList.add(busLineFriendRemindModel.getFrVoice());
            busFRNoWheelList.add(busLineFriendRemindModel.getFrNo());
        }

        attributeWPCurrentIndex = 0;
        attributeWheelPicker.setData(attributeWheelList);
        ((TextView) view.findViewById(R.id.tvConfirm)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attributeWPCurrentIndex = attributeWheelPicker.getCurrentItemPosition();
                ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_ffffff);
                tvCollectionOtherSiteName.setText(attributeWheelList.get(attributeWPCurrentIndex));
                tvCollectionOtherSiteName.setTextColor(csl);
                tvCollectionOtherOrderNumber.setText(String.valueOf((busFRNoWheelList.get(attributeWPCurrentIndex) + 1)));
                setLineFRLocation(busLineFriendRemindModels.get(attributeWPCurrentIndex));
                attributeDialog.dismiss();
            }
        });

        window.setContentView(view);
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);//设置横向全屏
    }

    private void setLineFRLocation(BusLineFriendRemindModel busLineFriendRemindModel) {
//        tvOtherLatitude.setText(busLineFriendRemindModel.getLatitude());
//        tvOtherLongitude.setText(busLineFriendRemindModel.getLongitude());

        if (!JavaUtils.isEmpty(busLineFriendRemindModel.getLatitude())) {
            tvOtherLatitude.setText(busLineFriendRemindModel.getLatitude());
        } else {
            tvOtherLatitude.setText("0.0000");
        }

        if (!JavaUtils.isEmpty(busLineFriendRemindModel.getLongitude())) {
            tvOtherLongitude.setText(busLineFriendRemindModel.getLongitude());
        } else {
            tvOtherLongitude.setText("0.0000");
        }

        if (!JavaUtils.isEmpty(busLineFriendRemindModel.getAngle())) {
            tvOtherAngle.setText(busLineFriendRemindModel.getAngle());
        } else {
            tvOtherAngle.setText("N");
        }

        if (!JavaUtils.isEmpty(busLineFriendRemindModel.getAltitude())) {
            tvOtherAltitude.setText(busLineFriendRemindModel.getAltitude());
        } else {
            tvOtherAltitude.setText("0");
        }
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

    private int lineWPCurrentIndex = 0;
    private int attributeWPCurrentIndex = 0;
    private BusLineFriendRemindModel busLineFriendRemindModelTmp;

    @OnClick({R.id.butCollectionOtherOperation, R.id.tvCollectionOtherLineName, R.id.tvCollectionOtherSiteName})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.butCollectionOtherOperation:
                if (busLineFriendRemindModels.size() == 0) {
                    toastShow(R.string.collection_tip);
                    return;
                }

                AlertDialog.Builder builer = new AlertDialog.Builder(getActivity());
                builer.setMessage(R.string.collection_dlg_msg);
                builer.setPositiveButton(R.string.confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        busLineFriendRemindModelTmp = busLineFriendRemindModels.get(attributeWPCurrentIndex);
//                        busLineFriendRemindModelTmp.setSpeed(sSpeed);
                        busLineFriendRemindModelTmp.setLongitude(tvOtherCurrentLongitude.getText().toString());
                        busLineFriendRemindModelTmp.setLatitude(tvOtherCurrentLatitude.getText().toString());
                        busLineFriendRemindModelTmp.setAngle(sAngle);
                        busLineFriendRemindModelTmp.setAltitude(tvOtherCurrentAltitude.getText().toString());
                        mvpPresenter.upLineFR(busLineFriendRemindModelTmp);
                    }
                });
                //当点取消按钮时不做任何举动
                builer.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();

                    }
                });
                AlertDialog dialog = builer.create();
                dialog.show();
                break;
            case R.id.tvCollectionOtherLineName:
                if (lineDialog != null) {
                    lineWheelPicker.setSelectedItemPosition(lineWPCurrentIndex);
                    lineWheelPicker.setSelectedItemPosition(lineWPCurrentIndex, true);
                    lineDialog.show();
                } else {
                    toastShow(R.string.collection_tip1);
                }
                break;
            case R.id.tvCollectionOtherSiteName:
                if (attributeDialog != null) {
                    attributeWheelPicker.setSelectedItemPosition(attributeWPCurrentIndex);
                    attributeWheelPicker.setSelectedItemPosition(attributeWPCurrentIndex, true);
                    attributeDialog.show();
                } else {
                    toastShow(R.string.collection_tip2);
                }
                break;
        }
    }

    private String sSpeed = "0";
    private String sAngle = "N";

    private void updateLocationView() {
        if (GPSMonitor.bValidData && Running) {
            if (!JavaUtils.isEmpty(GPSMonitor.wszLatitude)) {
                if (-1 != GPSMonitor.wszLatitude.indexOf(".")) {
                    if (GPSMonitor.wszLatitude.substring(GPSMonitor.wszLatitude.indexOf(".")).length() > 5) {
                        tvOtherCurrentLatitude.setText(GPSMonitor.wszLatitude.substring(0, (GPSMonitor.wszLatitude.indexOf(".") + 5)));
                    } else {
                        tvOtherCurrentLatitude.setText(GPSMonitor.wszLatitude);
                    }
                } else {
                    tvOtherCurrentLatitude.setText(GPSMonitor.wszLatitude);
                }
            } else {
                tvOtherCurrentLatitude.setText("0.0000");
            }

            if (!JavaUtils.isEmpty(GPSMonitor.wszLongitude)) {
                if (-1 != GPSMonitor.wszLongitude.indexOf(".")) {
                    if (GPSMonitor.wszLongitude.substring(GPSMonitor.wszLongitude.indexOf(".")).length() > 5) {
                        tvOtherCurrentLongitude.setText(GPSMonitor.wszLongitude.substring(0, (GPSMonitor.wszLongitude.indexOf(".") + 5)));
                    } else {
                        tvOtherCurrentLongitude.setText(GPSMonitor.wszLongitude);
                    }
                } else {
                    tvOtherCurrentLongitude.setText(GPSMonitor.wszLongitude);
                }
            } else {
                tvOtherCurrentLongitude.setText("0.0000");
            }

            if (!JavaUtils.isEmpty(GPSMonitor.wSpeed)) {
                sSpeed = String.valueOf((Double.valueOf(GPSMonitor.wSpeed) * 1.852));
                tvOtherCurrentSpeed.setText(Float.valueOf(sSpeed).intValue() + " km/h");
            } else {
                sSpeed = "0";
                tvOtherCurrentSpeed.setText("0 km/h");
            }

            if (!JavaUtils.isEmpty(GPSMonitor.wCourse)) {
                sAngle = GPSMonitor.wCourse;
                tvOtherCurrentAngle.setText(String.valueOf(Float.valueOf(sAngle).intValue()));
            } else {
                sAngle = "N";
                tvOtherCurrentAngle.setText("N");
            }

            if (!JavaUtils.isEmpty(GPSMonitor.wAltitude)) {
                tvOtherCurrentAltitude.setText(GPSMonitor.wAltitude);
            } else {
                tvOtherCurrentAltitude.setText("0");
            }

        }
    }

    private GPSThread gpsThread;
    /**
     * 打开串口，GPS的
     */
    private void openGPSPort() {
        if (gpsThread != null) {
            Running = false;
            try {
                gpsThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            gpsThread = null;
        }
        Running = true;
        gpsThread = new GPSThread();
        gpsThread.start();
    }

    class GPSThread extends Thread {
        byte temp[] = null;

        @Override
        public void run() {
            while (Running) {
                if (AppApplication.opd != null) {
                    String str = AppApplication.opd.readMes();
                    if (str.length() > 0) {
                        temp = null;
                        temp = new byte[str.length()];
                        temp = Function.StringToByte2(str, "GB2312");

                        Log.e(TAG, str);
                        GPSMonitor.getPortData(temp, temp.length, gpsSerialPortResultListener);
                    }
                }
            }
        }
    }

    private GPSSerialPortResultListener gpsSerialPortResultListener = new GPSSerialPortResultListener() {
        @Override
        public void onSuccessResult() {
            if (siteCollectionActivity != null) {
                if (AppApplication.findActivity(siteCollectionActivity.getClass()) != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            updateLocationView();
                        }
                    });
                }
            }
        }

        @Override
        public void onFailResult() {

        }
    };

    @Override
    public void onDestroy() {
        super.onDestroy();
        release();
//        RefWatcher refWatcher = AppApplication.getRefWatcher(getActivity());//1
//        refWatcher.watch(this);
    }

    private void release() {
        lineNameModelList = null;
        busLineFriendRemindModels = null;
        lineDialog = null;
        lineWheelPicker = null;
        lineWheelList = null;
        attributeDialog = null;
        attributeWheelPicker = null;
        attributeWheelList = null;
        busFRNoWheelList = null;
        gpsSerialPortResultListener = null;
    }
}
