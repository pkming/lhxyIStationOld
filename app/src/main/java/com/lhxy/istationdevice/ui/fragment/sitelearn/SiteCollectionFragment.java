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

public class SiteCollectionFragment extends MvpFragment<SiteLearnView, SiteLearnPresenter> implements SiteLearnView {

    private final String TAG = "SiteCollectionFragment";
    @Bind(R.id.butCollectionOperation)
    Button butCollectionOperation;
    @Bind(R.id.tvCollectionLineName)
    TextView tvCollectionLineName;
    @Bind(R.id.rbDirectionUpstream)
    RadioButton rbDirectionUpstream;
    @Bind(R.id.rbDirectionDown)
    RadioButton rbDirectionDown;
    @Bind(R.id.rgCollectionDirection)
    RadioGroup rgCollectionDirection;
    @Bind(R.id.tvCollectionSiteName)
    TextView tvCollectionSiteName;
    @Bind(R.id.tvSiteGpsTitle)
    TextView tvSiteGpsTitle;
    @Bind(R.id.tvLongitude)
    TextView tvLongitude;
    @Bind(R.id.vLineSite1)
    View vLineSite1;
    @Bind(R.id.tvLatitude)
    TextView tvLatitude;
    @Bind(R.id.vLineSite2)
    View vLineSite2;
    @Bind(R.id.tvSpeed)
    TextView tvSpeed;
    @Bind(R.id.vLineSite3)
    View vLineSite3;
    @Bind(R.id.tvAngle)
    TextView tvAngle;
    @Bind(R.id.tvCurrentGpsTitle)
    TextView tvCurrentGpsTitle;
    @Bind(R.id.tvCurrentLongitude)
    TextView tvCurrentLongitude;
    @Bind(R.id.vLineCurrent1)
    View vLineCurrent1;
    @Bind(R.id.tvCurrentLatitude)
    TextView tvCurrentLatitude;
    @Bind(R.id.vLineCurrent2)
    View vLineCurrent2;
    @Bind(R.id.tvCurrentSpeed)
    TextView tvCurrentSpeed;
    @Bind(R.id.vLineCurrent3)
    View vLineCurrent3;
    @Bind(R.id.tvCurrentAngle)
    TextView tvCurrentAngle;
    @Bind(R.id.tvCollectionOrderNumber)
    TextView tvCollectionOrderNumber;
    @Bind(R.id.tvAltitude)
    TextView tvAltitude;
    @Bind(R.id.tvCurrentAltitude)
    TextView tvCurrentAltitude;

    private SiteCollectionActivity siteCollectionActivity;

    private String busLineName = "";
    private String direction = "S";
    private List<LineNameModel> lineNameModelList = new ArrayList<LineNameModel>();
    private List<BusLineModel> busLineModelList = new ArrayList<BusLineModel>();
    private Dialog lineDialog = null;
    private WheelPicker lineWheelPicker = null;
    private List<String> lineWheelList = null;
    private Dialog siteDialog = null;
    private WheelPicker siteWheelPicker = null;
    private List<String> siteWheelList = null;
    private List<Integer> busNoWheelList = null;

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
        View view = inflater.inflate(R.layout.f_site_collection, container, false);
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
        rgCollectionDirection.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.rbDirectionUpstream:
                        direction = "S";
                        mvpPresenter.getSiteList(busLineName + "S");
                        break;
                    case R.id.rbDirectionDown:
                        direction = "X";
                        mvpPresenter.getSiteList(busLineName + "X");
                        break;
                }
            }
        });
        busLineName = (String) SPUserInfoUtils.get(getActivity(), SPUserInfoUtils.BUSDIRECTIONNAME, "");

        if (!"".equals(busLineName)) {
            if (busLineName.endsWith("S")) {
                direction = "S";
                busLineName = busLineName.substring(0, busLineName.length() - 1);
                rgCollectionDirection.check(R.id.rbDirectionUpstream);
            } else {
                direction = "X";
                busLineName = busLineName.substring(0, busLineName.length() - 1);
                rgCollectionDirection.check(R.id.rbDirectionDown);
            }
            ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_ffffff);
            tvCollectionLineName.setText(busLineName);
            tvCollectionLineName.setTextColor(csl);
//            mvpPresenter.getSiteList(busLineName + direction);//查询线路站点
        }
        mvpPresenter.getLineList();//查询线路名称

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
        }
    }

    @Override
    public void getSiteNameDataSuccess(List<BusLineModel> list) {
        if (list != null && list.size() > 0) {
            busLineModelList.clear();
            busLineModelList.addAll(list);
            initSiteWheelDialog(list);
        }
    }

    @Override
    public void getLineFRDataSuccess(List<BusLineFriendRemindModel> list) {

    }

    @Override
    public void operationDataSuccess() {
        if (busLineModelList.size() > siteWPCurrentIndex + 1) {
            //复盖之前经纬度
            BusLineModel busLineModel = busLineModelList.get(siteWPCurrentIndex);
            busLineModel.setLatitude(busLineModelTmp.getLatitude());
            busLineModel.setLongitude(busLineModelTmp.getLongitude());
            busLineModel.setSpeed(busLineModelTmp.getSpeed());
            busLineModel.setAngle(busLineModelTmp.getAngle());

            siteWPCurrentIndex++;
            BusLineModel busLineModel1 = busLineModelList.get(siteWPCurrentIndex);
            tvCollectionSiteName.setText(busLineModel1.getBusName());
            tvCollectionOrderNumber.setText(String.valueOf((busLineModel1.getBusNo() + 1)));
            setSiteLocation(busLineModel1);
        } else {
            if (direction.equals("S")) {
                direction = "X";
                rgCollectionDirection.check(R.id.rbDirectionDown);
            } else {
                direction = "S";
                rgCollectionDirection.check(R.id.rbDirectionUpstream);
            }
            mvpPresenter.getSiteList(busLineName + direction);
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
                    tvCollectionLineName.setText(busLineName);
                    tvCollectionLineName.setTextColor(csl);
                    rgCollectionDirection.check(R.id.rbDirectionUpstream);
                    direction = "S";
                    mvpPresenter.getSiteList(busLineName + "S");
                }
                lineDialog.dismiss();
            }
        });

        window.setContentView(view);
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);//设置横向全屏
        list = null;
    }

    /**
     * 站点选择器
     *
     * @param list
     */
    private void initSiteWheelDialog(List<BusLineModel> list) {
        siteDialog = new Dialog(getActivity(), R.style.wheelDialogStyle);
        siteDialog.setCanceledOnTouchOutside(true);
        siteDialog.setCancelable(true);
        Window window = siteDialog.getWindow();
        window.setGravity(Gravity.BOTTOM);
        window.setWindowAnimations(R.style.wheelDialogAnimation);
        View view = View.inflate(getActivity(), R.layout.dlg_wheel_picker, null);
        siteWheelPicker = (WheelPicker) view.findViewById(R.id.wPicker);
        ((TextView) view.findViewById(R.id.tvWheelTitle)).setText(getResources().getString(R.string.collection_site_name_wp_hint));
        if (siteWheelList == null) {
            siteWheelList = new ArrayList<>();
        }
        siteWheelList.clear();

        if (busNoWheelList == null) {
            busNoWheelList = new ArrayList<>();
        }
        busNoWheelList.clear();

        ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_ffffff);
        tvCollectionSiteName.setText(list.get(0).getBusName());
        tvCollectionSiteName.setTextColor(csl);
        tvCollectionOrderNumber.setText(String.valueOf((list.get(0).getBusNo() + 1)));
        setSiteLocation(list.get(0));
        for (BusLineModel busLineModel : list) {
            siteWheelList.add(busLineModel.getBusName());
            busNoWheelList.add(busLineModel.getBusNo());
        }

        siteWPCurrentIndex = 0;
        siteWheelPicker.setData(siteWheelList);
        ((TextView) view.findViewById(R.id.tvConfirm)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                siteWPCurrentIndex = siteWheelPicker.getCurrentItemPosition();
                ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_ffffff);
                tvCollectionSiteName.setText(siteWheelList.get(siteWPCurrentIndex));
                tvCollectionSiteName.setTextColor(csl);
                tvCollectionOrderNumber.setText(String.valueOf((busNoWheelList.get(siteWPCurrentIndex) + 1)));
                setSiteLocation(busLineModelList.get(siteWPCurrentIndex));
                siteDialog.dismiss();
            }
        });

        window.setContentView(view);
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);//设置横向全屏
    }

    private void setSiteLocation(BusLineModel busLineModel) {

        if (!JavaUtils.isEmpty(busLineModel.getLatitude())) {
            tvLatitude.setText(busLineModel.getLatitude());
        } else {
            tvLatitude.setText("0.0000");
        }

        if (!JavaUtils.isEmpty(busLineModel.getLongitude())) {
            tvLongitude.setText(busLineModel.getLongitude());
        } else {
            tvLongitude.setText("0.0000");
        }

        if (!JavaUtils.isEmpty(busLineModel.getSpeed())) {
            tvSpeed.setText(busLineModel.getSpeed() + " km/h");
        } else {
            tvSpeed.setText("0 km/h");
        }

        if (!JavaUtils.isEmpty(busLineModel.getAngle())) {
//            if (!busLineModel.getAngle().trim().equals("0")) {
            tvAngle.setText(busLineModel.getAngle());
//            } else {
//                tvAngle.setText("N");
//            }
        } else {
            tvAngle.setText("N");
        }

        if (!JavaUtils.isEmpty(busLineModel.getAltitude())) {
            tvAltitude.setText(busLineModel.getAltitude());
        } else {
            tvAltitude.setText("0");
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
    private int siteWPCurrentIndex = 0;
    private BusLineModel busLineModelTmp;

    @OnClick({R.id.butCollectionOperation, R.id.tvCollectionLineName, R.id.tvCollectionSiteName})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.butCollectionOperation:
                if (busLineModelList.size() == 0) {
                    toastShow(R.string.collection_tip);
                    return;
                }

                AlertDialog.Builder builer = new AlertDialog.Builder(getActivity());
                builer.setMessage(R.string.collection_dlg_msg);
                builer.setPositiveButton(R.string.confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        busLineModelTmp = busLineModelList.get(siteWPCurrentIndex);
                        busLineModelTmp.setSpeed(sSpeed);
                        busLineModelTmp.setLongitude(tvCurrentLongitude.getText().toString());
                        busLineModelTmp.setLatitude(tvCurrentLatitude.getText().toString());
                        busLineModelTmp.setAngle(sAngle);
                        busLineModelTmp.setAltitude(tvCurrentAltitude.getText().toString());
                        mvpPresenter.upSite(busLineModelTmp);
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
            case R.id.tvCollectionLineName:
                if (lineDialog != null) {
                    lineWheelPicker.setSelectedItemPosition(lineWPCurrentIndex);
                    lineWheelPicker.setSelectedItemPosition(lineWPCurrentIndex, true);
                    lineDialog.show();
                } else {
                    toastShow(R.string.collection_tip1);
                }
                break;
            case R.id.tvCollectionSiteName:
                if (siteDialog != null) {
                    siteWheelPicker.setSelectedItemPosition(siteWPCurrentIndex);
                    siteWheelPicker.setSelectedItemPosition(siteWPCurrentIndex, true);
                    siteDialog.show();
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
                        tvCurrentLatitude.setText(GPSMonitor.wszLatitude.substring(0, (GPSMonitor.wszLatitude.indexOf(".") + 5)));
                    } else {
                        tvCurrentLatitude.setText(GPSMonitor.wszLatitude);
                    }
                } else {
                    tvCurrentLatitude.setText(GPSMonitor.wszLatitude);
                }
            } else {
                tvCurrentLatitude.setText("0.0000");
            }

            if (!JavaUtils.isEmpty(GPSMonitor.wszLongitude)) {
                if (-1 != GPSMonitor.wszLongitude.indexOf(".")) {
                    if (GPSMonitor.wszLongitude.substring(GPSMonitor.wszLongitude.indexOf(".")).length() > 5) {
                        tvCurrentLongitude.setText(GPSMonitor.wszLongitude.substring(0, (GPSMonitor.wszLongitude.indexOf(".") + 5)));
                    } else {
                        tvCurrentLongitude.setText(GPSMonitor.wszLongitude);
                    }
                } else {
                    tvCurrentLongitude.setText(GPSMonitor.wszLongitude);
                }
            } else {
                tvCurrentLongitude.setText("0.0000");
            }

            if (!JavaUtils.isEmpty(GPSMonitor.wSpeed)) {
                sSpeed = String.valueOf((Double.valueOf(GPSMonitor.wSpeed) * 1.852));
                sSpeed = "" + Float.valueOf(sSpeed).intValue();
                tvCurrentSpeed.setText(sSpeed + " km/h");
            } else {
                sSpeed = "0";
                tvCurrentSpeed.setText("0 km/h");
            }

            if (!JavaUtils.isEmpty(GPSMonitor.wCourse)) {
                sAngle = GPSMonitor.wCourse;
                sAngle = "" + Float.valueOf(sAngle).intValue();
//                if (!sAngle.equals("0")) {
                tvCurrentAngle.setText(sAngle);
//                } else {
//                    tvCurrentAngle.setText("N");
//                }
            } else {
                sAngle = "N";
                tvCurrentAngle.setText("N");
            }

            if (!JavaUtils.isEmpty(GPSMonitor.wAltitude)) {
                tvCurrentAltitude.setText(GPSMonitor.wAltitude);
            } else {
                tvCurrentAltitude.setText("0");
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
        @Override
        public void run() {
            while (Running) {
                if (AppApplication.opd != null) {
                    String str = AppApplication.opd.readMes();
                    if (str.length() > 0) {
                        byte temp[] = new byte[str.length()];
                        temp = Function.StringToByte2(str, "GB2312");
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
        busLineModelList = null;
        lineDialog = null;
        lineWheelPicker = null;
        lineWheelList = null;
        siteDialog = null;
        siteWheelPicker = null;
        siteWheelList = null;
        busNoWheelList = null;
        gpsSerialPortResultListener = null;
    }
}
