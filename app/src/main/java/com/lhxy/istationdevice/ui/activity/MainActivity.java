package com.lhxy.istationdevice.ui.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.ImageFormat;
import android.hardware.Camera;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.PowerManager;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.Html;
import android.util.Log;
import android.view.KeyEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.Constants;
import com.lhxy.istationdevice.common.service.GSMPhoneStatListener;
import com.lhxy.istationdevice.common.service.NetWorkReceiver;
import com.lhxy.istationdevice.common.service.NetWorkStateReceiver;
import com.lhxy.istationdevice.common.service.SDStateReceiver;
import com.lhxy.istationdevice.common.service.advert.AdvertPlatformService;
import com.lhxy.istationdevice.common.service.download.ResourcesDownLoadService;
import com.lhxy.istationdevice.common.service.ftp.FTPDownloadService;
import com.lhxy.istationdevice.common.service.upapp.UpAppService;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.FileUtils;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.common.utils.language.SPUtil;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.common.widget.DialogAuthorizationView;
import com.lhxy.istationdevice.common.widget.DialogSingleView;
import com.lhxy.istationdevice.common.widget.DialogloadView;
import com.lhxy.istationdevice.common.widget.MarqueeTextView;
import com.lhxy.istationdevice.common.widget.tts.ICallBack;
import com.lhxy.istationdevice.common.widget.tts.SystemTTS;
import com.lhxy.istationdevice.gps.Function;
import com.lhxy.istationdevice.gps.GPSMonitor;
import com.lhxy.istationdevice.gps.GPSSerialPortResultListener;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;
import com.lhxy.istationdevice.greendao.gen.DownLoadFTPModel;
import com.lhxy.istationdevice.greendao.gen.DownLoadFTPModelDao;
import com.lhxy.istationdevice.greendao.gen.ReportInfoModel;
import com.lhxy.istationdevice.mvp.MvpActivity;
import com.lhxy.istationdevice.mvp.main.GPSOperationParam;
import com.lhxy.istationdevice.mvp.main.GPSReportStationResult;
import com.lhxy.istationdevice.mvp.main.MainAuxiliary;
import com.lhxy.istationdevice.mvp.main.MainPresenter;
import com.lhxy.istationdevice.mvp.main.MainView;
import com.lhxy.istationdevice.mvp.main.VoicePlayOperationParam;
import com.lhxy.istationdevice.retrofit.request.RegisterReqBody;
import com.lhxy.istationdevice.serialport.DVRProtocol;
import com.lhxy.istationdevice.serialport.NiKeProtocol;
import com.lhxy.istationdevice.serialport.ProtocolResult;
import com.lhxy.istationdevice.serialport.SerialPortManager;
import com.lhxy.istationdevice.socket.SocketManage;
import com.lhxy.istationdevice.socket.request.Generate808ReqPackage;
import com.lhxy.istationdevice.socket.request.GenerateAL808ReqPackage;
import com.lhxy.istationdevice.socket.request.GenerateReqPackage;
import com.lhxydrv.lhxy_rfid.lhxy_rfid;
import com.softwinner.Gpio;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android_serialport_api.ComBean;
import android_serialport_api.SerialHelper;
import butterknife.Bind;
import butterknife.ButterKnife;
import butterknife.OnClick;
import hcjy.ggx.SerialInterfaceAssistant.OpenDevs;

public class MainActivity extends MvpActivity<MainView, MainPresenter> implements MainView {

    private final String TAG = "MainActivity";
    @Bind(R.id.tvToolbarLeft)
    TextView tvToolbarLeft;
    @Bind(R.id.tvToolbarTitle)
    TextView tvToolbarTitle;
    @Bind(R.id.tvCMS)
    TextView tvCMS;
    @Bind(R.id.tvDVR)
    TextView tvDVR;
    @Bind(R.id.tv4G)
    TextView tv4G;
    @Bind(R.id.tvWifi)
    TextView tvWifi;
    @Bind(R.id.tvLocationGps)
    TextView tvLocationGps;
    @Bind(R.id.lyToolbarRight)
    LinearLayout lyToolbarRight;
    @Bind(R.id.rlToolbar)
    LinearLayout rlToolbar;
    @Bind(R.id.butNewspaperStation)
    Button butNewspaperStation;
    @Bind(R.id.butRepeat)
    Button butRepeat;
    @Bind(R.id.butSwitch)
    Button butSwitch;
    @Bind(R.id.butKeyboard)
    Button butKeyboard;
    @Bind(R.id.butCease)
    Button butCease;
    @Bind(R.id.butVideo)
    Button butVideo;
    @Bind(R.id.butMenu)
    Button butMenu;
    @Bind(R.id.rlOperation)
    LinearLayout rlOperation;
    @Bind(R.id.butNumberF1)
    Button butNumberF1;
    @Bind(R.id.butNumberF3)
    Button butNumberF3;
    @Bind(R.id.butNumberF5)
    Button butNumberF5;
    @Bind(R.id.butNumberF7)
    Button butNumberF7;
    @Bind(R.id.butNumberF9)
    Button butNumberF9;
    @Bind(R.id.butMainUp)
    Button butMainUp;
    @Bind(R.id.butMainMsg)
    Button butMainMsg;
    @Bind(R.id.butNumberF2)
    Button butNumberF2;
    @Bind(R.id.butNumberF4)
    Button butNumberF4;
    @Bind(R.id.butNumberF6)
    Button butNumberF6;
    @Bind(R.id.butNumberF8)
    Button butNumberF8;
    @Bind(R.id.butNumberF0)
    Button butNumberF0;
    @Bind(R.id.butMainDown)
    Button butMainDown;
    @Bind(R.id.butMainQuery)
    Button butMainQuery;
    @Bind(R.id.butESC)
    Button butESC;
    @Bind(R.id.lyNumberkeyboard)
    LinearLayout lyNumberkeyboard;
    @Bind(R.id.tvDatetime)
    TextClock tvDatetime;
    @Bind(R.id.tvSpeedLimit)
    TextView tvSpeedLimit;
    @Bind(R.id.tvMileage)
    TextView tvMileage;
    @Bind(R.id.rlSpeedLimit)
    RelativeLayout rlSpeedLimit;
    @Bind(R.id.tvLineName)
    TextView tvLineName;
    @Bind(R.id.tvLineDirection)
    TextView tvLineDirection;
    @Bind(R.id.rlLineInfo)
    RelativeLayout rlLineInfo;
    @Bind(R.id.tvHomeNextStation)
    TextView tvHomeNextStation;
    @Bind(R.id.tvEndBus)
    TextView tvEndBus;
    @Bind(R.id.lySwitchInfo)
    RelativeLayout lySwitchInfo;
    @Bind(R.id.lyBusIcon)
    LinearLayout lyBusIcon;
    @Bind(R.id.lyLine)
    LinearLayout lyLine;
    @Bind(R.id.tvPlannedTime1)
    TextView tvPlannedTime1;
    @Bind(R.id.tvPlannedTime2)
    TextView tvPlannedTime2;
    @Bind(R.id.tvPlannedTime3)
    TextView tvPlannedTime3;
    @Bind(R.id.lyPlannedTime)
    LinearLayout lyPlannedTime;
    @Bind(R.id.tvDriver)
    TextView tvDriver;
    @Bind(R.id.lyVideoImage)
    LinearLayout lyVideoImage;
    @Bind(R.id.tvShouting)
    TextView tvShouting;
    @Bind(R.id.tvLineNO)
    TextView tvLineNO;
    @Bind(R.id.tvLanState)
    TextView tvLanState;
    @Bind(R.id.lyVideoInfo)
    RelativeLayout lyVideoInfo;
    @Bind(R.id.tvVideoMileage)
    TextView tvVideoMileage;
    @Bind(R.id.tvVideoSpeedLimit)
    TextView tvVideoSpeedLimit;
    @Bind(R.id.tvInfoTips)
    TextView tvInfoTips;
    @Bind(R.id.tvSatellites)
    TextView tvSatellites;
    //    @Bind(R.id.surfaceViewMittertor)
//    SurfaceView surfaceViewMittertor;
//    @Bind(R.id.surfaceViewBackingup)
//    SurfaceView surfaceViewBackingup;
    @Bind(R.id.rlHomeNextStationName)
    RelativeLayout rlHomeNextStationName;
    @Bind(R.id.rlEndBusName)
    RelativeLayout rlEndBusName;

    private SDStateReceiver sdStateReceiver;
    private boolean isFirstPage = true;
    private int currentStation = 0;//当前站点序号
    private boolean isNextStation = false;//是否出站 false:进站 true:出站
    private MainAuxiliary mainAuxiliary = new MainAuxiliary();
    private SerialPortManager serialPortManager = new SerialPortManager();
    private boolean isSwitchLine = false;//切换线路
    private boolean isLineDataLoad = false;//线路数据加载
    private String protocolType;
    private SystemTTS systemTTS;
    private AudioManager audioManager;
    private String dispatchProtocol = "";
    private String ttsSwitch = "否";

    private String firstLineNumber;//前线路编号
    private int firstDirection;//前方向 1:上行 2:下行
    private int switchType = 1;//切换类型，01手动切换；02平台下发命令切换

    private Intent intentAdvertPlatform = null;
    private ServiceConnection connAdvertPlatform = new ServiceConnection() {

        @Override
        public void onServiceDisconnected(ComponentName name) {
            // TODO Auto-generated method stub
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            // TODO Auto-generated method stub
        }
    };

    private Intent intentResDownLoad = null;
    private ServiceConnection connResDownLoad = new ServiceConnection() {

        @Override
        public void onServiceDisconnected(ComponentName name) {
            // TODO Auto-generated method stub
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            // TODO Auto-generated method stub
        }
    };

    private Intent intentUpApp = null;
    private ServiceConnection connUpApp = new ServiceConnection() {

        @Override
        public void onServiceDisconnected(ComponentName name) {
            // TODO Auto-generated method stub
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            // TODO Auto-generated method stub
        }
    };

    private Intent intentFTPDownLoad = null;
    private ServiceConnection connFTPDownLoad = new ServiceConnection() {

        @Override
        public void onServiceDisconnected(ComponentName name) {
            // TODO Auto-generated method stub
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            // TODO Auto-generated method stub
        }
    };

    private MsgReceiver msgReceiver;

    /**
     * 广播接收器
     *
     * @author len
     */
    public class MsgReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {

            int operation = intent.getIntExtra("operation", 0);
            LogUtils.d("MsgReceiver", "Time:" + System.currentTimeMillis() + ",operation:" + operation);
            switch (operation) {//0:正在处理公交下载资源 1:公交下载资源处理完成 2:apk下载处理完成
                case 0:
                    Running = false;
                    break;
                case 1:
                    new Thread() {
                        @Override
                        public void run() {
                            super.run();
                            try {
                                Thread.sleep(1000);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    PowerManager pManager = (PowerManager) getSystemService(POWER_SERVICE);
                                    pManager.reboot("重启");
                                }
                            });
                        }
                    }.start();
//                    refreshBus();
//                    openGPSPort();
                    break;
                case 2://app开始完成
                    try {
                        PackageManager packageManager = getPackageManager();
                        Intent intentReboot = packageManager.getLaunchIntentForPackage("com.lhxy.rebootk80");
                        int seleLanguage = SPUtil.getInstance(AppApplication.getContext()).getSelectLanguage();
                        if (seleLanguage > 2) {
                            seleLanguage = 3;
                        }
                        intent.putExtra("seleLanguage", "" + seleLanguage);
                        startActivity(intentReboot);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    hideLoading();
                    if (intentUpApp != null) {
                        unbindService(connUpApp);
                        intentUpApp = null;
                    }
                    break;
                case 3://app下载问题
                    if (intentUpApp != null) {
                        unbindService(connUpApp);
                        intentUpApp = null;
                    }
                    hideLoading();
                    break;
                case 4://app开始下载
//                    tvToolbarLeft.setText(R.string.main_upapp_tip);
//                    tvToolbarLeft.setTextColor(getResources().getColor(R.color.c_f1ff2d));
//                    showLoading("系统检测到新版本程序,正在更新,请勿操作!");
                    break;
                case 5://开始解析更新资源
                    closeResDownLoadService();
                    break;
                case 6://结束解析更新资源
                    startResDownLoadService();
                    break;
                case 11://bus下载结束
                    tvInfoTips.setText("");
                    break;

                case 9://结束Ftp下载服务
                    closeFTPDownloadService();
                    tvInfoTips.setText("");
                    if (intentUpApp != null) {
                        unbindService(connUpApp);
                        intentUpApp = null;
                    }
                    hideLoading();
                    if (String.valueOf(SPUserInfoUtils.get(getApplication(), "IfNetAdvert", "否")).trim().equals("是")) {
                        if (intentAdvertPlatform == null) {
                            startAdvertPlatformService();
                        }
                        if (intentResDownLoad == null) {
                            startResDownLoadService();
                        }
                    }
                    break;
                case 12://下载apk进度
                    int processMsg = intent.getIntExtra("operationmsg", 0);
                    tvInfoTips.setText("正在下载K80升级文件,下载进度：" + processMsg + "%");
                    break;
                case 13://bus下载进度
                    int processMsg1 = intent.getIntExtra("operationmsg", 0);
                    tvInfoTips.setText("正在下载SourceFile文件,下载进度：" + processMsg1 + "%");
                    break;
            }

        }
    }

    @OnClick({R.id.butNewspaperStation, R.id.butRepeat, R.id.butSwitch, R.id.butCease, R.id.butVideo, R.id.butMenu, R.id.butKeyboard, R.id.butESC, R.id.butNumberF1, R.id.butNumberF3, R.id.butNumberF5, R.id.butNumberF7, R.id.butNumberF9, R.id.butMainUp, R.id.butMainMsg, R.id.butNumberF2, R.id.butNumberF4, R.id.butNumberF6, R.id.butNumberF8, R.id.butNumberF0, R.id.butMainDown, R.id.butMainQuery})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.butNumberF1:
                serviceVoice(1);
                sendServiceTone((byte) 0x11);
                break;
            case R.id.butNumberF3:
                serviceVoice(3);
                sendServiceTone((byte) 0x13);
                break;
            case R.id.butNumberF5:
                serviceVoice(5);
                sendServiceTone((byte) 0x15);
                break;
            case R.id.butNumberF7:
                serviceVoice(7);
                sendServiceTone((byte) 0x17);
                break;
            case R.id.butNumberF9:
                serviceVoice(9);
                sendServiceTone((byte) 0x19);
                break;
            case R.id.butMainUp:
                forwardNewspaper();
                break;
            case R.id.butMainMsg:
                break;
            case R.id.butNumberF2:
                serviceVoice(2);
                sendServiceTone((byte) 0x12);
                break;
            case R.id.butNumberF4:
                serviceVoice(4);
                sendServiceTone((byte) 0x14);
                break;
            case R.id.butNumberF6:
                serviceVoice(6);
                sendServiceTone((byte) 0x16);
                break;
            case R.id.butNumberF8:
                serviceVoice(8);
                sendServiceTone((byte) 0x18);
                break;
            case R.id.butNumberF0:
                serviceVoice(0);
                sendServiceTone((byte) 0x10);
                break;
            case R.id.butMainDown:
                backwardNewspaper();
                break;
            case R.id.butMainQuery:
                break;
            case R.id.butNewspaperStation:
                if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
                    switchCurrentStation();
                }
                break;
            case R.id.butRepeat:
                if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
                    repeatNewspaper();
                }
                showIntent(this, LineChoiceActivity.class);
                break;
            case R.id.butSwitch:
                isNextStation = false;
                switchDirection();
                break;
            case R.id.butCease:
                stopNewspaper();
                break;
            case R.id.butVideo:
//                showIntent(this, VideoMonitorActivity.class);
                if (iWarning) {
                    iWarning = false;
                    butVideo.setText("报警关");
                } else {
                    iWarning = true;
                    butVideo.setText("报警开");
                }
                break;
            case R.id.butKeyboard:
                lyNumberkeyboard.setVisibility(View.VISIBLE);
                rlOperation.setVisibility(View.GONE);
                break;
            case R.id.butMenu:
                showIntent(this, LoginActivity.class);
                break;
            case R.id.butESC:
                lyNumberkeyboard.setVisibility(View.GONE);
                rlOperation.setVisibility(View.VISIBLE);
                break;
        }
    }

    private void sendServiceTone(byte byteValue) {
        if (mSerial485Control != null && mSerial485Control.isOpen()) {
            if ("LHXY".equals(protocolType)) {
                send485Thread.send(serialPortManager.crateLHXYProtocol().createServiceTone((byte) byteValue));
            }
        }
    }

    private String satellitesValue = "";
    private String dvrValue = "";
    private String cmsValue = "";
    private String gpsValue = "";
    private String effective = "";
    private String invalid = "";
    private String speedLimit = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        }
        setContentView(R.layout.act_main);
        ButterKnife.bind(this);
        initView();
        initNetWork();
        initTTS();
        controlHorn(false, false, false, 0);//关闭喇叭
        Gpio.writeGpio('h', 12, 0);//关闭摄像头
        initOpenDevs();
        //DVR和CMS服务启动
        satellitesValue = this.getResources().getString(R.string.main_satellites_value);
        dvrValue = this.getResources().getString(R.string.main_dvr_value);
        cmsValue = this.getResources().getString(R.string.main_cms_value);
        gpsValue = this.getResources().getString(R.string.main_gps_value);
        tvDVR.setText(String.format(dvrValue, invalid));
        AppApplication.cmsState = getResources().getString(R.string.unconnected);
        tvCMS.setText(String.format(cmsValue, AppApplication.cmsState));
        tvSatellites.setText(String.format(satellitesValue, invalid));
        departRemind();//发车提醒
        //初始化耗时处理
        initThread = new InitThread();
        initThread.start();

        //485协议
        if (!((String) SPUserInfoUtils.get(AppApplication.getContext(), "RS485Protocol", "无")).trim().equals("无")) {
            protocolType = ((String) SPUserInfoUtils.get(AppApplication.getContext(), "RS485Protocol", "无")).trim();
            open485SerialPort();
        }
        checkUpRange=System.currentTimeMillis();
    }

    private void initOpenDevs() {
        try {
            AppApplication.opd = new OpenDevs();
            AppApplication.opd.openPorts("/dev/ttyS2", 9600);
        } catch (Throwable throwable) {
            AppApplication.opd = null;
            Log.w(TAG, "OpenDevs unavailable, skip legacy ttyS2 initialization in current runtime", throwable);
        }
    }

    private void initView() {
        int seleLanguage = SPUtil.getInstance(this).getSelectLanguage();
        if (seleLanguage == 3) {
            butNewspaperStation.setTextSize(getResources().getDimension(R.dimen.main_but_size));
            butRepeat.setTextSize(getResources().getDimension(R.dimen.main_but_size1));
            butSwitch.setTextSize(getResources().getDimension(R.dimen.main_but_size1));
        }

        AppApplication.uploadDownloadReqBody.setKey(AndroidUtils.getMacAddress());
        effective = getResources().getString(R.string.effective);
        invalid = getResources().getString(R.string.invalid);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        String time = (String) SPUserInfoUtils.get(this, SPUserInfoUtils.DEPARTURETIME, "");
        if (time != null && !time.trim().equals("")) {
            int timesNo = (int) SPUserInfoUtils.get(this, SPUserInfoUtils.TIMESNO, 0);
            String[] times = time.trim().split(":");
            tvPlannedTime1.setText(Html.fromHtml(getString(R.string.main_planned_time, "" + timesNo, times[0].substring(times[0].length() - 2, times[0].length()) + ":" + times[1])));
        } else {
            tvPlannedTime1.setText(Html.fromHtml(getString(R.string.main_planned_time, "--", "-- : --")));
        }
//        tvDatetime.setText(JavaUtils.dateToString(new Date(), getResources().getString(R.string.dateformat)));
        String sLine = getResources().getString(R.string.main_line_en);
        tvLineName.setText(String.format(sLine, ""));
        tvLineNO.setText("NO.");
        String sDriver = getResources().getString(R.string.main_driver);

        String driverName = (String) SPUserInfoUtils.get(this, SPUserInfoUtils.DRIVERNAME, "");
        if (driverName != null && !driverName.trim().equals("")) {
            tvDriver.setText(String.format(sDriver, driverName));
        } else {
            tvDriver.setText(String.format(sDriver, getResources().getString(R.string.undetected)));
        }

        tvMileage.setText("0");
        tvSpeedLimit.setText("00");
        tvVideoMileage.setText("0km/h");
        tvVideoSpeedLimit.setText("0km/h");
        speedLimit = "0";
        String sLan = getResources().getString(R.string.main_lan_value);
        tvLanState.setText(String.format(sLan, getResources().getString(R.string.unconnected)));

//        surfaceViewBackingup.getHolder().addCallback(new surfaceViewBackingupCallback());
//        surfaceViewMittertor.getHolder().addCallback(new surfaceViewMittertorCallback());
    }


    NetWorkReceiver netWorkReceiver;

    private void initService() {
        //广播接收器
        msgReceiver = new MsgReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("com.lhxy.istationdevice.ui.activity.MsgReceiver");
        registerReceiver(msgReceiver, intentFilter);

        netWorkReceiver = new NetWorkReceiver();
        IntentFilter filterNetWork = new IntentFilter();
        filterNetWork.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        filterNetWork.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        filterNetWork.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        netWorkReceiver.setLanConnectionStatus(new NetWorkReceiver.LanConnectionStatus() {
            @Override
            public void setText(String content) {
                String sLan = getResources().getString(R.string.main_lan_value);
                if (tvLanState != null) {
                    tvLanState.setText(String.format(sLan, content));
                }
            }
        });
        registerReceiver(netWorkReceiver, filterNetWork);

        if (String.valueOf(SPUserInfoUtils.get(this, "IfNetAdvert", "否")).trim().equals("是")) {
            //请求广告平台资源接口
            startAdvertPlatformService();

            startResDownLoadService();

            //更新App
            intentUpApp = new Intent(this, UpAppService.class);
            this.bindService(intentUpApp, connUpApp, Context.BIND_AUTO_CREATE);
        }
    }

    private void startAdvertPlatformService(){
        //请求广告平台资源接口
        intentAdvertPlatform = new Intent(this, AdvertPlatformService.class);
        this.bindService(intentAdvertPlatform, connAdvertPlatform, Context.BIND_AUTO_CREATE);
    }

    private void startResDownLoadService() {
        //下载广告平台资源
        intentResDownLoad = new Intent(this, ResourcesDownLoadService.class);
        this.bindService(intentResDownLoad, connResDownLoad, Context.BIND_AUTO_CREATE);
    }

    private void closeResDownLoadService() {
        if (intentResDownLoad != null) {
            this.unbindService(connResDownLoad);
            intentResDownLoad = null;
        }
    }


    private InitThread initThread;

    /**
     * 初始化耗时处理
     */
    private class InitThread extends Thread {

        private boolean suspend = false;

        public void setSuspend(boolean suspend) {
            this.suspend = suspend;
        }

        @Override
        public void run() {
            super.run();

            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    initService();
                }
            });

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (suspend) {
                return;
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (suspend) {
                return;
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (suspend) {
                return;
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (suspend) {
                return;
            }

            if (((String) SPUserInfoUtils.get(AppApplication.getContext(), "RS232-1Protocol", "无")).trim().equals("DVR")) {
                dispatchProtocol = "DVR";
                DVRProtocol.getInstance().open232SerialPort();
                DVRProtocol.getInstance().setDvrCallback(dvrCallback);
                openGpsReport();
            } else if (((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchProtocol", "无")).trim().equals("ALINK")) {
                dispatchProtocol = "ALINK";
                SocketManage.getInstance().connect();
                SocketManage.getInstance().registerCallback(socketActionCallback);
                openGpsReport();
            } else if (((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchProtocol", "无")).trim().equals("AL808")) {
                dispatchProtocol = "AL808";
                SocketManage.getInstance().connect();
                SocketManage.getInstance().registerCallback(socketActionCallback);
                openGpsReport();
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (suspend) {
                return;
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (suspend) {
                return;
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (suspend) {
                return;
            }

            if (tvLanState != null) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (AndroidUtils.isNetworkAvailable() == 1) {
                            String sLan = getResources().getString(R.string.main_lan_value);
                            tvLanState.setText(String.format(sLan, getResources().getString(R.string.connected)));
                        } else {
                            String sLan = getResources().getString(R.string.main_lan_value);
                            tvLanState.setText(String.format(sLan, getResources().getString(R.string.unconnected)));
                        }
                    }
                });
            }

            String fromFile = Constants.SD_ROOT + Constants.LOG_RES_PATH + "/info.log";
            if (new File(fromFile).exists()) {
                new File(fromFile).delete();
            }
        }
    }

    private DialogAuthorizationView dialogAuthorizationView = null;

    private void terminalAuthorization() {
        if (String.valueOf(SPUserInfoUtils.get(this, "IfNetAdvert", "否")).trim().equals("是")) {
            if (!(boolean) SPUserInfoUtils.get(this, SPUserInfoUtils.ISAUTHORIZATION, false)) {
                dialogAuthorizationView = new DialogAuthorizationView(this);
                dialogAuthorizationView.setOnOKClickListener(new DialogAuthorizationView.OnOKClickListener() {
                    @Override
                    public void onSuccessClick(String name, String ip, String userName) {
                        RegisterReqBody registerReqBody = new RegisterReqBody();
                        registerReqBody.setIp(AndroidUtils.getIP());
                        registerReqBody.setKey(AndroidUtils.getMacAddress());
                        registerReqBody.setMac(AndroidUtils.getMacAddress());
                        registerReqBody.setOs("Android");
                        registerReqBody.setName(name);
                        registerReqBody.setUName(userName);
                        if (JavaUtils.isEmpty(userName)) {
                            registerReqBody.setUName("admin");
                        }
                        SPUserInfoUtils.put(MainActivity.this, "netAdvertIP", ip.split(":")[0]);
                        SPUserInfoUtils.put(MainActivity.this, "netAdvertPort", ip.split(":")[1]);
                        SPUserInfoUtils.put(MainActivity.this, "NetAdvertID", name);
                        SPUserInfoUtils.put(MainActivity.this, "NetAdvertUser", registerReqBody.getUName());
                        mvpPresenter.register(registerReqBody);
                    }

                    @Override
                    public void onCancelClick() {
                        dialogAuthorizationView.dismiss();
                    }
                });
                dialogAuthorizationView.show();
            }
        }
    }

    private TelephonyManager telephoneyManager;
    private GSMPhoneStatListener phoneSignalStateListener;
    private NetWorkStateReceiver netWorkStateReceiver;

    /**
     * 初始4G和Wifi网络
     */
    private void initNetWork() {
        //wifi状态
        String wifiValue = this.getResources().getString(R.string.main_wifi_value);
        if (netWorkStateReceiver == null) {
            netWorkStateReceiver = new NetWorkStateReceiver();
            netWorkStateReceiver.setUpdateActivityUI(new NetWorkStateReceiver.WifiUpdateActivityUI() {
                @Override
                public void updateUI(String signal) {
                    AppApplication.wifiState = signal;
                    tvWifi.setText(String.format(wifiValue, signal));
                }
            });
        }
        IntentFilter filter = new IntentFilter();
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(netWorkStateReceiver, filter);

        //4G状态
        telephoneyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        phoneSignalStateListener = new GSMPhoneStatListener();
        String moveValue = this.getResources().getString(R.string.main_4g_value);
        phoneSignalStateListener.setUpdateActivityUI(new GSMPhoneStatListener.GSMUpdateActivityUI() {
            @Override
            public void updateUI(String signal) {
                if (tv4G != null) {
                    AppApplication.simState = signal;
                    tv4G.setText(String.format(moveValue, signal));
                }
            }
        });
        telephoneyManager.listen(phoneSignalStateListener, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);
    }

    /**
     * 初始线路显示信息
     */
    private void initBusView() {
        if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
            BusLineModel busLineModel = AppApplication.listBusLine.get(0);
            lyPlannedTime.setVisibility(View.VISIBLE);
            lySwitchInfo.setVisibility(View.VISIBLE);
            tvHomeNextStation.setText(R.string.main_home_station);
//            tvHomeNextStationName.setSingleText(busLineModel.getBusName());

            rlHomeNextStationName.removeAllViews();
            MarqueeTextView marqueeTextView = new MarqueeTextView(this);
            marqueeTextView.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
            marqueeTextView.setSingleText(busLineModel.getBusName());
            marqueeTextView.setHorizontalLoopSpeed(800);
            rlHomeNextStationName.addView(marqueeTextView);

            if (busLineModel.getSpeedLimit() != null && !busLineModel.getSpeedLimit().trim().equals("")) {
                tvSpeedLimit.setText(busLineModel.getSpeedLimit().trim());
                tvVideoSpeedLimit.setText(busLineModel.getSpeedLimit().trim() + "km/h");
                speedLimit = busLineModel.getSpeedLimit().trim();
            } else {
                tvSpeedLimit.setText("00");
                tvVideoSpeedLimit.setText("0km/h");
                speedLimit = "0";
            }
//            tvEndBusName.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());

            rlEndBusName.removeAllViews();
            MarqueeTextView marqueeTextView1 = new MarqueeTextView(this);
            marqueeTextView1.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
            marqueeTextView1.setHorizontalLoopSpeed(800);
            marqueeTextView1.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
            rlEndBusName.addView(marqueeTextView1);

            String sLine = getResources().getString(R.string.main_line_en);
            tvLineName.setText(String.format(sLine, busLineModel.getBusLineName()));
            modifyLineNO(busLineModel.getBusNo());
            controlBusLine(0);
            busLineModel = null;
        }
    }

    /**
     * 竹节图逻辑处理
     *
     * @param busIndex 当前站位置
     */
    private void controlBusLine(int busIndex) {
        int width = 300;
        int height = (470 / 10);
        int startIndex = 1;
        int endIndex = 9;
        boolean isStartEllipsis = false;
        boolean isEndEllipsis = false;
        if (AppApplication.listBusLine.size() > 10) {
            if (busIndex < 5) {
                startIndex = 1;
                endIndex = 8;
                isStartEllipsis = false;
                isEndEllipsis = true;
            } else {
                if ((AppApplication.listBusLine.size() - busIndex <= 6)) {
                    int tmp = 6 - (AppApplication.listBusLine.size() - busIndex);
                    startIndex = busIndex - 2 - tmp;
                    endIndex = AppApplication.listBusLine.size() - 1;
                    isStartEllipsis = true;
                    isEndEllipsis = false;
                } else {
                    startIndex = busIndex - 2;
                    endIndex = busIndex + 4;
                    isStartEllipsis = true;
                    isEndEllipsis = true;
                }
            }
        } else {
            endIndex = AppApplication.listBusLine.size() - 1;
            height = (470 / AppApplication.listBusLine.size());
        }
        //竹节图渲染
        showBusLine(width, height, startIndex, endIndex, busIndex, isStartEllipsis, isEndEllipsis);

        if (!isNextStation) {
            BusLineModel busLineModel = AppApplication.listBusLine.get(busIndex);
            if (busLineModel.getSpeedLimit() != null && !busLineModel.getSpeedLimit().trim().equals("")) {
                tvSpeedLimit.setText(busLineModel.getSpeedLimit().trim());
                tvVideoSpeedLimit.setText(busLineModel.getSpeedLimit().trim() + "km/h");
                speedLimit = busLineModel.getSpeedLimit().trim();
            } else {
                tvSpeedLimit.setText("00");
                tvVideoSpeedLimit.setText("0km/h");
                speedLimit = "0";
            }
            busLineModel = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        initRfid();
        startTimer();
        refreshBus();
        openGPSPort();
        openCameraThread();
        openShouting();
        terminalAuthorization();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Running = false;
        controlHorn(false, false, false, 0);
        stopTTS();
        clearTimer();
        stopBusVoicePlay();
        closeAllCamera();
        closeShouting();
        closeRfid();
        releaseCloseTipTimer();
    }


    /**
     * 竹节图渲染
     *
     * @param width
     * @param height
     * @param startIndex
     * @param endIndex
     * @param busIndex
     * @param isStartEllipsis
     * @param isEndEllipsis
     */
    @SuppressLint("ResourceType")
    private void showBusLine(int width, int height, int startIndex, int endIndex, int busIndex, boolean isStartEllipsis, boolean isEndEllipsis) {
        lyLine.removeAllViews();
        BusLineModel busLineModel = null;

        RelativeLayout rlEndStation = new RelativeLayout(this);
        rlEndStation.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, height));

        ImageView ivBusPosition = new ImageView(this);
        ivBusPosition.setBackgroundResource(R.mipmap.icon_bus);

        TextView tvEndSign = new TextView(this);
        tvEndSign.setText("终");
        tvEndSign.setPadding(6, 3, 6, 3);
        tvEndSign.setTextColor(this.getResources().getColor(R.color.c_000000));
        tvEndSign.setBackgroundResource(R.drawable.shape_station_line_oval);
        tvEndSign.setTextSize(18);
        tvEndSign.setId(1000);

        TextView tvEndStationName = new TextView(this);
        tvEndStationName.setText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
        tvEndStationName.setTextColor(this.getResources().getColor(R.color.c_f1ff2d));
        tvEndStationName.setTextSize(18);

        View vEndLine = new View(this);
        vEndLine.setBackgroundResource(R.color.c_66cdaa);

        RelativeLayout.LayoutParams rlEndSign = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlEndSign.leftMargin = 20;
        RelativeLayout.LayoutParams rlEndLine = new RelativeLayout.LayoutParams(AndroidUtils.dip2px(this.getResources().getDimension(R.dimen.d_4)), ViewGroup.LayoutParams.MATCH_PARENT);
        rlEndLine.leftMargin = 32;
        RelativeLayout.LayoutParams rlEndStationName = new RelativeLayout.LayoutParams(getResources().getDimensionPixelSize(R.dimen.d_290), ViewGroup.LayoutParams.WRAP_CONTENT);
        rlEndStationName.topMargin = 8;
        rlEndStationName.addRule(RelativeLayout.RIGHT_OF, 1000);

        if (busIndex == AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusNo()) {//终点站处理
            if (isNextStation) {
                busLineModel = AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1);
                busLineModel.setStationType(1);
                RelativeLayout.LayoutParams rlBusPosition = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlBusPosition.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                rlEndStation.addView(ivBusPosition, rlBusPosition);
            } else {
                busLineModel = AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1);
                busLineModel.setStationType(0);
                RelativeLayout.LayoutParams rlBusPosition = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlBusPosition.topMargin = 8;
                rlEndStation.addView(ivBusPosition, rlBusPosition);
            }
        }

        rlEndStation.addView(vEndLine, rlEndLine);
        rlEndStation.addView(tvEndSign, rlEndSign);
        rlEndStation.addView(tvEndStationName, rlEndStationName);
        lyLine.addView(rlEndStation);

        if (isEndEllipsis) {//终点省略站处理
            LinearLayout lyEllipsis = new LinearLayout(this);
            lyEllipsis.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, height));
            lyEllipsis.setOrientation(LinearLayout.VERTICAL);
            lyEllipsis.setPadding(32, 0, 0, 0);
            mainAuxiliary.produceEllipsisLayout(this, lyEllipsis);
            lyLine.addView(lyEllipsis);
        }


        for (int i = 1; i < (endIndex - startIndex) + 1; i++) {//中间站处理
            RelativeLayout rlSite = new RelativeLayout(this);
            rlSite.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, height));

            View vSiteLine = new View(this);
            vSiteLine.setBackgroundResource(R.color.c_66cdaa);

            ImageView ivSite = new ImageView(this);
            ivSite.setBackgroundResource(R.drawable.shape_site);
            ivSite.setId(1001 + i);

            TextView tvSiteName = new TextView(this);
            tvSiteName.setText(AppApplication.listBusLine.get(endIndex - i).getBusName());
            tvSiteName.setTextColor(this.getResources().getColor(R.color.c_f1ff2d));
            tvSiteName.setTextSize(18);


            RelativeLayout.LayoutParams rlSiteLine = new RelativeLayout.LayoutParams(AndroidUtils.dip2px(this.getResources().getDimension(R.dimen.d_4)), ViewGroup.LayoutParams.MATCH_PARENT);
            rlSiteLine.leftMargin = 32;

            RelativeLayout.LayoutParams rlIVSite = new RelativeLayout.LayoutParams(18, 18);
            rlIVSite.leftMargin = 24;
            rlIVSite.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);

            RelativeLayout.LayoutParams rlSiteName = new RelativeLayout.LayoutParams(getResources().getDimensionPixelSize(R.dimen.d_230), ViewGroup.LayoutParams.WRAP_CONTENT);
            rlSiteName.addRule(RelativeLayout.RIGHT_OF, 1001 + i);
            rlSiteName.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
            rlSiteName.leftMargin = 6;

            if (AppApplication.listBusLine.get(endIndex - i).getBusNo() == busIndex) {
                if (isNextStation) {
                    busLineModel = AppApplication.listBusLine.get(endIndex - i);
                    busLineModel.setStationType(1);
                    RelativeLayout.LayoutParams rlBusPosition = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlBusPosition.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                    rlSite.addView(ivBusPosition, rlBusPosition);
                } else {
                    busLineModel = AppApplication.listBusLine.get(endIndex - i);
                    busLineModel.setStationType(0);
                    RelativeLayout.LayoutParams rlBusPosition = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlBusPosition.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
                    rlSite.addView(ivBusPosition, rlBusPosition);
                }
            }

            rlSite.addView(vSiteLine, rlSiteLine);
            rlSite.addView(ivSite, rlIVSite);
            rlSite.addView(tvSiteName, rlSiteName);
            lyLine.addView(rlSite);
        }

        if (isStartEllipsis) {//起点省略站处理
            LinearLayout lyEllipsis = new LinearLayout(this);
            lyEllipsis.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, height));
            lyEllipsis.setOrientation(LinearLayout.VERTICAL);
            lyEllipsis.setPadding(32, 0, 0, 0);
            mainAuxiliary.produceEllipsisLayout(this, lyEllipsis);
            lyLine.addView(lyEllipsis);
        }

        RelativeLayout rlStartStation = new RelativeLayout(this);
        rlStartStation.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, height));

        TextView tvStartSign = new TextView(this);
        tvStartSign.setText("起");
        tvStartSign.setPadding(6, 3, 6, 3);
        tvStartSign.setTextColor(this.getResources().getColor(R.color.c_000000));
        tvStartSign.setBackgroundResource(R.drawable.shape_station_line_start_oval);
        tvStartSign.setTextSize(18);
        tvStartSign.setId(1200);

        TextView tvStartStationName = new TextView(this);
        tvStartStationName.setText(AppApplication.listBusLine.get(0).getBusName());
        tvStartStationName.setTextColor(this.getResources().getColor(R.color.c_f1ff2d));
        tvStartStationName.setTextSize(18);

        View vStartLine = new View(this);
        vStartLine.setBackgroundResource(R.color.c_66cdaa);

        RelativeLayout.LayoutParams rlStartSign = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlStartSign.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
        rlStartSign.leftMargin = 20;

        RelativeLayout.LayoutParams rlStartLine = new RelativeLayout.LayoutParams(AndroidUtils.dip2px(this.getResources().getDimension(R.dimen.d_4)), ViewGroup.LayoutParams.MATCH_PARENT);
        rlStartLine.leftMargin = 32;

        RelativeLayout.LayoutParams rlStartStationName = new RelativeLayout.LayoutParams(getResources().getDimensionPixelSize(R.dimen.d_290), ViewGroup.LayoutParams.WRAP_CONTENT);
        rlStartStationName.addRule(RelativeLayout.RIGHT_OF, 1200);
        rlStartStationName.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
        rlStartStationName.bottomMargin = 8;

        if (busIndex == AppApplication.listBusLine.get(0).getBusNo()) {//起点站处理
            if (isNextStation) {
                busLineModel = AppApplication.listBusLine.get(1);
                busLineModel.setStationType(1);
                RelativeLayout.LayoutParams rlBusPosition = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlStartStation.addView(ivBusPosition, rlBusPosition);
            } else {
                busLineModel = AppApplication.listBusLine.get(0);
                busLineModel.setStationType(0);
                RelativeLayout.LayoutParams rlBusPosition = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlBusPosition.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                rlBusPosition.bottomMargin = 8;
                rlStartStation.addView(ivBusPosition, rlBusPosition);
            }
        }

        rlStartStation.addView(vStartLine, rlStartLine);
        rlStartStation.addView(tvStartSign, rlStartSign);
        rlStartStation.addView(tvStartStationName, rlStartStationName);
        lyLine.addView(rlStartStation);

        busLineModel.setStartBusName(AppApplication.listBusLine.get(0).getBusName());
        busLineModel.setEndBusName(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
        busLineModel.setCountStation(AppApplication.listBusLine.size());
        sendReportStationCommand(busLineModel);
        busLineModel = null;
    }

    /**
     * 485报站
     *
     * @param busLineModel
     */
    private void sendReportStationCommand(BusLineModel busLineModel) {
        if (mSerial485Control != null && mSerial485Control.isOpen()) {
            if ("通达".equals(protocolType)) {
                send485Thread.send(serialPortManager.crateTongdaProtocol().createNewspaperStation(busLineModel));
                send485Thread.send(serialPortManager.crateTongdaProtocol().createInternalScreen(busLineModel));
            } else if ("恒舞".equals(protocolType) && ((busLineModel.getBusNo() == 0 && busLineModel.getStationType() == 1) || busLineModel.getBusNo() > 0)) {
                send485Thread.send(serialPortManager.crateHengWuProtocol().createNewspaperStation(busLineModel));
            } else if ("武汉乐的".equals(protocolType) && ((busLineModel.getBusNo() == 0 && busLineModel.getStationType() == 1) || busLineModel.getBusNo() > 0)) {
                send485Thread.send(serialPortManager.crateHengWuProtocol().createNewspaperStation(busLineModel));
            } else if ("LED导程牌".equals(protocolType)) {
                send485Thread.send(serialPortManager.crateLEDProtocol().createNewspaperStation(busLineModel));
            } else if (!isSwitchLine && "LHXY".equals(protocolType)) {
                if ((busLineModel.getBusNo() == 0 && busLineModel.getStationType() == 0)) {//|| (busLineModel.getBusNo() == (AppApplication.listBusLine.size() - 1) && busLineModel.getStationType() == 1)
                    return;
                }
                send485Thread.send(serialPortManager.crateLHXYProtocol().createNewspaperStation(busLineModel));
            }
        }
    }

    /**
     * 485上下行切换
     */
    private void sendSwitchLine() {
        LogUtils.d(TAG, "sendSwitchLine");
        if (mSerial485Control != null && mSerial485Control.isOpen()) {
            LogUtils.d(TAG, "protocolType:" + protocolType);
            BusLineModel busLineModel = AppApplication.listBusLine.get(0);
            busLineModel.setStartBusName(AppApplication.listBusLine.get(0).getBusName());
            busLineModel.setEndBusName(AppApplication.listBusLine.get((AppApplication.listBusLine.size() - 1)).getBusName());
            busLineModel.setCountStation(AppApplication.listBusLine.size());

            if ("通达".equals(protocolType)) {
                send485Thread.send(serialPortManager.crateTongdaProtocol().createLineName(busLineModel));

                AppApplication.listBusLine.get(0).setCountStation(busLineModel.getCountStation());
                ProtocolResult protocolResult = serialPortManager.crateTongdaProtocol().createSiteInfo(AppApplication.listBusLine);
                send485Thread.send(protocolResult.getmBufferBreak());

                do {
                    if (protocolResult.getBusLineModel().getBusNo() >= (AppApplication.listBusLine.size() - 1)) {
                        break;
                    }
                    List<BusLineModel> busLineModels = mvpPresenter.queryArrayBusLineName(AppApplication.listBusLine.get(0).getDirectionName(), protocolResult.getBusLineModel().getBusNo());
                    if (busLineModels != null && busLineModels.size() > 0) {
                        busLineModels.get(0).setCountStation(busLineModel.getCountStation());
                        protocolResult = serialPortManager.crateTongdaProtocol().createSiteInfo(busLineModels);
                        send485Thread.send(protocolResult.getmBufferBreak());
                    } else {
                        break;
                    }
                }
                while (protocolResult.getBusLineModel().getBusNo() < (AppApplication.listBusLine.size() - 1));
            } else if (isSwitchLine && "LHXY".equals(protocolType)) {
                List<BusLineModel> busLineModels = mvpPresenter.queryArrayBusLine(busLineModel.getBusLineName() + "S");
                if (busLineModels != null && busLineModels.size() > 0) {
                    ProtocolResult protocolResult = serialPortManager.crateLHXYProtocol().createSiteInfo(busLineModels);
                    send485Thread.send(protocolResult.getmBufferBreak());
                    busLineModels = mvpPresenter.queryArrayBusLine(busLineModel.getBusLineName() + "X");
                    if (busLineModels != null && busLineModels.size() > 0) {
                        protocolResult = serialPortManager.crateLHXYProtocol().createSiteInfo(busLineModels);
                        send485Thread.send(protocolResult.getmBufferBreak());
                    }
                    send485Thread.send(serialPortManager.crateLHXYProtocol().createLineName(busLineModel));
                }
                isSwitchLine = false;
            } else if (isSwitchLine && "HW3".equals(protocolType)) {
                NiKeProtocol niKeProtocol = new NiKeProtocol();
                for (int i = 1; i <= 3; i++) {
                    File file = new File(busLineModel.getBusFilePath() + "/KBGNINFO0" + i + ".LED");
                    LogUtils.d(TAG, "hw3 File:" + file.getPath());
                    if (file.exists()) {
                        List<ProtocolResult> protocolResults = niKeProtocol.createLEDFileData(file);
                        for (ProtocolResult protocolResult : protocolResults) {
                            LogUtils.d(TAG, "hw3 BufferBreak:" + JavaUtils.bytesToHexString(protocolResult.getmBufferBreak(), protocolResult.getmBufferBreak().length));
                            send485Thread.send(protocolResult.getmBufferBreak());
                        }
                    }
                }
                isSwitchLine = false;
            } else if ("HW3".equals(protocolType)) {
                NiKeProtocol niKeProtocol = new NiKeProtocol();
                send485Thread.send(niKeProtocol.createLineState(busLineModel));
            } else if ("恒舞".equals(protocolType)) {
                send485Thread.send(serialPortManager.crateHengWuProtocol().createLineName(busLineModel));
            } else if ("武汉乐的".equals(protocolType)) {
                send485Thread.send(serialPortManager.crateHengWuProtocol().createLineName(busLineModel));
            }
            busLineModel = null;
        }
    }

    private void refreshBus() {
        LogUtils.d(TAG, "refreshBus");
        switchType = 1;
        if (isFirstPage) {
            String directionName = String.valueOf(SPUserInfoUtils.get(this, SPUserInfoUtils.BUSDIRECTIONNAME, ""));
            LogUtils.d(TAG, "directionName:" + directionName);
            if (!"".equals(directionName.trim())) {
                isSwitchLine = true;
                mvpPresenter.getBusLineList(directionName.trim());
            }
            isFirstPage = false;
            isNextStation = false;
            currentStation = 0;
        } else {
            if ((boolean) SPUserInfoUtils.get(this, SPUserInfoUtils.ISSWITCHBUSLINE, false)) {
                String directionName = String.valueOf(SPUserInfoUtils.get(this, SPUserInfoUtils.BUSDIRECTIONNAME, ""));
                if (!"".equals(directionName.trim())) {
                    isSwitchLine = true;
                    mvpPresenter.getBusLineList(directionName.trim());
                }
                SPUserInfoUtils.put(this, SPUserInfoUtils.ISSWITCHBUSLINE, false);
                currentStation = 0;
                isNextStation = false;
            }
        }
        ttsSwitch = (String) SPUserInfoUtils.get(this, "IfTTSReportStation", "否");
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        switch (requestCode) {
            case 1:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                } else {
                    Toast.makeText(this, "拒绝权限，无法使用程序。", Toast.LENGTH_LONG).show();
                    finish();
                }
                break;
            default:
                break;
        }
    }

    @Override
    protected MainPresenter createPresenter() {
        return new MainPresenter(this);
    }


    @Override
    public void getDataSuccess() {
        if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
            if (dispatchProtocol.trim().equals("808") || dispatchProtocol.trim().equals("JQ808") || dispatchProtocol.trim().equals("AL808")) {
                if (SocketManage.getInstance().iHeartbeat) {
                    assembleLineSwitching(AppApplication.listBusLine.get(0));
                }
            }
            firstLineNumber = SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.LINENUMBER, "").toString();
            firstDirection = AppApplication.listBusLine.get(0).getDirection();
            currentStation = 0;
            isNextStation = false;
            int attribut = (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.LINEATTRIBUTE, 1);
            if (AppApplication.listBusLine.get(0).getDirection() == 1) {
                if (attribut != 2) {
                    tvLineDirection.setText(R.string.upstream);
                } else {
                    tvLineDirection.setText(R.string.basic_newspaper_attribute_loop);
                }
                SPUserInfoUtils.put(this, SPUserInfoUtils.BUSDIRECTIONNAME, AppApplication.listBusLine.get(0).getBusLineName() + "S");
            } else {
                if (attribut != 2) {
                    tvLineDirection.setText(R.string.down);
                } else {
                    tvLineDirection.setText(R.string.basic_newspaper_attribute_loop);
                }
                SPUserInfoUtils.put(this, SPUserInfoUtils.BUSDIRECTIONNAME, AppApplication.listBusLine.get(0).getBusLineName() + "X");
            }
            gpsOperationParam.setiInitSite(true);

            LogUtils.d(TAG, "getDataSuccess");
            sendSwitchLine();//485发送上下行切换

            initBusView();//初始线路显示信息

//            if (mSerial485Control != null && mSerial485Control.isOpen()) {
//
//                if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
//
//                    Gpio.writeGpio('b', 3, 0);
//
//                    BusLineModel busLineModel = AppApplication.listBusLine.get(0);
//                    busLineModel.setStartBusName(AppApplication.listBusLine.get(0).getBusName());
//                    busLineModel.setEndBusName(AppApplication.listBusLine.get((AppApplication.listBusLine.size() - 1)).getBusName());
//
//                    if ("通达".equals(protocolType)) {
//                        mSerial485Control.send(serialPortManager.crateTongdaProtocol().createLineName(busLineModel));
//                        busLineModel.setStationType(1);
//                        mSerial485Control.send(serialPortManager.crateTongdaProtocol().createLineState(busLineModel));
//                        ProtocolResult protocolResult = serialPortManager.crateTongdaProtocol().createSiteInfo(AppApplication.listBusLine);
//                        mSerial485Control.send(protocolResult.getmBufferBreak());
//                        do {
//                            if (protocolResult.getBusLineModel().getBusNo() >= (AppApplication.listBusLine.size() - 1)) {
//                                break;
//                            }
//                            List<BusLineModel> busLineModels = mvpPresenter.queryArrayBusLineName(AppApplication.listBusLine.get(0).getDirectionName(), protocolResult.getBusLineModel().getBusNo());
//                            protocolResult = serialPortManager.crateTongdaProtocol().createSiteInfo(busLineModels);
//                            mSerial485Control.send(protocolResult.getmBufferBreak());
//                        }
//                        while (protocolResult.getBusLineModel().getBusNo() < (AppApplication.listBusLine.size() - 1));
//                    } else if ("恒舞".equals(protocolType)) {
//                        mSerial485Control.send(serialPortManager.crateHengWuProtocol().createLineName(busLineModel));
//                    }
//
//                    new Thread(new Runnable() {
//                        @Override
//                        public void run() {
//                            try {
//                                Thread.sleep(200);
//                            } catch (InterruptedException e) {
//                                e.printStackTrace();
//                            }
//                            Gpio.writeGpio('b', 3, 1);
//                        }
//                    }).start();
//
//                }
//            }
        }

    }

    /**
     * 调用上报线路切换信息
     *
     * @param busLineModel
     */
    private void assembleLineSwitching(BusLineModel busLineModel) {
        ReportInfoModel reportInfoModel = new ReportInfoModel();
        if (firstLineNumber != null) {
            reportInfoModel.setFirstLineNumber(firstLineNumber);
            if (!isNextStation) {
                reportInfoModel.setFirstBusNo(currentStation + 1);
            } else {
                reportInfoModel.setFirstBusNo(currentStation);
            }
            reportInfoModel.setFirstDirection(firstDirection);
        } else {
            reportInfoModel.setFirstLineNumber(SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.LINENUMBER, "").toString());
            reportInfoModel.setFirstBusNo(1);
            reportInfoModel.setFirstDirection(busLineModel.getDirection());
        }
        reportInfoModel.setLineNumber(SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.LINENUMBER, "").toString());
        reportInfoModel.setBusNo(1);
        reportInfoModel.setDirection(busLineModel.getDirection());
        reportInfoModel.setTerminalID(((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", "")).trim());
        reportInfoModel.setTerminalDate(JavaUtils.dateToString(new Date(), "yyMMddHHmmss"));
        reportInfoModel.setType(switchType);

        if (dispatchProtocol.trim().equals("AL808")) {
            SocketManage.getInstance().sendReq(GenerateAL808ReqPackage.generateSwitchingLineResponse(reportInfoModel));
        } else {
            SocketManage.getInstance().sendReq(Generate808ReqPackage.generateLineSwitchInfo(reportInfoModel));
        }
    }


    @Override
    public void getDataFail(String msg) {

    }

    private DialogloadView dialogloadView;

    @Override
    public void showLoading(String msg) {
        dialogloadView = new DialogloadView(this);
        dialogloadView.setTipTextView(msg);
        dialogloadView.show();
    }

    @Override
    public void hideLoading() {
        if (dialogloadView != null) {
            dialogloadView.dismiss();
        }
    }

    @Override
    public void authorizationResult(int result, String msg) {
        if (result == 1) {
            SPUserInfoUtils.put(this, SPUserInfoUtils.ISAUTHORIZATION, true);
            toastShow(R.string.main_dlg_author_suss);
            if (dialogAuthorizationView != null) {
                dialogAuthorizationView.dismiss();
            }
        } else if (result == 0) {
            SPUserInfoUtils.put(this, SPUserInfoUtils.ISAUTHORIZATION, false);
            toastShow(R.string.main_dlg_author_errer_tip);
        } else {
            SPUserInfoUtils.put(this, SPUserInfoUtils.ISAUTHORIZATION, false);
            toastShow("code:" + result + ",msg:" + msg);
        }
    }

    @Override
    public void setPresenter(Object presenter) {
    }

    /**
     * 报站
     */
    private void switchCurrentStation() {
        if (!isNextStation) {
            isNextStation = true;
            currentStation++;
//            BusLineModel busLineModel = AppApplication.listBusLine.get(currentStation);
//            if (currentStation == 1) {
//                if ("是".equals(ttsSwitch)) {
//                    systemDisposeVoice(0, busLineModel);
//                } else {
//                    disposeVoice(0, busLineModel);
//                }
//            } else if (currentStation >= AppApplication.listBusLine.size() - 1) {
//                if ("是".equals(ttsSwitch)) {
//                    systemDisposeVoice(3, busLineModel);
//                } else {
//                    disposeVoice(3, busLineModel);
//                }
//            } else {
//                if ("是".equals(ttsSwitch)) {
//                    systemDisposeVoice(2, busLineModel);
//                } else {
//                    disposeVoice(2, busLineModel);
//                }
//            }

            tvHomeNextStation.setText(R.string.main_next_station);
//            tvHomeNextStationName.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());
            rlHomeNextStationName.removeAllViews();
            MarqueeTextView marqueeTextView = new MarqueeTextView(this);
            marqueeTextView.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
            marqueeTextView.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());
            marqueeTextView.setHorizontalLoopSpeed(800);
            rlHomeNextStationName.addView(marqueeTextView);

//            tvEndBusName.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
            rlEndBusName.removeAllViews();
            MarqueeTextView marqueeTextView1 = new MarqueeTextView(this);
            marqueeTextView1.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
            marqueeTextView1.setHorizontalLoopSpeed(800);
            marqueeTextView1.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
            rlEndBusName.addView(marqueeTextView1);
        } else {
            isNextStation = false;
            BusLineModel busLineModel = AppApplication.listBusLine.get(currentStation);

            if (currentStation >= AppApplication.listBusLine.size() - 1) {
                if ("是".equals(ttsSwitch)) {
                    systemDisposeVoice(4, busLineModel);
                } else {
                    disposeVoice(4, busLineModel);
                }
            } else {
                if ("是".equals(ttsSwitch)) {
                    systemDisposeVoice(1, busLineModel);
                } else {
                    disposeVoice(1, busLineModel);
                }
            }
            tvHomeNextStation.setText(R.string.main_home_station);
//            tvHomeNextStationName.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());
            rlHomeNextStationName.removeAllViews();
            MarqueeTextView marqueeTextView = new MarqueeTextView(this);
            marqueeTextView.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
            marqueeTextView.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());
            marqueeTextView.setHorizontalLoopSpeed(800);
            rlHomeNextStationName.addView(marqueeTextView);
//            tvEndBusName.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
            rlEndBusName.removeAllViews();
            MarqueeTextView marqueeTextView1 = new MarqueeTextView(this);
            marqueeTextView1.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
            marqueeTextView1.setHorizontalLoopSpeed(800);
            marqueeTextView1.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
            rlEndBusName.addView(marqueeTextView1);
        }
        modifyLineNO(currentStation);
        controlBusLine(currentStation);

        //上报站点信息
        BusLineModel busLineModel = AppApplication.listBusLine.get(currentStation);
        if (dispatchProtocol.trim().equals("DVR")) {
            assembleSiteInfoReport(1, busLineModel);
            if (currentStation == 1 && isNextStation) {
                int state = (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0);
                if (state == 2) {
                    assembleFirstStationReport(1, busLineModel);
                }
            }
        } else if (dispatchProtocol.trim().equals("ALINK")) {
            if (SocketManage.getInstance().iHeartbeat) {
                assembleSiteInfoReport(2, busLineModel);
                if (currentStation == 1 && isNextStation) {
                    int state = (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0);
                    if (state == 2) {
                        assembleFirstStationReport(2, busLineModel);
                    }
                }
            }
        }

        if (!isNextStation) {
            if (currentStation >= AppApplication.listBusLine.size() - 1) {
                switchDirection();
            }
        }
    }

    /**
     * 向后快速切换站
     */
    private void forwardNewspaper() {
        if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
            if (!isNextStation) {
                if (currentStation >= AppApplication.listBusLine.size() - 1) {
                    return;
                }
                isNextStation = true;
                currentStation++;
                tvHomeNextStation.setText(R.string.main_next_station);
//                tvHomeNextStationName.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());
                rlHomeNextStationName.removeAllViews();
                MarqueeTextView marqueeTextView = new MarqueeTextView(this);
                marqueeTextView.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                marqueeTextView.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());
                marqueeTextView.setHorizontalLoopSpeed(800);
                rlHomeNextStationName.addView(marqueeTextView);
//                tvEndBusName.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                rlEndBusName.removeAllViews();
                MarqueeTextView marqueeTextView1 = new MarqueeTextView(this);
                marqueeTextView1.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                marqueeTextView1.setHorizontalLoopSpeed(800);
                marqueeTextView1.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                rlEndBusName.addView(marqueeTextView1);
            } else {
                isNextStation = false;
                tvHomeNextStation.setText(R.string.main_home_station);
//                tvHomeNextStationName.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());

                rlHomeNextStationName.removeAllViews();
                MarqueeTextView marqueeTextView = new MarqueeTextView(this);
                marqueeTextView.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                marqueeTextView.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());
                marqueeTextView.setHorizontalLoopSpeed(800);
                rlHomeNextStationName.addView(marqueeTextView);

//                tvEndBusName.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                rlEndBusName.removeAllViews();
                MarqueeTextView marqueeTextView1 = new MarqueeTextView(this);
                marqueeTextView1.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                marqueeTextView1.setHorizontalLoopSpeed(800);
                marqueeTextView1.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                rlEndBusName.addView(marqueeTextView1);
            }

            modifyLineNO(currentStation);
            controlBusLine(currentStation);

//            if (isNextStation) {
//                if (currentStation >= AppApplication.listBusLine.size() - 1) {
//                    switchDirection(false);
//                }
//            }
        }
    }

    /**
     * 向前快速切换站
     */
    private void backwardNewspaper() {
        if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
            if (isNextStation) {
                isNextStation = false;
                currentStation--;
                tvHomeNextStation.setText(R.string.main_home_station);
//                tvHomeNextStationName.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());

                rlHomeNextStationName.removeAllViews();
                MarqueeTextView marqueeTextView = new MarqueeTextView(this);
                marqueeTextView.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                marqueeTextView.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());
                marqueeTextView.setHorizontalLoopSpeed(800);
                rlHomeNextStationName.addView(marqueeTextView);

//                tvEndBusName.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                rlEndBusName.removeAllViews();
                MarqueeTextView marqueeTextView1 = new MarqueeTextView(this);
                marqueeTextView1.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                marqueeTextView1.setHorizontalLoopSpeed(800);
                marqueeTextView1.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                rlEndBusName.addView(marqueeTextView1);
                if (currentStation == 0) {
                    gpsOperationParam.setiInitSite(true);
                }
            } else {
                if ((currentStation - 1) < 0) {
                    return;
                }

                isNextStation = true;
                tvHomeNextStation.setText(R.string.main_next_station);
//                tvHomeNextStationName.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());

                rlHomeNextStationName.removeAllViews();
                MarqueeTextView marqueeTextView = new MarqueeTextView(this);
                marqueeTextView.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                marqueeTextView.setSingleText(AppApplication.listBusLine.get(currentStation).getBusName());
                marqueeTextView.setHorizontalLoopSpeed(800);
                rlHomeNextStationName.addView(marqueeTextView);

//                tvEndBusName.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                rlEndBusName.removeAllViews();
                MarqueeTextView marqueeTextView1 = new MarqueeTextView(this);
                marqueeTextView1.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                marqueeTextView1.setHorizontalLoopSpeed(800);
                marqueeTextView1.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                rlEndBusName.addView(marqueeTextView1);
//                if ((currentStation - 1) >= 0) {
//
//                } else {
//                    switchDirection(false);
//                    return;
//                }
            }
            modifyLineNO(currentStation);
            controlBusLine(currentStation);
        }
    }

    /**
     * No序号更新
     *
     * @param busNo
     */
    private void modifyLineNO(int busNo) {
        if (busNo == 0) {
            tvLineNO.setText(R.string.main_no_start);
        } else if (busNo == AppApplication.listBusLine.size() - 1) {
            tvLineNO.setText(R.string.main_no_end);
        } else {
            String strNo = getResources().getString(R.string.main_no);
            tvLineNO.setText(String.format(strNo, "" + (AppApplication.listBusLine.get(busNo).getBusNo() + 1)));
        }
    }

    /**
     * 重复报站
     */
    private void repeatNewspaper() {
        BusLineModel busLineModel = AppApplication.listBusLine.get(currentStation);
        if (!isNextStation) {
            if (currentStation >= AppApplication.listBusLine.size() - 1) {
                if ("是".equals(ttsSwitch)) {
                    systemDisposeVoice(4, busLineModel);
                } else {
                    disposeVoice(4, busLineModel);
                }
            } else {
                if ("是".equals(ttsSwitch)) {
                    systemDisposeVoice(1, busLineModel);
                } else {
                    disposeVoice(1, busLineModel);
                }
            }
        } else {
//            if (currentStation == 1) {
//                if ("是".equals(ttsSwitch)) {
//                    systemDisposeVoice(0, busLineModel);
//                } else {
//                    disposeVoice(0, busLineModel);
//                }
//            } else if (currentStation >= AppApplication.listBusLine.size() - 1) {
//                if ("是".equals(ttsSwitch)) {
//                    systemDisposeVoice(3, busLineModel);
//                } else {
//                    disposeVoice(3, busLineModel);
//                }
//            } else {
//                if ("是".equals(ttsSwitch)) {
//                    systemDisposeVoice(2, busLineModel);
//                } else {
//                    disposeVoice(2, busLineModel);
//                }
//            }
        }
    }

    /**
     * 停止报站
     */
    private void stopNewspaper() {
        stopBusVoicePlay();
        stopTTS();
    }

    /**
     * 切换方向
     */
    private void switchDirection() {
        String directionName = String.valueOf(SPUserInfoUtils.get(this, SPUserInfoUtils.BUSDIRECTIONNAME, ""));
        currentStation = 0;

        if (!"".equals(directionName.trim())) {
            switchType = 1;
            if (!directionName.endsWith("S")) {
                mvpPresenter.getBusLineList(directionName.trim().substring(0, directionName.length() - 1) + "S");
//                mvpPresenter.getBusLineList(directionName.trim());
            } else {
                mvpPresenter.getBusLineList(directionName.trim().substring(0, directionName.length() - 1) + "X");
//                mvpPresenter.getBusLineList(directionName.trim());
            }
        }
    }

    /**
     * GPS自动报站
     *
     * @param gpsReportStationResult
     */
    private void automaticSwitchCurrentStation(GPSReportStationResult gpsReportStationResult) {

        switch (gpsReportStationResult.getOperationType()) {
            case 0:
                if (gpsReportStationResult.getStationType() == 1) {
                    isNextStation = true;
                    currentStation = gpsReportStationResult.getBusLineModel().getBusNo();
                    BusLineModel busLineModel = gpsReportStationResult.getBusLineModel();
//                    if (currentStation == 1) {
//                        if ("是".equals(ttsSwitch)) {
//                            systemDisposeVoice(0, busLineModel);
//                        } else {
//                            disposeVoice(0, busLineModel);
//                        }
//                    } else if (currentStation >= AppApplication.listBusLine.size() - 1) {
//                        if ("是".equals(ttsSwitch)) {
//                            systemDisposeVoice(3, busLineModel);
//                        } else {
//                            disposeVoice(3, busLineModel);
//                        }
//                    } else {
//                        if ("是".equals(ttsSwitch)) {
//                            systemDisposeVoice(2, busLineModel);
//                        } else {
//                            disposeVoice(2, busLineModel);
//                        }
//                    }

                    tvHomeNextStation.setText(R.string.main_next_station);
//                    tvHomeNextStationName.setSingleText(busLineModel.getBusName());

                    rlHomeNextStationName.removeAllViews();
                    MarqueeTextView marqueeTextView = new MarqueeTextView(this);
                    marqueeTextView.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                    marqueeTextView.setSingleText(busLineModel.getBusName());
                    marqueeTextView.setHorizontalLoopSpeed(800);
                    rlHomeNextStationName.addView(marqueeTextView);

//                    tvEndBusName.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                    rlEndBusName.removeAllViews();
                    MarqueeTextView marqueeTextView1 = new MarqueeTextView(this);
                    marqueeTextView1.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                    marqueeTextView1.setHorizontalLoopSpeed(800);
                    marqueeTextView1.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                    rlEndBusName.addView(marqueeTextView1);
                } else {
                    isNextStation = false;
                    currentStation = gpsReportStationResult.getBusLineModel().getBusNo();
                    BusLineModel busLineModel = gpsReportStationResult.getBusLineModel();

                    if (busLineModel.getBusNo() != 0) {
                        if (currentStation >= AppApplication.listBusLine.size() - 1) {
                            if ("是".equals(ttsSwitch)) {
                                systemDisposeVoice(4, busLineModel);
                            } else {
                                disposeVoice(4, busLineModel);
                            }
                        } else {
                            if ("是".equals(ttsSwitch)) {
                                systemDisposeVoice(1, busLineModel);
                            } else {
                                disposeVoice(1, busLineModel);
                            }
                        }
                    }

                    tvHomeNextStation.setText(R.string.main_home_station);
//                    tvHomeNextStationName.setSingleText(gpsReportStationResult.getBusLineModel().getBusName());
                    rlHomeNextStationName.removeAllViews();
                    MarqueeTextView marqueeTextView = new MarqueeTextView(this);
                    marqueeTextView.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                    marqueeTextView.setHorizontalLoopSpeed(800);
                    marqueeTextView.setSingleText(gpsReportStationResult.getBusLineModel().getBusName());
                    rlHomeNextStationName.addView(marqueeTextView);

//                    tvEndBusName.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                    rlEndBusName.removeAllViews();
                    MarqueeTextView marqueeTextView1 = new MarqueeTextView(this);
                    marqueeTextView1.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
                    marqueeTextView1.setHorizontalLoopSpeed(800);
                    marqueeTextView1.setSingleText(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
                    rlEndBusName.addView(marqueeTextView1);
                }

                modifyLineNO(currentStation);
                gpsOperationParam.setBusLineFriendRemindModel(null);
                controlBusLine(currentStation);

                //上报站点信息
                BusLineModel busLineModel = AppApplication.listBusLine.get(currentStation);
                if (dispatchProtocol.trim().equals("DVR")) {
                    assembleSiteInfoReport(1, busLineModel);
                    if (currentStation == 1 && isNextStation) {
                        int state = (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0);
                        if (state == 2) {
                            assembleFirstStationReport(1, busLineModel);
                        }
                    }
                } else if (dispatchProtocol.trim().equals("ALINK")) {
                    if (SocketManage.getInstance().iHeartbeat) {
                        assembleSiteInfoReport(2, busLineModel);
                        if (currentStation == 1 && isNextStation) {
                            int state = (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0);
                            if (state == 2) {
                                assembleFirstStationReport(2, busLineModel);
                            }
                        }
                    }
                }

                if (!isNextStation) {
                    if (currentStation >= AppApplication.listBusLine.size() - 1) {
                        switchDirection();
                    }
                }
                break;
            case 1:
                gpsOperationParam.setBusLineFriendRemindModel(gpsReportStationResult.getBusLineFriendRemindModel());
                friendshipVoice(gpsReportStationResult.getBusLineFriendRemindModel());
                break;
            case 3:
                isNextStation = false;
                switchDirection();
                break;
        }
    }

    /**
     * 语音播报
     *
     * @param broadcastType 播报类型
     * @param busLineModel  站点信息
     */
    private void disposeVoice(int broadcastType, BusLineModel busLineModel) {
        String commonVoicePath = busLineModel.getBusFilePath().substring(0, busLineModel.getBusFilePath().lastIndexOf("/Bus"));
        String lineNameVoicePath = commonVoicePath;
        commonVoicePath += "/CommonSounds/";
        lineNameVoicePath += "/Bus/" + busLineModel.getBusLineName();
        String strExternalSound = (String) SPUserInfoUtils.get(this, "IfSound", "否");//外音
        stopBusVoicePlay();
        busVoiceList.clear();
        busExternalVoiceList.clear();
        addVoice(broadcastType, commonVoicePath, busLineModel, lineNameVoicePath, "voiceD", strExternalSound);

        if (((String) SPUserInfoUtils.get(this, "IfEnglish", "否")).trim().equals("是")) {
            addVoice(broadcastType, commonVoicePath, busLineModel, lineNameVoicePath, "voiceE", strExternalSound);
        }

        if (((String) SPUserInfoUtils.get(this, "IfDialect", "否")).trim().equals("是")) {
            addVoice(broadcastType, commonVoicePath, busLineModel, lineNameVoicePath, "voiceF", strExternalSound);
        }

//        playBusVoice();

//        for(String vPath:busVoiceList){
//            LogUtils.d(TAG,"inner allVoicePath:"+vPath);
//        }
//
//        for(String vPath:busExternalVoiceList){
//            LogUtils.d(TAG,"external allVoicePath:"+vPath);
//        }

        VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
        voicePlayOperationParam.setOperation(0);
        initMediaPlayer(voicePlayOperationParam);
        busLineModel = null;
    }

    /**
     * 友情提醒
     */
    private void friendshipVoice(BusLineFriendRemindModel busLineFriendRemindModel) {
        String commonVoicePath = busLineFriendRemindModel.getFilePath().substring(0, busLineFriendRemindModel.getFilePath().lastIndexOf("/Bus"));
        commonVoicePath += "/CommonSounds/";
        stopBusVoicePlay();
        busVoiceList.clear();
        busExternalVoiceList.clear();
        if (new File(commonVoicePath + "Common/voiceD/" + busLineFriendRemindModel.getFrVoice() + ".mp3").exists()) {
            busVoiceList.add(commonVoicePath + "Common/voiceD/" + busLineFriendRemindModel.getFrVoice() + ".mp3");
        }

        if (((String) SPUserInfoUtils.get(this, "IfEnglish", "否")).trim().equals("是")) {
            if (new File(commonVoicePath + "Common/voiceE/" + busLineFriendRemindModel.getFrVoice() + ".mp3").exists()) {
                busVoiceList.add(commonVoicePath + "Common/voiceE/" + busLineFriendRemindModel.getFrVoice() + ".mp3");
            }
        }

        if (((String) SPUserInfoUtils.get(this, "IfDialect", "否")).trim().equals("是")) {
            if (new File(commonVoicePath + "Common/voiceF/" + busLineFriendRemindModel.getFrVoice() + ".mp3").exists()) {
                busVoiceList.add(commonVoicePath + "Common/voiceF/" + busLineFriendRemindModel.getFrVoice() + ".mp3");
            }
        }

//        playBusVoice();
        VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
        voicePlayOperationParam.setOperation(0);
        initMediaPlayer(voicePlayOperationParam);
    }

    /**
     * 超速音
     *
     * @param busLineModel
     */
    private void speedVoice(BusLineModel busLineModel) {
        if ((musicPlayer != null && musicPlayer.isPlaying()) || busVoiceList.size() > 0 || busExternalVoiceList.size() > 0) {
            LogUtils.d(TAG, "报站或调度语音正在播放. busVoiceListSize:" + busVoiceList.size() + "busExternalVoiceListSize:" + busExternalVoiceList.size());
        } else {
            String commonVoicePath = busLineModel.getBusFilePath().substring(0, busLineModel.getBusFilePath().lastIndexOf("/Bus")) + "/CommonSounds/";
            if (new File(commonVoicePath + "Common/voiceD/超速语音.mp3").exists()) {
                LogUtils.d(TAG, "超速语音 commonVoicePath:" + commonVoicePath);
                if (musicPlayer != null) {
                    if (musicPlayer.isPlaying()) {
                        musicPlayer.stop();
                    }
                }

                if (musicPlayer2 != null) {
                    if (musicPlayer2.isPlaying()) {
                        musicPlayer2.stop();
                    }
                }

                musicPlayer2 = MediaPlayer.create(this, Uri.parse("/system/media/audio/notifications/Altair.ogg"));
                musicPlayer2.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                    @Override
                    public void onPrepared(MediaPlayer mediaPlayer) {
                        musicPlayer2.start();
                    }
                });
                musicPlayer2.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mp) {
                        LogUtils.d(TAG, "开始播放超速语音");
                        controlHorn(false, false, true, 0);
                        musicPlayer2 = MediaPlayer.create(MainActivity.this, Uri.parse(commonVoicePath + "Common/voiceD/超速语音.mp3"));
                        musicPlayer2.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                            @Override
                            public void onPrepared(MediaPlayer mediaPlayer) {
                                musicPlayer2.start();
                            }
                        });
                        musicPlayer2.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                            @Override
                            public void onCompletion(MediaPlayer mp) {
                                LogUtils.d(TAG, "结束播放超速语音");
                                controlHorn(false, false, false, 0);
                            }
                        });
                    }
                });


            } else {
                LogUtils.d(TAG, "超速语音不存在.");
            }

        }
    }

    private void addVoice(int broadcastType, String commonVoicePath, BusLineModel
            busLineModel, String lineNameVoicePath, String strLanguagePath, String strExternalSound) {
        switch (broadcastType) {
            case 0://起点出站：起点音1.mp3  +（线路名称）+ 起点音2.mp3 + （起点站）+ 起点音3.mp3 + （终点站）+ 起点音4.mp3 + (大站) + 起点音5.mp3 + 起点音6.mp3 + （下一站）+ （出站扩展）
                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/起点音1.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/起点音1.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Start1.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Start1.mp3");
                    }
                }


                if (new File(lineNameVoicePath + "/" + strLanguagePath + "/" + busLineModel.getBusLineName() + ".mp3").exists()) {
                    busVoiceList.add(lineNameVoicePath + "/" + strLanguagePath + "/" + busLineModel.getBusLineName() + ".mp3");
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/起点音2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/起点音2.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Start2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Start2.mp3");
                    }
                }

                if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + AppApplication.listBusLine.get(0).getBusSound() + ".mp3").exists()) {
                    busVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + AppApplication.listBusLine.get(0).getBusSound() + ".mp3");
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/起点音3.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/起点音3.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Start3.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Start3.mp3");
                    }
                }


                if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusSound() + ".mp3").exists()) {
                    busVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusSound() + ".mp3");
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/起点音4.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/起点音4.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Start4.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Start4.mp3");
                    }
                }

                for (BusLineModel busLineModel1 : AppApplication.listBusLine) {
                    if (busLineModel1.getIMajorStation() != null && !busLineModel1.getIMajorStation().trim().equals("")) {
                        if (busLineModel1.getIMajorStation().trim().equals("大站")) {
                            if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel1.getBusSound() + ".mp3").exists()) {
                                busVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel1.getBusSound() + ".mp3");
                            }
                        }
                    }
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/起点音5.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/起点音5.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Start5.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Start5.mp3");
                    }
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/起点音6.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/起点音6.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Start6.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Start6.mp3");
                    }
                }

                if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3").exists()) {
                    busVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3");
                }

//                if ((strExternalSound).trim().equals("是")) {//起点外音： 外音1.mp3 + （线路名称） +  外音2.mp3  +  外音3.mp3 + （终点站） + 外音4.mp3
//                    addExternalVoice(commonVoicePath, busLineModel, lineNameVoicePath, strLanguagePath);
//                }
                break;
            case 1://进站播报：进站音1.mp3 + （进站广告） +（本站）+ 进站音2.mp3 + 进站音3.mp3+ (进站提示)
                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/进站音1.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/进站音1.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Pitted1.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Pitted1.mp3");
                    }
                }

                if (new File(commonVoicePath + "Adv/" + strLanguagePath + "/" + busLineModel.getStationAdvert() + ".mp3").exists()) {
                    busVoiceList.add(commonVoicePath + "Adv/" + strLanguagePath + "/" + busLineModel.getStationAdvert() + ".mp3");
                }

                if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3").exists()) {
                    busVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3");
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/进站音2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/进站音2.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Pitted2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Pitted2.mp3");
                    }
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/进站音3.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/进站音3.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Pitted3.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Pitted3.mp3");
                    }
                }

                if (new File(commonVoicePath + "Other/" + strLanguagePath + "/" + busLineModel.getStationPrompt() + ".mp3").exists()) {
                    busVoiceList.add(commonVoicePath + "Other/" + strLanguagePath + "/" + busLineModel.getStationPrompt() + ".mp3");
                }

                if ((strExternalSound).trim().equals("是")) {//进站外音： 外音1.mp3 + （线路名称） +  外音2.mp3  +  外音3.mp3 + （终点站） + 外音4.mp3
                    addExternalVoice(commonVoicePath, busLineModel, lineNameVoicePath, strLanguagePath);
                }
                break;
            case 2://出站播报：（出站广告） + 出站音1.mp3 + （下站）+  (出站提示) + 出站音2.mp3 + （出站扩展）

                if (new File(commonVoicePath + "Adv/" + strLanguagePath + "/" + busLineModel.getDepartureAdvert() + ".mp3").exists()) {
                    busVoiceList.add(commonVoicePath + "Adv/" + strLanguagePath + "/" + busLineModel.getDepartureAdvert() + ".mp3");
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/出站音1.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/出站音1.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Out1.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Out1.mp3");
                    }
                }

                if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3").exists()) {
                    busVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3");
                }

                if (new File(commonVoicePath + "Other/" + strLanguagePath + "/" + busLineModel.getDeparturePrompt() + ".mp3").exists()) {
                    busVoiceList.add(commonVoicePath + "Other/" + strLanguagePath + "/" + busLineModel.getDeparturePrompt() + ".mp3");
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/出站音2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/出站音2.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/Out2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/Out2.mp3");
                    }
                }

                if (new File(commonVoicePath + "Extend/" + strLanguagePath + "/" + busLineModel.getDepartureExpansion() + ".mp3").exists()) {
                    busVoiceList.add(commonVoicePath + "Extend/" + strLanguagePath + "/" + busLineModel.getDepartureExpansion() + ".mp3");
                }

//                if ((strExternalSound).trim().equals("是")) {//出站外音： 外音1.mp3 + （线路名称） +  外音2.mp3  +  外音3.mp3 + （终点站） + 外音4.mp3
//                    addExternalVoice(commonVoicePath, busLineModel, lineNameVoicePath, strLanguagePath);
//                }
                break;
            case 3://终点前站出站播报：终点音1.mp3  + 终点音2.mp3  + （终点站） +  终点音3.mp3

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/终点音1.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/终点音1.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/End1.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/End1.mp3");
                    }
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/终点音2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/终点音2.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/End2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/End2.mp3");
                    }
                }

                if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3").exists()) {
                    busVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3");
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/终点音3.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/终点音3.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/End3.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/End3.mp3");
                    }
                }

                break;
            case 4://终点进站播报：终点音2.mp3 +（终点站） + 终点音4.mp3

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/终点音2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/终点音2.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/End2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/End2.mp3");
                    }
                }

                if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3").exists()) {
                    busVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3");
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/终点音4.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/终点音4.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/End4.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/End4.mp3");
                    }
                }

                break;
            case 5://友情

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/终点音2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/终点音2.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/End2.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/End2.mp3");
                    }
                }

                if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3").exists()) {
                    busVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + busLineModel.getBusSound() + ".mp3");
                }

                if (!strLanguagePath.trim().equals("voiceE")) {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/终点音4.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/终点音4.mp3");
                    }
                } else {
                    if (new File(commonVoicePath + "Common/" + strLanguagePath + "/End4.mp3").exists()) {
                        busVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/End4.mp3");
                    }
                }

                break;
        }
    }

    private void addExternalVoice(String commonVoicePath, BusLineModel busLineModel, String
            lineNameVoicePath, String strLanguagePath) {

        if (!strLanguagePath.trim().equals("voiceE")) {
            if (new File(commonVoicePath + "Common/" + strLanguagePath + "/外音1.mp3").exists()) {
                busExternalVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/外音1.mp3");
            }
        } else {
            if (new File(commonVoicePath + "Common/" + strLanguagePath + "/External1.mp3").exists()) {
                busExternalVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/External1.mp3");
            }
        }

        if (new File(lineNameVoicePath + "/" + strLanguagePath + "/" + busLineModel.getBusLineName() + ".mp3").exists()) {
            busExternalVoiceList.add(lineNameVoicePath + "/" + strLanguagePath + "/" + busLineModel.getBusLineName() + ".mp3");
        }

        if (!strLanguagePath.trim().equals("voiceE")) {
            if (new File(commonVoicePath + "Common/" + strLanguagePath + "/外音2.mp3").exists()) {
                busExternalVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/外音2.mp3");
            }
        } else {
            if (new File(commonVoicePath + "Common/" + strLanguagePath + "/External2.mp3").exists()) {
                busExternalVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/External2.mp3");
            }
        }

        if (!strLanguagePath.trim().equals("voiceE")) {
            if (new File(commonVoicePath + "Common/" + strLanguagePath + "/外音3.mp3").exists()) {
                busExternalVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/外音3.mp3");
            }
        } else {
            if (new File(commonVoicePath + "Common/" + strLanguagePath + "/External3.mp3").exists()) {
                busExternalVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/External3.mp3");
            }
        }

        if (new File(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusSound() + ".mp3").exists()) {
            busExternalVoiceList.add(busLineModel.getBusFilePath() + "/" + strLanguagePath + "/" + AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusSound() + ".mp3");
        }

        if (!strLanguagePath.trim().equals("voiceE")) {
            if (new File(commonVoicePath + "Common/" + strLanguagePath + "/外音4.mp3").exists()) {
                busExternalVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/外音4.mp3");
            }
        } else {
            if (new File(commonVoicePath + "Common/" + strLanguagePath + "/External4.mp3").exists()) {
                busExternalVoiceList.add(commonVoicePath + "Common/" + strLanguagePath + "/External4.mp3");
            }
        }
    }

    private StringBuffer sbContent = null;

    private void systemDisposeVoice(int broadcastType, BusLineModel busLineModel) {
        sbContent = new StringBuffer();
        switch (broadcastType) {
            case 0://起点出站
                String content = "乘客朋友们，欢迎您乘坐" + busLineModel.getBusLineName() + "路公共汽车，本车由" + AppApplication.listBusLine.get(0).getBusName() +
                        "，开往" + AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName() + "，途径";
                for (BusLineModel busLineModel1 : AppApplication.listBusLine) {
                    if (busLineModel1.getIMajorStation() != null && !busLineModel1.getIMajorStation().trim().equals("")) {
                        if (busLineModel1.getIMajorStation().trim().equals("大站")) {
                            content += busLineModel1.getBusName();
                        }
                    }
                    busLineModel1 = null;
                }
                content += "等站，请您按次序乘车，谢谢合作,下一站是" + busLineModel.getBusName();
                sbContent.append(content);
                break;
            case 1://进站播报
                sbContent.append(busLineModel.getBusName() + "到了,需要下车的乘客,请从后门下车");
                break;
            case 2://出站播报
                sbContent.append("刚上车的乘客，请您往里走，请坐好站稳，下一站是" + busLineModel.getBusName() + "，需要下车的乘客，请做好下车准备");
                break;
            case 3://终点前站出站播报
                sbContent.append("下一站是终点站，" + busLineModel.getBusName() + "，请您携带好自己行李物品，准备下车");
                break;
            case 4://终点进站播报
                sbContent.append("终点站" + busLineModel.getBusName() + "到了，请您携带好自己行李物品，准备下车");
                break;
        }
        if (sbContent.length() > 0) {
            stopTTS();
            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
            voicePlayOperationParam.setOperation(2);
            voicePlayOperationParam.setContent(sbContent.toString());
            initMediaPlayer(voicePlayOperationParam);
        }
        busLineModel = null;
    }

    /**
     * 服务语音
     *
     * @param serviceNo
     */
    private void serviceVoice(int serviceNo) {
        if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
            stopBusVoicePlay();
            busVoiceList.clear();
            busExternalVoiceList.clear();
            addServiceVoice(serviceNo, "voiceD");

            if (((String) SPUserInfoUtils.get(this, "IfEnglish", "否")).trim().equals("是")) {
                addServiceVoice(serviceNo, "voiceE");
            }

            if (((String) SPUserInfoUtils.get(this, "IfDialect", "否")).trim().equals("是")) {
                addServiceVoice(serviceNo, "voiceF");
            }
            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
            voicePlayOperationParam.setOperation(1);
            switch (serviceNo) {
                case 0:
                case 9:
//                    playServerVoice(false);
                    voicePlayOperationParam.setiInner(false);
                    initMediaPlayer(voicePlayOperationParam);
                    break;
                default:
//                    playServerVoice(true);
                    voicePlayOperationParam.setiInner(true);
                    initMediaPlayer(voicePlayOperationParam);
                    break;
            }

        }
    }

    private void addServiceVoice(int serviceNo, String strLanguagePath) {
        if (!strLanguagePath.trim().equals("voiceE")) {
            if (new File(AppApplication.listBusLine.get(0).getBusFilePath().substring(0, AppApplication.listBusLine.get(0).getBusFilePath().lastIndexOf("/Bus")) + "/CommonSounds/" + "Common/" + strLanguagePath + "/服务音" + serviceNo + ".mp3").exists()) {
                busVoiceList.add(AppApplication.listBusLine.get(0).getBusFilePath().substring(0, AppApplication.listBusLine.get(0).getBusFilePath().lastIndexOf("/Bus")) + "/CommonSounds/" + "Common/" + strLanguagePath + "/服务音" + serviceNo + ".mp3");
            }
        } else {
            if (new File(AppApplication.listBusLine.get(0).getBusFilePath().substring(0, AppApplication.listBusLine.get(0).getBusFilePath().lastIndexOf("/Bus")) + "/CommonSounds/" + "Common/" + strLanguagePath + "/Service" + serviceNo + ".mp3").exists()) {
                busVoiceList.add(AppApplication.listBusLine.get(0).getBusFilePath().substring(0, AppApplication.listBusLine.get(0).getBusFilePath().lastIndexOf("/Bus")) + "/CommonSounds/" + "Common/" + strLanguagePath + "/Service" + serviceNo + ".mp3");
            }
        }
    }

    private MediaPlayer musicPlayer = null;
    private MediaPlayer musicPlayer2 = null;
    private Timer timerPlayer = null;
    private List<String> busVoiceList = new ArrayList<String>();
    private List<String> busExternalVoiceList = new ArrayList<String>();
    private int plaIndex = 0;

    /**
     * 服务语音
     */
    private void playServerVoice(boolean iInner) {
        plaIndex = 0;
        if (iInner) {
            controlHorn(true, false, false, 0);
        } else {
            controlHorn(false, true, false, 0);
        }

        if (busVoiceList.size() > 0) {
            createNextMediaPlayer(busVoiceList.get(plaIndex));
        }
    }

    private void playSpeeding() {
        plaIndex = 0;
        controlHorn(false, false, true, 0);
        if (busVoiceList.size() > 0) {
            createNextMediaPlayer(busVoiceList.get(plaIndex));
        }
    }

    /**
     * 报站语音
     */
    private void playBusVoice() {
        plaIndex = 0;
        controlHorn(true, false, false, 0);
        if (busVoiceList.size() > 0) {
            createNextMediaPlayer(busVoiceList.get(plaIndex));
        }

//        musicPlayer = MediaPlayer.create(this, Uri.parse(busVoiceList.get(plaIndex)));
//        musicPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
//            @Override
//            public void onPrepared(MediaPlayer mediaPlayer) {
//                Log.d("musicPlayer", "播放延时.");
//
//                timerPlayer = new Timer();
//                timerPlayer.schedule(new TimerTask() {
//                    @Override
//                    public void run() {
//                        musicPlayer.start();
//                    }
//                }, 50);
//            }
//        });
//        plaIndex++;
//        if (busVoiceList.size() > plaIndex) {
//            createNextMediaPlayer(busVoiceList.get(plaIndex));
//        }


//        if (musicPlayer == null) {
//            musicPlayer = new MediaPlayer();
//            // 监听音频播放完的代码，实现音频的自动循环播放
//            musicPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
//                @Override
//                public void onCompletion(MediaPlayer arg0) {
//                    if (arg0.isPlaying()) {
//                        arg0.stop();
//                    }
//                    plaIndex++;
//                    if (busVoiceList.size() > plaIndex) {
//                        addPlayDataSource(busVoiceList.get(plaIndex));
//                    }
//                }
//            });
//
//            musicPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
//                @Override
//                public boolean onError(MediaPlayer mp, int what, int extra) {
//                    // TODO Auto-generated method stub
//                    return false;
//                }
//            });
//            try {
//                Uri uri = Uri.parse(busVoiceList.get(0));
//                musicPlayer.setDataSource(this, uri);
//                musicPlayer.setOnPreparedListener(onPreparedListener);
//                musicPlayer.prepare();
//                musicPlayer.start();
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//
//        } else {
//            addPlayDataSource(busVoiceList.get(0));
//        }
    }

    /**
     * 发车提醒
     */
    private void departRemind() {
        int state = (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0);
        if (state == 2) {
            String dataTime = (String) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DEPARTURETIME, "");
            if (!JavaUtils.isEmpty(dataTime)) {
                try {
                    String dataSize = JavaUtils.compareDifferTimeSize(dataTime, JavaUtils.dateToString(new Date()));
                    String[] dataSizeArray = dataSize.trim().split(",");
                    if (dataSizeArray[0].equals("0")) {
                        if (Integer.valueOf(dataSizeArray[1]) >= 0 && Integer.valueOf(dataSizeArray[2]) >= 0) {
                            int timerInterval = (Integer.valueOf(dataSizeArray[1]) * 60) + Integer.valueOf(dataSizeArray[2]);
                            if (timerInterval > 0) {
                                if (((timerInterval - 60) * 1000) <= 0) {
                                    startDispatchTimer(0, (timerInterval * 1000));
                                } else {
                                    startDispatchTimer(((timerInterval - 60) * 1000), (timerInterval * 1000));
                                }
                            }
                        }
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 关闭调度Tip
     */
    private void reverseCloseTip() {
        releaseCloseTipTimer();
        closeTimerTip = new Timer();
        closeTimerTip.schedule(new TimerTask() {
            @Override
            public void run() {
                //do something
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (dialogSingleView != null) {
                            dialogSingleView.dismiss();
                            dialogSingleView = null;
                        }
                    }
                });
            }
        }, 30000);
    }

    private Timer closeTimerTip;

    private void releaseCloseTipTimer() {
        if (closeTimerTip != null) {
            closeTimerTip.cancel();
            closeTimerTip = null;
        }
    }

    private Timer timer;
    private Timer timer1;
    private DialogSingleView dialogSingleView = null;

    /**
     * 发车调度任务
     *
     * @param interval1
     * @param interval2
     */
    private void startDispatchTimer(int interval1, int interval2) {
        reverseDispatchTimer();
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                //do something
                if (MainActivity.this != null) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                            voicePlayOperationParam.setOperation(3);
                            voicePlayOperationParam.setContent("请于1分钟后发车");
                            initMediaPlayer(voicePlayOperationParam);
                        }
                    });
                }
            }
        }, interval1);

        timer1 = new Timer();
        timer1.schedule(new TimerTask() {
            @Override
            public void run() {
                if (MainActivity.this != null) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                            voicePlayOperationParam.setOperation(3);
                            voicePlayOperationParam.setContent("发车时间到了,请确认");
                            initMediaPlayer(voicePlayOperationParam);
                            if (dialogSingleView != null) {
                                dialogSingleView.dismiss();
                                dialogSingleView = null;
                            }
                            reverseCloseTip();
                            dialogSingleView = new DialogSingleView.Builder(MainActivity.this).setContent("发车时间到了，请发车.").setOnOKClickListener(new DialogSingleView.OnOKCancelClickListener() {
                                @Override
                                public void onOKClick() {
                                    int state = (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0);
                                    if (state == 2) {
                                        if (AppApplication.currentBusLineModel != null) {
                                            if (dispatchProtocol.trim().equals("DVR")) {
                                                assembleFirstStationReport(1, AppApplication.currentBusLineModel);
                                            } else if (dispatchProtocol.trim().equals("ALINK")) {
                                                assembleFirstStationReport(2, AppApplication.currentBusLineModel);
                                            }
                                        }
                                    }
                                    dialogSingleView.dismiss();
                                }
                            }).build();
                            dialogSingleView.show();
                        }
                    });
                }
            }
        }, interval2);
    }

    /**
     * 释放发车调度任务
     */
    private void reverseDispatchTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }

        if (timer1 != null) {
            timer1.cancel();
            timer1 = null;
        }
    }

    private boolean isMainInner = false;
    private boolean isMainExternal = false;
    private int musicVolume = 0;

    /**
     * 控制内外喇叭
     *
     * @param iInner    内喇叭
     * @param iExternal 外喇叭
     * @param operation 操作 0:报站 1:喊话
     */
    private void controlHorn(boolean iInner, boolean iExternal, boolean iTTS, int operation) {
        isMainInner = iInner;
        isMainExternal = iExternal;
        Gpio.writeGpio('i', 8, iInner ? 1 : 0);//内喇叭 1:打开 0:关闭
        Gpio.writeGpio('i', 9, iExternal ? 1 : 0);//外喇叭 1:打开 0:关闭
        Gpio.writeGpio('b', 9, iTTS ? 1 : 0);//TTS用的喇叭 1:打开 0:关闭

        if (operation == 0) {
            if (iInner) {
                int innerVolume = Integer.valueOf((String) SPUserInfoUtils.get(this, "InnerVolume", "7"));
                musicVolume = innerVolume;
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, innerVolume, 0);
            }

            if (iExternal) {
                int outsideVolume = Integer.valueOf((String) SPUserInfoUtils.get(this, "ExternalVolume", "7"));
                musicVolume = outsideVolume;
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, outsideVolume, 0);
            }

            if (iTTS) {
                int dispatchVolume = Integer.valueOf((String) SPUserInfoUtils.get(this, "DispatchVolume", "7"));
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, dispatchVolume, 0);
            }
        } else if (operation == 2) {
            if (iInner) {
                int innerVolume = Integer.valueOf((String) SPUserInfoUtils.get(this, "TTSInnerVolume", "7"));
                musicVolume = innerVolume;
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, innerVolume, 0);
            }

            if (iExternal) {
                int outsideVolume = Integer.valueOf((String) SPUserInfoUtils.get(this, "TTSExternalVolume", "7"));
                musicVolume = outsideVolume;
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, outsideVolume, 0);
            }
        }
    }

    private void initMediaPlayer(VoicePlayOperationParam voicePlayOperationParam) {
        musicPlayer = null;
        musicPlayer = MediaPlayer.create(this, Uri.parse("/system/media/audio/notifications/Altair.ogg"));
        musicPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mediaPlayer) {
                musicPlayer.start();
            }
        });
        musicPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                stopBusVoicePlay();
                stopTTS();
                switch (voicePlayOperationParam.getOperation()) {
                    case 0:
                        playBusVoice();
                        break;
                    case 1:
                        playServerVoice(voicePlayOperationParam.isiInner());
                        break;
                    case 2:
                        playReportStationTTS(voicePlayOperationParam.getContent());
                        break;
                    case 3:
                        playDispatchTTS(voicePlayOperationParam.getContent());//TTS提醒
                        break;
                    case 4:
                        playSpeeding();
                        break;
                }
            }
        });
    }

    private void createNextMediaPlayer(String strPath) {
        LogUtils.d(TAG, "Inner MediaPath:" + strPath);
        musicPlayer = null;
        musicPlayer = MediaPlayer.create(this, Uri.parse(strPath));
        musicPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mediaPlayer) {
                musicPlayer.start();
            }
        });
        musicPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                plaIndex++;
                if (busVoiceList.size() > 0 && busVoiceList.size() > plaIndex) {
                    if (timerPlayer == null) {
                        timerPlayer = new Timer();
                    }
                    timerPlayer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            LogUtils.d(TAG, "Inner MediaPath:" + busVoiceList.get(plaIndex));
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    createNextMediaPlayer(busVoiceList.get(plaIndex));
                                }
                            });
                        }
                    }, 100);
                } else {
                    if (busExternalVoiceList.size() > 0) {
                        if (busVoiceList.size() > 0) {
                            plaIndex = 0;
                            busVoiceList.clear();
                        }
                        if (busExternalVoiceList.size() > 0 && busExternalVoiceList.size() > plaIndex) {
                            if (timerPlayer == null) {
                                timerPlayer = new Timer();
                            }
                            timerPlayer.schedule(new TimerTask() {
                                @Override
                                public void run() {
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (plaIndex == 0) {
                                                controlHorn(false, true, false, 0);
                                            }
                                            LogUtils.d(TAG, "External MediaPath:" + busExternalVoiceList.get(plaIndex));
                                            createNextMediaPlayer(busExternalVoiceList.get(plaIndex));
                                        }
                                    });
                                }
                            }, 150);
                        } else {
                            busExternalVoiceList.clear();
                            if (timerPlayer == null) {
                                timerPlayer = new Timer();
                            }
                            timerPlayer.schedule(new TimerTask() {
                                @Override
                                public void run() {
                                    controlHorn(false, false, false, 0);
                                }
                            }, 150);
                        }
                    } else {
                        busVoiceList.clear();
                        if (timerPlayer == null) {
                            timerPlayer = new Timer();
                        }
                        timerPlayer.schedule(new TimerTask() {
                            @Override
                            public void run() {
                                controlHorn(false, false, false, 0);
                            }
                        }, 350);
                    }
                }
            }
        });
    }


//    private void createNextMediaPlayer(String strPath) {
//        mNextPlayer = MediaPlayer.create(this, Uri.parse(strPath));
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
//            musicPlayer.setNextMediaPlayer(mNextPlayer);
//        }
//        musicPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
//            @Override
//            public void onCompletion(MediaPlayer mp) {
//                mp.release();
//                musicPlayer = mNextPlayer;
//                plaIndex++;
//                if (busVoiceList.size() > 0 && busVoiceList.size() > plaIndex) {
//                    createNextMediaPlayer(busVoiceList.get(plaIndex));
//                } else {
//                    if (busExternalVoiceList.size() > 0) {
//                        if (busVoiceList.size() > 0) {
//                            busVoiceList.clear();
//                            plaIndex = 0;
//                        }
//
//                        if (busExternalVoiceList.size() > 0 && busExternalVoiceList.size() > plaIndex) {
////                            controlHorn(false, true);
////                            Log.d(TAG, "busExternalVoiceList:" + busExternalVoiceList.get(plaIndex));
////                            createNextMediaPlayer(busExternalVoiceList.get(plaIndex));
//                        }
//                    }
//                }
//            }
//        });
//    }

    private void playReportStationTTS(String txtContent) {
        stopTTS();
        controlHorn(true, true, false, 2);
        if (systemTTS != null) {
            systemTTS.playText(txtContent);
        }
    }


    private void playDispatchTTS(String txtContent) {
        stopTTS();
        controlHorn(false, false, true, 0);
        if (systemTTS != null) {
            systemTTS.playText(txtContent);
        }
    }

    /**
     * 整点报时
     *
     * @param hour 小时
     */
    private void nowTime(int hour) {
        if (AppApplication.listBusLine != null && AppApplication.listBusLine.get(0) != null) {
            stopBusVoicePlay();
            busVoiceList.clear();
            busExternalVoiceList.clear();
            addNowTime(hour, "voiceD");

            if (((String) SPUserInfoUtils.get(this, "IfEnglish", "否")).trim().equals("是")) {
                addNowTime(hour, "voiceE");
            }

            if (((String) SPUserInfoUtils.get(this, "IfDialect", "否")).trim().equals("是")) {
                addNowTime(hour, "voiceF");
            }
//            playBusVoice();
            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
            voicePlayOperationParam.setOperation(0);
            initMediaPlayer(voicePlayOperationParam);
        }
    }

    private void addNowTime(int hour, String strLanguagePath) {
        if (new File(AppApplication.listBusLine.get(0).getBusFilePath().substring(0, AppApplication.listBusLine.get(0).getBusFilePath().lastIndexOf("/Bus")) + "/CommonSounds/" + "Clock/" + strLanguagePath + "/" + hour + ".mp3").exists()) {
            busVoiceList.add(AppApplication.listBusLine.get(0).getBusFilePath().substring(0, AppApplication.listBusLine.get(0).getBusFilePath().lastIndexOf("/Bus")) + "/CommonSounds/" + "Clock/" + strLanguagePath + "/" + hour + ".mp3");
        }
    }

    private void addPlayDataSource(String strPath) {
        try {
            Uri uri = Uri.parse(strPath);
            musicPlayer.reset();
            musicPlayer.setDataSource(this, uri);
            musicPlayer.prepareAsync();
        } catch (IllegalArgumentException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (SecurityException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalStateException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * 停止语音
     */
    private void stopBusVoicePlay() {
        controlHorn(false, false, false, 0);
        if (timerPlayer != null) {
            timerPlayer.cancel();
            timerPlayer = null;
        }
        try {
            if (musicPlayer2 != null) {
                if (musicPlayer2.isPlaying()) {
                    musicPlayer2.stop();
                }
            }

            if (musicPlayer != null) {
                if (musicPlayer.isPlaying()) {
                    musicPlayer.stop();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //.............485串口通信 start...............//
    private Serial485Control mSerial485Control = null;

    /**
     * 打开485串口
     */
    private void open485SerialPort() {
        try {
            Gpio.writeGpio('b', 3, 1);//关闭发IO
            String baudRate = (String) SPUserInfoUtils.get(this, "RS485Baud", "9600");
            mSerial485Control = new Serial485Control(baudRate);
            mSerial485Control.open();
            send485Thread = new Send485Thread();
            send485Thread.start();
        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private class Serial485Control extends SerialHelper {

        public Serial485Control(String baudRate) {
            super("/dev/ttyS5", baudRate);
        }

        protected void onDataReceived(ComBean paramComBean) {
            paramComBean = null;
        }
    }

    private Send485Thread send485Thread;

    private class Send485Thread extends Thread {

        private boolean suspend = false;
        private boolean iWriteGpio = false;

        private LinkedList<byte[]> paramArrayByte = new LinkedList<byte[]>();

        public void setSuspend(boolean suspend) {
            this.suspend = suspend;
        }

        public synchronized void send(byte[] paramArrayOfByte) {
            this.paramArrayByte.add(paramArrayOfByte);
        }

        @Override
        public void run() {
            super.run();

            while (!suspend) {

                if (paramArrayByte.size() > 0) {

                    if (!iWriteGpio) {
                        Gpio.writeGpio('b', 3, 0);//打开发IO
                        iWriteGpio = true;
                        try {
                            Thread.sleep(50);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }

                    if (mSerial485Control != null && mSerial485Control.isOpen()) {
                        byte[] paramTmp = this.paramArrayByte.removeFirst();
                        LogUtils.d(TAG, "Send485Thread send:" + JavaUtils.bytesToHexString(paramTmp, paramTmp.length));
                        mSerial485Control.send(paramTmp);
                        paramTmp = null;
                    }

                    try {
                        Thread.sleep(600);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                if (paramArrayByte.size() <= 0) {
                    try {
                        Thread.sleep(700);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    if (iWriteGpio) {
                        Gpio.writeGpio('b', 3, 1);//关闭发IO
                        iWriteGpio = false;
                    }

                }
            }
        }
    }

    /**
     * 关闭485串口
     */
    private void close485SerialPort() {
        if (send485Thread != null) {
            send485Thread.setSuspend(true);
            try {
                send485Thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        if (mSerial485Control != null && mSerial485Control.isOpen()) {
            mSerial485Control.close();
        }
    }
    //.............485串口通信 end...............//


    //.............GPS自动报站 start...............//
    boolean Running = true;
    private String iOpenSpeeding;

    /**
     * 打开串口，GPS的
     */
    private void openGPSPort() {
        iOpenSpeeding = (String) SPUserInfoUtils.get(this, "IfSpeed", "否");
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


    private GPSThread gpsThread;

    class GPSThread extends Thread {
        String strGPSMsg;
        byte[] temp = null;

        @Override
        public void run() {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            while (Running) {
                if (AppApplication.opd != null) {
                    strGPSMsg = AppApplication.opd.readMes();
                    if (strGPSMsg.length() > 0) {
                        temp = null;
                        temp = new byte[strGPSMsg.length()];
                        temp = Function.StringToByte2(strGPSMsg, "GB2312");
                        GPSMonitor.getPortData(temp, temp.length, gpsSerialPortResultListener);
                    } else {
                        if (MainActivity.this != null) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    AppApplication.gpsState = invalid;
                                    if (tvLocationGps != null) {
                                        tvLocationGps.setText(String.format(gpsValue, AppApplication.gpsState));
                                        tvMileage.setText("0");
                                        tvVideoMileage.setText("0km/h");
                                    }

                                    if (tvSatellites != null) {
                                        tvSatellites.setText(String.format(satellitesValue, invalid));
                                    }
                                }
                            });
                        }
                    }
                }
            }
        }
    }

    private GPSOperationParam gpsOperationParam = new GPSOperationParam();
    private GPSReportStationResult gpsReportStationResult = null;
    private long speedTime = 0l;
    private long intervalTime = 0l;
    private boolean iSpeed = false;
    private boolean iGpsInit = false;
    private boolean iWarning = true;
    private GPSSerialPortResultListener gpsSerialPortResultListener = new GPSSerialPortResultListener() {
        String longitudeTmp = "";
        String langitudeTmp = "";
        private BusLineModel busLineModel = null;
        String speedTmp;
//        String dd;

        @Override
        public void onSuccessResult() {
            if (GPSMonitor.bValidData) {
                if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
                    if (GPSMonitor.wszLongitude != null && !GPSMonitor.wszLongitude.trim().equals("") && GPSMonitor.wszLatitude != null && !GPSMonitor.wszLatitude.trim().equals("")) {
                        //是否处理超速
                        LogUtils.d(TAG, "iOpenSpeeding：" + iOpenSpeeding + "，iWarning" + iWarning);
                        if ("是".equals(iOpenSpeeding) && iWarning) {
                            speedTmp = GPSMonitor.wSpeed;
                            if (speedTmp != null && !speedTmp.trim().equals("")) {
                                if (!speedLimit.trim().equals("") && JavaUtils.isNumeric(speedLimit)) {
                                    speedTmp = String.valueOf((Double.valueOf(GPSMonitor.wSpeed.trim()) * 1.852));
                                    LogUtils.d(TAG, "speedTmp：" + speedTmp + "，speedLimit" + speedLimit);
                                    if (Float.valueOf(speedTmp) > Float.valueOf(speedLimit.trim()) - 4) {
                                        if (iSpeed) {
                                            if (musicPlayer == null || !musicPlayer.isPlaying()) {
                                                long lSpeed = System.currentTimeMillis() - speedTime;
                                                if (lSpeed > 2000) {
                                                    long intervalTimeTmp = System.currentTimeMillis() - intervalTime;
                                                    if (intervalTimeTmp > 1000) {
                                                        intervalTime = System.currentTimeMillis();

                                                        if (isNextStation) {
                                                            busLineModel = AppApplication.listBusLine.get((currentStation - 1));
                                                        } else {
                                                            busLineModel = AppApplication.listBusLine.get((currentStation));
                                                        }

                                                        ReportInfoModel reportInfoModel = new ReportInfoModel();
                                                        reportInfoModel.setBusLineName(busLineModel.getBusLineName());
                                                        reportInfoModel.setDirection(busLineModel.getDirection());
                                                        reportInfoModel.setBusName(busLineModel.getBusName());
                                                        if (busLineModel.getSpeedLimit() != null && !busLineModel.getSpeedLimit().trim().equals("")) {
                                                            reportInfoModel.setSpeedLimit(Integer.valueOf(busLineModel.getSpeedLimit().trim()));
                                                        } else {
                                                            reportInfoModel.setSpeedLimit(0);
                                                        }
                                                        reportInfoModel.setStartTime((speedTime / 1000));
                                                        reportInfoModel.setContinueTime((lSpeed / 1000));
                                                        reportInfoModel.setSpeed(Float.valueOf(speedTmp).intValue());

                                                        //上报超速信息
                                                        if (dispatchProtocol.trim().equals("DVR")) {
                                                            assembleSpeedReport(1, reportInfoModel);
                                                        } else if (dispatchProtocol.trim().equals("ALINK")) {
                                                            assembleSpeedReport(2, reportInfoModel);
                                                        }

                                                        runOnUiThread(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                LogUtils.d(TAG, "准备处理超速音逻辑");
                                                                speedVoice(busLineModel);
                                                                busLineModel = null;
                                                            }
                                                        });
                                                        reportInfoModel = null;

                                                    }
                                                }
                                            }
                                        } else {
                                            speedTime = System.currentTimeMillis();
                                        }
                                        iSpeed = true;
                                    } else {
                                        iSpeed = false;
                                        speedTime = System.currentTimeMillis();
                                    }
                                } else {
                                    iSpeed = false;
                                }
                            } else {
                                iSpeed = false;
                            }
                        }

                        //经纬度转成度
                        langitudeTmp = GPSMonitor.wszLatitude;
                        double ff = Double.valueOf(langitudeTmp) / 100;
                        String[] langitudes = String.valueOf(ff).split("\\.");
                        String dd = langitudes[1].substring(0, 2) + "." + langitudes[1].substring(2);
                        double latValue = ((Double.valueOf(dd) / 60) + Double.valueOf(langitudes[0]));
//                        dd = langitudeTmp.substring(0, 2);
//                        double ff = Double.valueOf(langitudeTmp.substring(2)) / 60;
//                        double latValue = (Double.valueOf(dd) + ff);

                        longitudeTmp = GPSMonitor.wszLongitude;
//                        dd = longitudeTmp.substring(0, 3);
//                        ff = Double.valueOf(longitudeTmp.substring(3)) / 60;
//                        double longValue = (Double.valueOf(dd) + ff);
                        ff = Double.valueOf(longitudeTmp) / 100;
                        langitudes = String.valueOf(ff).split("\\.");
                        dd = langitudes[1].substring(0, 2) + "." + langitudes[1].substring(2);
                        double longValue = ((Double.valueOf(dd) / 60) + Double.valueOf(langitudes[0]));

                        //组成自动gps报站参数
                        gpsOperationParam.setcLong(Double.valueOf(String.format(Locale.CHINA, "%.6f", longValue)));
                        gpsOperationParam.setcLat(Double.valueOf(String.format(Locale.CHINA, "%.6f", latValue)));
                        gpsOperationParam.setAltitude(GPSMonitor.wAltitude);
                        gpsOperationParam.setAngle(0.0);
                        if (GPSMonitor.wCourse != null && !GPSMonitor.wCourse.trim().equals("")) {
                            gpsOperationParam.setAngle(Double.valueOf(GPSMonitor.wCourse));
                        }
                        if (isNextStation) {
                            gpsOperationParam.setiStationInner(false);
                        } else {
                            gpsOperationParam.setiStationInner(true);
                        }

                        if (gpsReportStationResult != null) {
                            if (gpsReportStationResult.getBusLineModel() != null) {
                                gpsOperationParam.setBusLineModel(gpsReportStationResult.getBusLineModel());
                            }
                        } else {
                            gpsOperationParam.setBusLineModel(AppApplication.listBusLine.get(0));
                        }

                        //请求自动gps报站数据
                        gpsReportStationResult = null;
                        gpsReportStationResult = mvpPresenter.getGpsRStationInfo(gpsOperationParam);
                        if (gpsReportStationResult.getOperationType() == 0) {
                            if (gpsReportStationResult.getBusLineModel().getBusNo() == AppApplication.listBusLine.size() - 1) {
                                gpsOperationParam.setiInitSite(true);
                            }
                        } else if (gpsReportStationResult.getOperationType() == 2) {
                            gpsReportStationResult.setBusLineModel(null);
                        }
                    }
                }
            }

            if (tvLocationGps != null) {
                if (GPSMonitor.bValidData) {

                    if (!effective.equals(AppApplication.gpsState) || AndroidUtils.isEmpty(tvLocationGps.getText()) || -1 == tvLocationGps.getText().toString().indexOf(effective)) {
                        AppApplication.gpsState = effective;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                tvLocationGps.setText(String.format(gpsValue, AppApplication.gpsState));
                            }
                        });
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (GPSMonitor.wSpeed != null && !GPSMonitor.wSpeed.trim().equals("")) {
                                speedTmp = String.valueOf((Double.valueOf(GPSMonitor.wSpeed.trim()) * 1.852));
                                if ((speedTmp != null) && !speedTmp.trim().equals("")) {
                                    int iSpeed = Float.valueOf(speedTmp).intValue();
                                    if (iSpeed > 2) {
                                        tvMileage.setText(String.valueOf(iSpeed));
                                        tvVideoMileage.setText(iSpeed + "km/h");
                                    } else {
                                        tvMileage.setText("0");
                                        tvVideoMileage.setText("0km/h");
                                    }
                                }
                            }

                            if (gpsReportStationResult != null) {
                                automaticSwitchCurrentStation(gpsReportStationResult);
                            }
                        }
                    });

                } else {
                    AppApplication.gpsState = invalid;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvLocationGps.setText(String.format(gpsValue, AppApplication.gpsState));
                            tvMileage.setText("0");
                            tvVideoMileage.setText("0km/h");
                        }
                    });
                }
            }


            //更新页面状态
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (tvSatellites != null) {
                        tvSatellites.setText(String.format(satellitesValue, "" + GPSMonitor.wUsedSatellites_gps));
                    }
//                    if (tvLocationGps != null) {
//                        if (GPSMonitor.bValidData) {
//                            AppApplication.gpsState = getResources().getString(R.string.effective);
//                            tvLocationGps.setText(String.format(gpsValue, AppApplication.gpsState));
//                            speedTmp = String.valueOf((Double.valueOf(GPSMonitor.wSpeed.trim()) * 1.852));
//                            if ((speedTmp != null) && !speedTmp.trim().equals("")) {
//                                int iSpeed = Float.valueOf(speedTmp).intValue();
//                                if (iSpeed > 2) {
//                                    tvMileage.setText(String.valueOf(iSpeed));
//                                } else {
//                                    tvMileage.setText("0");
//                                }
//                            }
//
//                            if (gpsReportStationResult != null) {
//                                automaticSwitchCurrentStation(gpsReportStationResult);
//                            }
//                        } else {
//                            AppApplication.gpsState = getResources().getString(R.string.invalid);
//                            tvLocationGps.setText(String.format(gpsValue, AppApplication.gpsState));
//                            tvMileage.setText("0");
//                        }
//                    }

                    if (!iGpsInit) {
                        LogUtils.d(TAG, "wDate:" + GPSMonitor.wDate);
                        if (GPSMonitor.wDate != null && !GPSMonitor.wDate.trim().equals("") && GPSMonitor.wTime != null && !GPSMonitor.wTime.trim().equals("")) {
                            if (GPSMonitor.wDate.length() >= 6 && GPSMonitor.wTime.length() >= 6) {
                                if (Integer.valueOf(GPSMonitor.wDate.substring(4, 6)) >= 19) {
                                    Calendar setCalendar = Calendar.getInstance();
                                    setCalendar.set(Integer.valueOf("20" + GPSMonitor.wDate.substring(4, 6)),//年
                                            Integer.valueOf(GPSMonitor.wDate.substring(2, 4)) - 1,//月
                                            Integer.valueOf(GPSMonitor.wDate.substring(0, 2)),//日
                                            Integer.valueOf(GPSMonitor.wTime.substring(0, 2)) + 8,//时
                                            Integer.valueOf(GPSMonitor.wTime.substring(2, 4)),//分
                                            Integer.valueOf(GPSMonitor.wTime.substring(4, 6)));//秒
                                    LogUtils.d(TAG, "strDate:" + JavaUtils.dateToString(setCalendar.getTime()));
                                    ((AlarmManager) AppApplication.getContext().getSystemService(Context.ALARM_SERVICE)).setTime(setCalendar.getTimeInMillis());
                                    setCalendar = null;
                                    iGpsInit = true;
                                }
                            }

//                            AppApplication.calendar.set(Integer.valueOf("20" +  GPSMonitor.wDate.substring(4,6)),//年
//                                    Integer.valueOf(GPSMonitor.wDate.substring(2, 4)) - 1,//月
//                                    Integer.valueOf(GPSMonitor.wDate.substring(0, 2)),//日
//                                    Integer.valueOf(GPSMonitor.wTime.substring(0, 2)) + 8,//时
//                                    Integer.valueOf(GPSMonitor.wTime.substring(2, 4)),//分
//                                    Integer.valueOf(GPSMonitor.wTime.substring(4, 6)));//秒

//                            if (((String) SPUserInfoUtils.get(MainActivity.this, "IfIntegralPoint", "否")).trim().equals("是")) {
//                                if (AppApplication.calendar.get(Calendar.MINUTE) == 0) {// 当分钟为0报时
//                                    if (AppApplication.calendar.get(Calendar.SECOND) <= 5) {// 持续5秒报时
//                                        if (AppApplication.calendar.get(Calendar.SECOND) % 2 == 0) {
//                                            nowTime(AppApplication.calendar.get(Calendar.HOUR));
//                                        }
//                                    }
//                                }
//                            }
//                            tvDatetime.setText(JavaUtils.dateToString(AppApplication.calendar.getTime(), "yyyy年MM月dd日 HH:mm:ss"));
                        }

                    }


                }
            });


        }

        @Override
        public void onFailResult() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    AppApplication.gpsState = invalid;
                    tvLocationGps.setText(String.format(gpsValue, AppApplication.gpsState));
                    tvMileage.setText("0");
                    tvVideoMileage.setText("0km/h");
                    if (tvSatellites != null) {
                        tvSatellites.setText(String.format(satellitesValue, invalid));
                    }
                }
            });
        }
    };
    //.............GPS自动报站 end...............//

    //...................倒车和中门视频 start....................//
    private MonitorThread monitorThread = null;
    private SurfaceView surfaceViewBackingup = null, surfaceViewMittertor = null, surfaceViewAvOut = null;
    private TextView tvBackingup = null, tvMittertor = null, tvAvOut = null;
    private Camera cameraBackingup = null, cameraMittertor = null, cameraAvOut = null;
    private Camera.Parameters paramBackingup = null, paramMittertor = null, paramAvOut = null;
    private boolean previewRunningBackingup = false, previewRunningMittertor = false, previewRunningAvOut = false, initSurface = false;
    private int operationStep = 0;
    private boolean isInitCamera = false;
    private boolean isFirstCamera = true;
    private int avCount = 0;
//    private int monitorCount=0;
    private long checkUpRange=0l;

    private class MonitorThread extends Thread {

        private boolean suspend = false;
        private boolean initMonitor = true;
        private long intervalTime = 0l;

        public void setSuspend(boolean suspend) {
            this.suspend = suspend;
        }

        public void setInitMonitor(boolean initMonitor) {
            this.initMonitor = initMonitor;
        }

        @Override
        public void run() {
            super.run();

            try {
                if (initMonitor) {
                    Thread.sleep(400);
                }

                if (initMonitor) {
                    Thread.sleep(400);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (initMonitor) {
                    Thread.sleep(200);
                }

                if (isFirstCamera) {
                    if (initMonitor) {
                        Thread.sleep(1000);
                    }
                    if (initMonitor) {
                        Thread.sleep(1000);
                    }
                    if (initMonitor) {
                        Thread.sleep(1000);
                    }
                    if (initMonitor) {
                        Thread.sleep(1000);
                    }
                    if (initMonitor) {
                        Thread.sleep(1000);
                    }
                    if (initMonitor) {
                        Thread.sleep(1000);
                    }
                    if (initMonitor) {
                        Thread.sleep(1000);
                    }
                }

            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            while (!suspend) {

                int gpio13 = Gpio.readGpio('h', 13);
                int gpio14 = Gpio.readGpio('h', 14);

                if (gpio13 == 1 && gpio14 == 0) {
                    if (operationStep != 1 || !isInitCamera) {
                        Gpio.writeGpio('h', 12, 1);
                        try {
                            Thread.sleep(300);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        closeAvOutCamera();
                        closeBackingupCamera();
                        closeMittertorCamera();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                updateMonitor(1);
                            }
                        });

//                        InitCameraMittertor(holderM);

                        operationStep = 1;
                        if(!isInitCamera){
                            if((System.currentTimeMillis()-checkUpRange)>50000){
                                isInitCamera = true;
                            }else {
                                if((System.currentTimeMillis()-checkUpRange)<35000){
                                    try {
                                        Thread.sleep(3000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }else {
                                    try {
                                        Thread.sleep(5000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }
                                LogUtils.d(TAG,"operationStep:"+operationStep);
                            }
                        }
//                        intervalTime = System.currentTimeMillis();
                    }
                } else if (gpio13 == 0 && gpio14 == 1) {
                    if (operationStep != 2 || !isInitCamera) {
                        Gpio.writeGpio('h', 12, 1);
                        try {
                            Thread.sleep(300);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        closeAvOutCamera();
                        closeBackingupCamera();
                        closeMittertorCamera();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                updateMonitor(2);
                            }
                        });
//                        InitCameraBackingup(holderB);

                        operationStep = 2;
                        if(!isInitCamera){
                            if((System.currentTimeMillis()-checkUpRange)>50000){
                                isInitCamera = true;
                            }else {
                                if((System.currentTimeMillis()-checkUpRange)<35000){
                                    try {
                                        Thread.sleep(3000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }else {
                                    try {
                                        Thread.sleep(5000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }
                                LogUtils.d(TAG,"operationStep:"+operationStep);
                            }
                        }
//                        intervalTime = System.currentTimeMillis();
                    }
                } else if (gpio13 == 1 && gpio14 == 1) {
                    if (operationStep != 3 || !isInitCamera || avCount < 2) {
                        Gpio.writeGpio('h', 12, 1);
                        closeAvOutCamera();
                        closeBackingupCamera();
                        closeMittertorCamera();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                updateMonitor(5);
                            }
                        });
                        operationStep = 3;
                        if(!isInitCamera){
                            if((System.currentTimeMillis()-checkUpRange)>50000){
                                isInitCamera = true;
                            }else {
                                if((System.currentTimeMillis()-checkUpRange)<35000){
                                    try {
                                        Thread.sleep(3000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }else {
                                    try {
                                        Thread.sleep(5000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }
                                LogUtils.d(TAG,"operationStep:"+operationStep);
                            }
                        }
//                        intervalTime = System.currentTimeMillis();
                        avCount++;
                    }
                } else if (gpio13 == 0 && gpio14 == 0) {
                    if ((operationStep == 1 && operationStep != 4) || (operationStep == 4 && !isInitCamera)) {
                        Gpio.writeGpio('h', 12, 1);
                        try {
                            Thread.sleep(300);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        closeAvOutCamera();
                        closeBackingupCamera();
                        closeMittertorCamera();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                updateMonitor(2);
                            }
                        });

                        operationStep = 4;
                        if(!isInitCamera){
                            if((System.currentTimeMillis()-checkUpRange)>50000){
                                isInitCamera = true;
                            }else {
                                if((System.currentTimeMillis()-checkUpRange)<35000){
                                    try {
                                        Thread.sleep(3000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }else {
                                    try {
                                        Thread.sleep(5000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }
                                LogUtils.d(TAG,"operationStep:"+operationStep);
                            }
                        }
//                        intervalTime = System.currentTimeMillis();
                    } else if ((operationStep == 2 && operationStep != 5) || (operationStep == 5 && !isInitCamera) || (operationStep == 0 && !isInitCamera)) {
                        Gpio.writeGpio('h', 12, 1);
                        try {
                            Thread.sleep(300);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        closeAvOutCamera();
                        closeBackingupCamera();
                        closeMittertorCamera();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                updateMonitor(1);
                            }
                        });

//                        InitCameraMittertor(holderM);

                        operationStep = 5;
                        if(!isInitCamera){
                            if((System.currentTimeMillis()-checkUpRange)>50000){
                                isInitCamera = true;
                            }else {
                                if((System.currentTimeMillis()-checkUpRange)<35000){
                                    try {
                                        Thread.sleep(3000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }else {
                                    try {
                                        Thread.sleep(5000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }
                                LogUtils.d(TAG,"operationStep:"+operationStep);
                            }
                        }
//                        intervalTime = System.currentTimeMillis();
                    }
                }

                try {
                    Thread.sleep(350);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                if (isFirstCamera = false) {
                    Gpio.writeGpio('h', 12, 1);
                    closeAvOutCamera();
                    closeBackingupCamera();
                    closeMittertorCamera();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            updateMonitor(1);
                        }
                    });
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    closeAvOutCamera();
                    closeBackingupCamera();
                    closeMittertorCamera();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            updateMonitor(5);
                        }
                    });

                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    Gpio.writeGpio('h', 12, 0);
                    isFirstCamera = true;
                }

            }
        }
    }


//    private class MonitorThread extends Thread {
//
//        private boolean suspend = false;
//        private boolean initMonitor = true;
//        private long intervalTime = 0l;
//
//        public void setSuspend(boolean suspend) {
//            this.suspend = suspend;
//        }
//
//        public void setInitMonitor(boolean initMonitor) {
//            this.initMonitor = initMonitor;
//        }
//
//        @Override
//        public void run() {
//            super.run();
//
//            Gpio.writeGpio('h', 12, 1);
//            try {
//                Thread.sleep(400);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//
//            InitCameraMittertor(holderM);
//            InitCameraBackingup(holderB);
//
//        }
//    }

    private void updateMonitor(int what) {
        if (lyVideoImage != null) {
            switch (what) {
                case 1:
                    LogUtils.d(TAG, "中门视频");

                    lyVideoInfo.setVisibility(View.VISIBLE);
//                    surfaceViewMittertor.setVisibility(View.VISIBLE);
//                    surfaceViewBackingup.setVisibility(View.GONE);

                    surfaceViewAvOut = null;
                    surfaceViewMittertor = null;
                    surfaceViewBackingup = null;
                    tvBackingup = null;
                    tvMittertor = null;
                    tvAvOut = null;
                    lyVideoImage.removeAllViews();
                    lyVideoImage.addView(addSurfaceViewMittertor());
                    break;
                case 2:
                    LogUtils.d(TAG, "倒车视频");

                    lyVideoInfo.setVisibility(View.VISIBLE);
//                    surfaceViewMittertor.setVisibility(View.GONE);
//                    surfaceViewBackingup.setVisibility(View.VISIBLE);

                    surfaceViewAvOut = null;
                    surfaceViewMittertor = null;
                    surfaceViewBackingup = null;
                    tvBackingup = null;
                    tvMittertor = null;
                    tvAvOut = null;
                    lyVideoImage.removeAllViews();
                    lyVideoImage.addView(addSurfaceViewBackingup());
                    break;
                case 3:
                    LogUtils.d(TAG, "关闭全部视频");

                    lyVideoInfo.setVisibility(View.GONE);
//                    surfaceViewMittertor.setVisibility(View.GONE);
//                    surfaceViewBackingup.setVisibility(View.GONE);

                    surfaceViewAvOut = null;
                    surfaceViewMittertor = null;
                    surfaceViewBackingup = null;
                    tvBackingup = null;
                    tvMittertor = null;
                    tvAvOut = null;
                    lyVideoImage.removeAllViews();
                    break;
                case 4:
                    LogUtils.d(TAG, "中门视频和倒车视频");

                    lyVideoInfo.setVisibility(View.VISIBLE);
//                    surfaceViewMittertor.setVisibility(View.VISIBLE);
//                    surfaceViewBackingup.setVisibility(View.VISIBLE);

                    surfaceViewAvOut = null;
                    surfaceViewMittertor = null;
                    surfaceViewBackingup = null;
                    tvBackingup = null;
                    tvMittertor = null;
                    tvAvOut = null;
                    lyVideoImage.removeAllViews();
                    lyVideoImage.addView(addSurfaceViewBackingup());
                    lyVideoImage.addView(addSurfaceViewMittertor());
                    break;
                case 5:
                    LogUtils.d(TAG, "AV-OUT视频");

                    lyVideoInfo.setVisibility(View.VISIBLE);
//                    surfaceViewMittertor.setVisibility(View.GONE);
//                    surfaceViewBackingup.setVisibility(View.VISIBLE);

                    surfaceViewAvOut = null;
                    surfaceViewMittertor = null;
                    surfaceViewBackingup = null;
                    tvBackingup = null;
                    tvMittertor = null;
                    tvAvOut = null;
                    lyVideoImage.removeAllViews();
                    lyVideoImage.addView(addSurfaceViewAvOut());
                    break;
            }
        }
    }

//    private MonitorHandle monitorHandle = new MonitorHandle(this);
//
//    //定义静态内部类
//    private static class MonitorHandle extends Handler {
//        //弱引用，MainActivity,可以说其他activity视情况而定
//        private WeakReference<MainActivity> activityWeakReference;
//
//        public MonitorHandle(MainActivity activity) {//内部类构造函数
//            super();
//            this.activityWeakReference = new WeakReference<MainActivity>(activity);
//        }
//
//        @Override
//        public void handleMessage(Message msg) {
//
//            super.handleMessage(msg);
//            if (activityWeakReference.get() == null) {//判断引用不为空，否则直接返回
//                return;
//            }
//            final MainActivity activity = activityWeakReference.get();//获取弱引用对象
//            //执行操作 ，例如，我要操作activity的组件或者方法,
//
//        }
//    }

    private RelativeLayout addSurfaceViewAvOut() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        RelativeLayout relativeLayout = new RelativeLayout(this);
        relativeLayout.setLayoutParams(layoutParams);

        tvAvOut = new TextView(this);
        tvAvOut.setText(R.string.main_avout);
        tvAvOut.setTextAppearance(this, R.style.monitorTextStyle);
        tvAvOut.setTextColor(this.getResources().getColor(R.color.c_ff0000));
        tvAvOut.setPadding(14, 14, 0, 0);

        surfaceViewAvOut = new SurfaceView(this);
        surfaceViewAvOut.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
        surfaceViewAvOut.getHolder().addCallback(new surfaceViewAvOutCallback());
        surfaceViewAvOut.getHolder().setType(surfaceViewAvOut.getHolder().SURFACE_TYPE_PUSH_BUFFERS);

        relativeLayout.addView(surfaceViewAvOut);
        relativeLayout.addView(tvAvOut);
        return relativeLayout;
    }

    private RelativeLayout addSurfaceViewBackingup() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f);
        RelativeLayout relativeLayout = new RelativeLayout(this);
        relativeLayout.setLayoutParams(layoutParams);

        tvBackingup = new TextView(this);
        tvBackingup.setText(R.string.main_backingup);
        tvBackingup.setTextAppearance(this, R.style.monitorTextStyle);
        tvBackingup.setTextColor(this.getResources().getColor(R.color.c_ff0000));
        tvBackingup.setPadding(14, 14, 0, 0);

        surfaceViewBackingup = new SurfaceView(this);
        surfaceViewBackingup.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
        surfaceViewBackingup.getHolder().addCallback(new surfaceViewBackingupCallback());
        surfaceViewBackingup.getHolder().setType(surfaceViewBackingup.getHolder().SURFACE_TYPE_PUSH_BUFFERS);

        relativeLayout.addView(surfaceViewBackingup);
        relativeLayout.addView(tvBackingup);
        return relativeLayout;
    }

    private RelativeLayout addSurfaceViewMittertor() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f);
        RelativeLayout relativeLayout = new RelativeLayout(this);
        relativeLayout.setLayoutParams(layoutParams);

        tvMittertor = new TextView(this);
        tvMittertor.setText(R.string.main_mittertor);
        tvMittertor.setTextAppearance(this, R.style.monitorTextStyle);
        tvMittertor.setTextColor(this.getResources().getColor(R.color.c_ff0000));
        tvMittertor.setPadding(14, 14, 0, 0);

        surfaceViewMittertor = new SurfaceView(this);
        surfaceViewMittertor.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
        surfaceViewMittertor.getHolder().addCallback(new surfaceViewMittertorCallback());
        surfaceViewMittertor.getHolder().setType(surfaceViewMittertor.getHolder().SURFACE_TYPE_PUSH_BUFFERS);

        relativeLayout.addView(surfaceViewMittertor);
        relativeLayout.addView(tvMittertor);
        return relativeLayout;
    }

    SurfaceHolder holderA;

    private class surfaceViewAvOutCallback implements SurfaceHolder.Callback {

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width,
                                   int height) {
            // TODO Auto-generated method stub
            System.out.println("------surfaceChanged------");
            holderA = holder;
        }

        @Override
        public void surfaceCreated(final SurfaceHolder holder) {
            // TODO Auto-generated method stub
            System.out.println("------surfaceCreated------");
            new Thread() {
                public void run() {
                    InitCameraAvOut(holder);
                }
            }.start();
            holderA = holder;
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {
            // TODO Auto-generated method stub
            System.out.println("------surfaceDestroyed------");
            holder = null;
            closeAvOutCamera();
        }
    }


    SurfaceHolder holderB;

    private class surfaceViewBackingupCallback implements SurfaceHolder.Callback {

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width,
                                   int height) {
            // TODO Auto-generated method stub
            System.out.println("------surfaceChanged------");
            holderB = holder;
        }

        @Override
        public void surfaceCreated(final SurfaceHolder holder) {
            // TODO Auto-generated method stub
            System.out.println("------surfaceCreated------");
            new Thread() {
                public void run() {
                    InitCameraBackingup(holder);
                }
            }.start();
            holderB = holder;
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {
            // TODO Auto-generated method stub
            System.out.println("------surfaceDestroyed------");
            holder = null;
            closeBackingupCamera();
        }
    }

    SurfaceHolder holderM;

    private class surfaceViewMittertorCallback implements SurfaceHolder.Callback {
        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width,
                                   int height) {
            // TODO Auto-generated method stub
            System.out.println("------surfaceChanged------");
            holderM = holder;
        }

        @Override
        public void surfaceCreated(final SurfaceHolder holder) {
            // TODO Auto-generated method stub
            System.out.println("------surfaceCreated------");
            new Thread() {
                public void run() {
                    InitCameraMittertor(holder);
                }
            }.start();
            holderM = holder;
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {
            // TODO Auto-generated method stub
            System.out.println("------surfaceDestroyed------");
            holder = null;
            closeMittertorCamera();

        }
    }

    // 初始化camera
    private void InitCameraAvOut(SurfaceHolder surfaceHolder) {
        cameraAvOut = Camera.open(7); // 取得第一个摄像头
        paramAvOut = cameraAvOut.getParameters();// 获取param
        paramAvOut.setPreviewSize(720, 576);// 设置预览大小 PAL:720*576 NTSC:720*480
        paramAvOut.setPreviewFpsRange(4, 10);// 预览照片时每秒显示多少帧的范围张
        paramAvOut.setPictureFormat(ImageFormat.JPEG);// 图片形式
        paramAvOut.set("jpeg-quality", 95);
        paramAvOut.setPictureSize(1600, 900);
        cameraAvOut.setParameters(paramAvOut);

        try {
            cameraAvOut.setPreviewDisplay(surfaceHolder);// 设置预览显示
        } catch (IOException e) {

        }
        cameraAvOut.startPreview(); // 进行预览
        previewRunningAvOut = true;
    }

    // 初始化camera
    private void InitCameraBackingup(SurfaceHolder surfaceHolder) {
        cameraBackingup = Camera.open(4); // 取得第一个摄像头
        paramBackingup = cameraBackingup.getParameters();// 获取param
        paramBackingup.setPreviewSize(720, 576);// 设置预览大小 PAL:720*576 NTSC:720*480
        paramBackingup.setPreviewFpsRange(4, 10);// 预览照片时每秒显示多少帧的范围张
        paramBackingup.setPictureFormat(ImageFormat.JPEG);// 图片形式
        paramBackingup.set("jpeg-quality", 95);
        paramBackingup.setPictureSize(1600, 900);
        cameraBackingup.setParameters(paramBackingup);

        try {
            cameraBackingup.setPreviewDisplay(surfaceHolder);// 设置预览显示
        } catch (IOException e) {

        }
        cameraBackingup.startPreview(); // 进行预览
        previewRunningBackingup = true;
    }

    // 初始化camera
    private void InitCameraMittertor(SurfaceHolder surfaceHolder) {
        cameraMittertor = Camera.open(5); // 取得第一个摄像头
        paramMittertor = cameraMittertor.getParameters();// 获取param
        paramMittertor.setPreviewSize(720, 576);// 设置预览大小 PAL:720*576 NTSC:720*480
        paramMittertor.setPreviewFpsRange(4, 10);// 预览照片时每秒显示多少帧的范围张
        paramMittertor.setPictureFormat(ImageFormat.JPEG);// 图片形式
        paramMittertor.set("jpeg-quality", 95);
        paramMittertor.setPictureSize(1600, 900);
        cameraMittertor.setParameters(paramMittertor);
        try {
            cameraMittertor.setPreviewDisplay(surfaceHolder);// 设置预览显示
        } catch (IOException e) {

        }

        cameraMittertor.startPreview(); // 进行预览
        previewRunningMittertor = true;
    }

    // 关闭行驶记录仪AV-OUT摄像头
    private void closeAvOutCamera() {
        if (cameraAvOut != null) {
            cameraAvOut.setPreviewCallback(null);
            if (previewRunningAvOut) {
                cameraAvOut.stopPreview(); // 停止预览
                previewRunningAvOut = false;
            }
            cameraAvOut.release();
            paramAvOut = null;
            cameraAvOut = null;
        }
    }

    // 关闭倒车摄像头
    private void closeBackingupCamera() {
        if (cameraBackingup != null) {
            cameraBackingup.setPreviewCallback(null);
            if (previewRunningBackingup) {
                cameraBackingup.stopPreview(); // 停止预览
                previewRunningBackingup = false;
            }
            cameraBackingup.release();
            paramBackingup = null;
            cameraBackingup = null;
        }
    }

    // 关闭中门摄像头
    private void closeMittertorCamera() {
        if (cameraMittertor != null) {
            cameraMittertor.setPreviewCallback(null);
            if (previewRunningMittertor) {
                cameraMittertor.stopPreview(); // 停止预览
                previewRunningMittertor = false;
            }
            cameraMittertor.release();
            paramMittertor = null;
            cameraMittertor = null;
        }
    }

    private void openCameraThread() {
        closeAllCamera();
        monitorThread = new MonitorThread();
        monitorThread.start();
    }

    // 关闭全部摄像头
    private void closeAllCamera() {
        closeAvOutCamera();
        closeBackingupCamera();
        closeMittertorCamera();
        updateMonitor(3);
        if (monitorThread != null) {
            monitorThread.setInitMonitor(false);
            monitorThread.setSuspend(true);
            try {
                monitorThread.join();
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            monitorThread = null;
        }
        isInitCamera = false;
        avCount = 0;
        Gpio.writeGpio('h', 12, 0);
    }

    //...................倒车和中门视频 end....................//


    //....................喊话功能 start...................//
    boolean isRecording = false;//判断是否录放
    private final int FREQUENCY = 16000;
    private final int CHANNELCONFIGURATION = AudioFormat.CHANNEL_CONFIGURATION_MONO;
    private final int AUDIOENCODING = AudioFormat.ENCODING_PCM_16BIT;
    private int recBufSize = 0, playBufSize = 0;
    private AudioRecord audioRecord;
    private AudioTrack audioTrack;
    private int shoutingOperationStep = 0;


    private void openShouting() {
        closeShouting();
        initShouting();
        shoutingThread = new ShoutingThread();
        shoutingThread.start();
    }

    private void closeShouting() {
        if (shoutingThread != null) {
            isRecording = false;
            shoutingThread.setSuspend(true);
            try {
                shoutingThread.join();
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }

    /**
     * 初始化喊话
     */
    private void initShouting() {
        shoutingOperationStep = 0;
        if (recBufSize == 0) {
            //获得录音缓存大小
            recBufSize = AudioRecord.getMinBufferSize(FREQUENCY, CHANNELCONFIGURATION, AUDIOENCODING);
        }

        if (playBufSize == 0) {
            //获得播放缓存大小
            playBufSize = AudioTrack.getMinBufferSize(FREQUENCY, CHANNELCONFIGURATION, AUDIOENCODING);
        }

        if (audioRecord == null || audioTrack == null) {
            //创建录音和播放实例
            audioRecord = new AudioRecord(MediaRecorder.AudioSource.MIC, FREQUENCY, CHANNELCONFIGURATION, AUDIOENCODING, recBufSize);
            audioTrack = new AudioTrack(AudioManager.STREAM_MUSIC, FREQUENCY, CHANNELCONFIGURATION, AUDIOENCODING, playBufSize, AudioTrack.MODE_STREAM);
        }

        String volume = (String) SPUserInfoUtils.get(this, "ShoutingVolume", "50");
        float vol = (float) Float.valueOf(volume) / (float) (100);
        audioTrack.setStereoVolume(vol, vol);//设置当前音量
    }

    private ShoutingThread shoutingThread = null;

    private class ShoutingThread extends Thread {

        private boolean suspend = false;

        public void setSuspend(boolean suspend) {
            this.suspend = suspend;
        }

        @Override
        public void run() {
            super.run();
            while (!suspend) {
                int gpio19 = Gpio.readGpio('h', 19);
                int gpio20 = Gpio.readGpio('h', 20);
                if (gpio19 == 1 && gpio20 == 0) {
                    if (shoutingOperationStep != 1) {
                        //启动线程,开始录音和一边播放
                        if (!isRecording) {
                            isRecording = true;
                            new RecordPlayThread().start();
                        }
                        shoutingOperationStep = 1;
                        controlHorn(false, true, false, 1);
                        Message message = shoutingHandle.obtainMessage();
                        message.what = 1;
                        shoutingHandle.sendMessage(message);
                    }

                } else if (gpio19 == 0 && gpio20 == 1) {
                    if (shoutingOperationStep != 2) {
                        //启动线程,开始录音和一边播放
                        if (!isRecording) {
                            isRecording = true;
                            new RecordPlayThread().start();
                        }
                        shoutingOperationStep = 2;
                        controlHorn(true, false, false, 1);
                        Message message = shoutingHandle.obtainMessage();
                        message.what = 2;
                        shoutingHandle.sendMessage(message);
                    }
                } else if (gpio19 == 0 && gpio20 == 0) {
                    if (shoutingOperationStep != 3) {
                        //启动线程,开始录音和一边播放
                        if (!isRecording) {
                            isRecording = true;
                            new RecordPlayThread().start();
                        }
                        shoutingOperationStep = 3;
                        controlHorn(true, true, false, 1);
                        Message message = shoutingHandle.obtainMessage();
                        message.what = 3;
                        shoutingHandle.sendMessage(message);
                    }
                } else if (gpio19 == 1 && gpio20 == 1) {
                    if (shoutingOperationStep != 4) {
                        isRecording = false;
                        shoutingOperationStep = 4;
                        controlHorn(false, false, false, 1);
                        Message message = shoutingHandle.obtainMessage();
                        message.what = 4;
                        shoutingHandle.sendMessage(message);
                    }
                }

                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

            }
        }
    }

    private ShoutingHandle shoutingHandle = new ShoutingHandle(this);

    //定义静态内部类
    private static class ShoutingHandle extends Handler {
        //弱引用，MainActivity,可以说其他activity视情况而定
        private WeakReference<MainActivity> activityWeakReference;

        public ShoutingHandle(MainActivity activity) {//内部类构造函数
            super();
            this.activityWeakReference = new WeakReference<MainActivity>(activity);
        }

        @Override
        public void handleMessage(Message msg) {

            super.handleMessage(msg);
            if (activityWeakReference.get() == null) {//判断引用不为空，否则直接返回
                return;
            }
            final MainActivity activity = activityWeakReference.get();//获取弱引用对象
            //执行操作 ，例如，我要操作activity的组件或者方法,
            switch (msg.what) {
                case 1:
                    activity.tvShouting.setText("外音喊话...");
                    break;
                case 2:
                    activity.tvShouting.setText("内音喊话...");
                    break;
                case 3:
                    activity.tvShouting.setText("内音和外音喊话...");
                    break;
                case 4:
                    activity.tvShouting.setText("");
                    break;
            }
        }
    }

    /**
     * 启动录音和播放线程
     */
    class RecordPlayThread extends Thread {
        public void run() {
            try {
                short[] buffer = new short[recBufSize / 2];
                audioRecord.startRecording();//开始录制
                audioTrack.play();//开始播放
                short[] tmpBuf_src = null;
                while (isRecording) {
                    //第一步：从MIC保存数据到缓冲区
                    int bufferReadResult = audioRecord.read(buffer, 0, recBufSize / 2);
                    tmpBuf_src = null;
                    tmpBuf_src = new short[bufferReadResult];
                    System.arraycopy(buffer, 0, tmpBuf_src, 0, bufferReadResult);
                    //写入数据即播放
                    audioTrack.write(tmpBuf_src, 0, tmpBuf_src.length);
                }
                audioTrack.stop();
                audioRecord.stop();
            } catch (Exception t) {
                t.printStackTrace();
            }
        }
    }
    //....................喊话功能 end...................//

    private String dvrState = "无效";
    /**
     * 232应答回调
     */
    private DVRProtocol.DVRCallback dvrCallback = new DVRProtocol.DVRCallback() {
        @Override
        public void onResult(String result) {
            if (result.length() == 2 && (result.trim().equals("有效") || result.trim().equals("无效"))) {
                if (result.equals(dvrState)) {
                    return;
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (tvDVR != null) {
                            if (result.equals("有效")) {
                                tvDVR.setText(String.format(dvrValue, effective));
                            } else {
                                tvDVR.setText(String.format(dvrValue, invalid));
                            }
                            dvrState = result;
                        }
                    }
                });

            } else if (result.length() >= 12 && result.toLowerCase().substring(0, 8).trim().equals("55070800")) {//站点信息上报应答消息  这个用来查看前后车辆信息

            } else if (result.length() >= 156 && result.toLowerCase().substring(0, 8).trim().equals("550e4800")) {//司机签到签退应答消息
                int status = JavaUtils.byteToInt_HL(JavaUtils.hexToBytes(result.trim().substring(8, 16)), 0);
                if (status >= 0) {//成功
                    try {
                        long driverid = JavaUtils.byteToInt_HL(JavaUtils.hexToBytes(result.trim().substring(16, 24)), 0);
                        String driverName = JavaUtils.stringToGBK(result.trim().substring(24, 88)).trim();

                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DRIVERID, String.valueOf(driverid));
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DRIVERNAME, driverName);

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                String sDriver = getResources().getString(R.string.main_driver);
                                tvDriver.setText(String.format(sDriver, driverName));
                                VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                voicePlayOperationParam.setOperation(3);
                                voicePlayOperationParam.setContent(getResources().getString(R.string.paycard_suss));
                                initMediaPlayer(voicePlayOperationParam);
                            }
                        });
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                } else {//失败
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                            voicePlayOperationParam.setOperation(3);
                            voicePlayOperationParam.setContent(getResources().getString(R.string.paycard_fail));
                            initMediaPlayer(voicePlayOperationParam);
                        }
                    });
                }
            } else if (result.length() >= 148 && result.toLowerCase().substring(0, 8).trim().equals("550f4400")) {//调度下发请求消息
                try {
                    long msgSN = JavaUtils.byteToInt_HL(JavaUtils.hexToBytes(result.trim().substring(8, 16)), 0);
                    String lineName = JavaUtils.stringToGBK(result.trim().substring(16, 56)).trim();
                    int lineGuid = JavaUtils.byteToInt_HL(JavaUtils.hexToBytes(result.trim().substring(56, 64)), 0);
                    int linkD = JavaUtils.HexToInt(result.trim().substring(64, 66));//方向
                    int scheduleNo = JavaUtils.HexToInt(result.trim().substring(66, 68));//班次
                    int timesNo = JavaUtils.HexToInt(result.trim().substring(68, 70));//趟次
                    String reserved = JavaUtils.stringToGBK(result.trim().substring(70, 136)).trim();//终点站名
                    String time = JavaUtils.stringToGBK(result.trim().substring(136, 144)).trim();//发车时间

                    Calendar calendarTmp = Calendar.getInstance();
                    calendarTmp.setTime(new Date());
                    calendarTmp.set(Calendar.HOUR_OF_DAY, Integer.valueOf(time.substring(0, 2)));
                    calendarTmp.set(Calendar.MINUTE, Integer.valueOf(time.substring(2, 4)));
                    calendarTmp.set(Calendar.SECOND, 0);

                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DEPARTURETIME, JavaUtils.dateToString(calendarTmp.getTime()));
                    calendarTmp = null;
                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.UPLINK, linkD);
                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.LINEGUID, lineGuid);
                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.SCHEDULENO, scheduleNo);
                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.TIMESNO, timesNo);
                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 2);

                    if ((time != null) && time.trim().length() >= 4) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                voicePlayOperationParam.setOperation(3);
                                voicePlayOperationParam.setContent("收到新的调度信息，请按计划时间发车");
                                initMediaPlayer(voicePlayOperationParam);
                                tvPlannedTime1.setText(Html.fromHtml(getString(R.string.main_planned_time, "" + timesNo, time.substring(0, 2) + ":" + time.substring(2, 4))));
                            }
                        });
                    }

                    ReportInfoModel reportInfoModel = new ReportInfoModel();
                    reportInfoModel.setMsgSn(msgSN);
                    reportInfoModel.setLineGuid(lineGuid);
                    reportInfoModel.setDirection(linkD);
                    reportInfoModel.setScheduleNo(scheduleNo);
                    reportInfoModel.setTimesNo(timesNo);
                    reportInfoModel.setResult(1);
                    assembleDispatchReply(1, reportInfoModel);

                    departRemind();
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }

            } else if (result.length() >= 276 && result.toLowerCase().substring(0, 8).trim().equals("55128400")) {//报文下发请求消息
                try {
                    long msgSN = JavaUtils.byteToInt_HL(JavaUtils.hexToBytes(result.trim().substring(8, 16)), 0);//消息序列号
                    String txtBody = JavaUtils.stringToGBK(result.trim().substring(16, 272)).trim();//公告信息
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                            voicePlayOperationParam.setOperation(3);
                            voicePlayOperationParam.setContent(txtBody);
                            initMediaPlayer(voicePlayOperationParam);

                            if (dialogSingleView != null) {
                                dialogSingleView.dismiss();
                                dialogSingleView = null;
                            }
                            reverseCloseTip();
                            dialogSingleView = new DialogSingleView.Builder(MainActivity.this).setContent(txtBody).setOnOKClickListener(new DialogSingleView.OnOKCancelClickListener() {
                                @Override
                                public void onOKClick() {
                                    dialogSingleView.dismiss();
                                }
                            }).build();
                            dialogSingleView.show();
                        }
                    });

                    ReportInfoModel reportInfoModel = new ReportInfoModel();
                    reportInfoModel.setResult(1);
                    reportInfoModel.setMsgSn(msgSN);
                    assembleNoticeReply(2, reportInfoModel);
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }

            } else if (result.length() >= 28 && result.toLowerCase().substring(0, 8).trim().equals("550c0800")) {//报警应答

            }
        }
    };

    private SocketManage.SocketActionCallback socketActionCallback = new SocketManage.SocketActionCallback() {
        @Override
        public void onSocketConnectionSuccess() {
            LogUtils.d(TAG, "Alink连接成功");
            if (!getResources().getString(R.string.connected).equals(AppApplication.cmsState)) {
                if (MainActivity.this != null) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            AppApplication.cmsState = getResources().getString(R.string.connected);
                            if (tvCMS != null) {
                                tvCMS.setText(String.format(cmsValue, AppApplication.cmsState));
                            }
                        }
                    });
                }
            }
        }

        @Override
        public void onSocketDisconnection(String msg) {
            LogUtils.d(TAG, "AlinkonSocketDisconnection" + msg);
        }

        @Override
        public void onSocketConnectionFailed(String msg) {
            LogUtils.d(TAG, "AlinkonSocketConnectionFailed" + msg);
        }

        @Override
        public void onSocketClose(String msg) {
            LogUtils.d(TAG, "AlinkononSocketClose" + msg);
        }

        @Override
        public void onSocketTimeoutException(String msg) {
            LogUtils.d(TAG, "AlinkononSocketClose" + msg);
        }

        @Override
        public void onSocketReadResponse(int type, String msg) {
            switch (type) {
                case 1:
                    try {
                        String sn = msg.trim().substring(16, 24);
                        String lineName = JavaUtils.stringToGBK(msg.trim().substring(32, 72)).trim();
                        int lineGuid = JavaUtils.byteToInt_HL(JavaUtils.hexToBytes(msg.trim().substring(72, 80)), 0);
                        int linkD = JavaUtils.HexToInt(msg.trim().substring(80, 82));//方向
                        int scheduleNo = JavaUtils.HexToInt(msg.trim().substring(82, 84));//班次
                        int timesNo = JavaUtils.HexToInt(msg.trim().substring(84, 86));//趟次
                        String reserved = JavaUtils.stringToGBK(msg.trim().substring(86, 152)).trim();//终点站名
                        String time = JavaUtils.stringToGBK(msg.trim().substring(152, 160)).trim();//发车时间

                        Calendar calendarTmp = Calendar.getInstance();
                        calendarTmp.setTime(new Date());
                        calendarTmp.set(Calendar.HOUR_OF_DAY, Integer.valueOf(time.substring(0, 2)));
                        calendarTmp.set(Calendar.MINUTE, Integer.valueOf(time.substring(2, 4)));
                        calendarTmp.set(Calendar.SECOND, 0);

                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DEPARTURETIME, JavaUtils.dateToString(calendarTmp.getTime()));
                        calendarTmp = null;
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.UPLINK, linkD);
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.LINEGUID, lineGuid);
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.SCHEDULENO, scheduleNo);
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.TIMESNO, timesNo);
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 2);

                        if ((time != null) && time.trim().length() >= 4) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                    voicePlayOperationParam.setOperation(3);
                                    voicePlayOperationParam.setContent("收到新的调度信息，请按计划时间发车");
                                    initMediaPlayer(voicePlayOperationParam);
                                    tvPlannedTime1.setText(Html.fromHtml(getString(R.string.main_planned_time, "" + timesNo, time.substring(0, 2) + ":" + time.substring(2, 4))));
                                }
                            });
                        }

                        ReportInfoModel reportInfoModel = new ReportInfoModel();
                        reportInfoModel.setLineGuid(lineGuid);
                        reportInfoModel.setDirection(linkD);
                        reportInfoModel.setScheduleNo(scheduleNo);
                        reportInfoModel.setTimesNo(timesNo);
                        reportInfoModel.setResult(1);
                        reportInfoModel.setSerialNumber(sn);
                        assembleDispatchReply(2, reportInfoModel);
                        reportInfoModel = null;
                        departRemind();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    break;
                case 2:
                    try {
                        String sn = msg.trim().substring(16, 24);
                        String tip = JavaUtils.stringToGBK(msg.trim().substring(32, 288)).trim();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                voicePlayOperationParam.setOperation(3);
                                voicePlayOperationParam.setContent(tip);
                                initMediaPlayer(voicePlayOperationParam);
                                if (dialogSingleView != null) {
                                    dialogSingleView.dismiss();
                                    dialogSingleView = null;
                                }
                                reverseCloseTip();
                                dialogSingleView = new DialogSingleView.Builder(MainActivity.this).setContent(tip).setOnOKClickListener(new DialogSingleView.OnOKCancelClickListener() {
                                    @Override
                                    public void onOKClick() {
                                        dialogSingleView.dismiss();
                                    }
                                }).build();
                                dialogSingleView.show();
                            }
                        });

                        ReportInfoModel reportInfoModel = new ReportInfoModel();
                        reportInfoModel.setResult(1);
                        reportInfoModel.setSerialNumber(sn);
                        assembleNoticeReply(2, reportInfoModel);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    break;
                case 3:
                    break;
                case 4:
                    break;
                case 5://签到签退
                    int status = JavaUtils.byteToInt_HL(JavaUtils.hexToBytes(msg.trim().substring(32, 40)), 0);
                    if (status == 1) {//成功
                        try {
                            long driverid = JavaUtils.byteToInt_HL(JavaUtils.hexToBytes(msg.trim().substring(40, 48)), 0);
                            String driverName = JavaUtils.stringToGBK(msg.trim().substring(48, 112)).trim();
                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DRIVERID, String.valueOf(driverid));
                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DRIVERNAME, driverName);
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    String sDriver = getResources().getString(R.string.main_driver);
                                    tvDriver.setText(String.format(sDriver, driverName));
                                    VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                    voicePlayOperationParam.setOperation(3);
                                    voicePlayOperationParam.setContent(getResources().getString(R.string.paycard_suss));
                                    initMediaPlayer(voicePlayOperationParam);
                                }
                            });
                        } catch (UnsupportedEncodingException e) {
                            e.printStackTrace();
                        }
                    } else {//失败
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                voicePlayOperationParam.setOperation(3);
                                voicePlayOperationParam.setContent(getResources().getString(R.string.paycard_fail));
                                initMediaPlayer(voicePlayOperationParam);
                            }
                        });
                    }
                    break;
            }
        }


        @Override
        public void onSocketReadAL808Response(int type, String msg) {
            try {
                switch (type) {
                    case 1:
                        String typeTmp = msg.trim().substring(26, 28).toLowerCase();
                        String sn = msg.trim().substring(22, 26).toLowerCase();
                        if (typeTmp.equals("08") || typeTmp.equals("0c")) {
                            String tip = JavaUtils.stringToGBK(msg.trim().substring(28, msg.length() - 4)).trim();
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                    voicePlayOperationParam.setOperation(3);
                                    voicePlayOperationParam.setContent(tip);
                                    initMediaPlayer(voicePlayOperationParam);
                                    if (dialogSingleView != null) {
                                        dialogSingleView.dismiss();
                                        dialogSingleView = null;
                                    }

                                    if (typeTmp.equals("0c")) {
                                        reverseCloseTip();
                                        dialogSingleView = new DialogSingleView.Builder(MainActivity.this).setContent(tip).setOnOKClickListener(new DialogSingleView.OnOKCancelClickListener() {
                                            @Override
                                            public void onOKClick() {
                                                dialogSingleView.dismiss();
                                            }
                                        }).build();
                                        dialogSingleView.show();
                                    }
                                }
                            });
                        }

                        ReportInfoModel reportInfoModel = new ReportInfoModel();
                        reportInfoModel.setResult(0);
                        reportInfoModel.setSerialNumber(sn);
                        reportInfoModel.setResponseID("0801");
                        reportInfoModel.setTerminalID(((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", "")).trim());
                        byte[] mPkgAll = Generate808ReqPackage.generateGeneralResponse(reportInfoModel);
                        SocketManage.getInstance().sendReq(mPkgAll);
                        break;
                    case 2:
                        String upgradeData = JavaUtils.bcdString(JavaUtils.hexStringToByteArray(msg.substring(26, 38)));
                        LogUtils.d(TAG, "0b06 upgradeData:" + upgradeData);
//                    ReportInfoModel reportInfoModel = new ReportInfoModel();
//                    reportInfoModel.setTerminalID(((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", "")).trim());
//                    reportInfoModel.setTerminalDate(JavaUtils.dateToString(new Date(), "yyMMddHHmmss"));
//                    byte[] mPkgAll = GenerateAL808ReqPackage.generateTimingResponse(reportInfoModel);
//                    SocketManage.getInstance().sendReq(mPkgAll);
                        break;
                    case 3:
                        int command = JavaUtils.HexToInt(msg.substring(26, 28));
                        switch (command) {
                            case 1:
                                String content = JavaUtils.stringToGBK(msg.trim().substring(28, msg.length() - 4)).trim();
                                if (content.toLowerCase().startsWith("ftp://")) {
                                    content = content.substring(0, content.indexOf(";"));
                                    String namePwd = content.substring(6, content.indexOf("@"));
                                    if (-1 != namePwd.indexOf(":")) {
                                        String[] namePwds = namePwd.split(":");
                                        String ipPath = content.substring(content.indexOf("@") + 1);
                                        if (-1 != ipPath.indexOf("/")) {
                                            String ipPort = ipPath.substring(0, ipPath.indexOf("/"));
                                            if (-1 != ipPort.indexOf(":")) {
                                                String[] ipPorts = ipPort.split(":");
                                                String path = ipPath.substring(ipPath.indexOf("/"));
                                                int fileType = 1;
                                                if (path.toLowerCase().endsWith(".apk")) {
                                                    fileType = 2;
                                                }


                                                closeFTPDownloadService();
                                                DownLoadFTPModelDao downLoadFTPModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getDownLoadFTPModelDao();
                                                List<DownLoadFTPModel> downLoadFTPModels = null;
                                                String localPath = "";
                                                if (fileType == 2) {
                                                    localPath = Constants.APK_RES_PATH_NEW + File.separator + Constants.APK_RES_NAME;
                                                    downLoadFTPModels = downLoadFTPModelDao.queryBuilder().where(DownLoadFTPModelDao.Properties.Type.eq(2), DownLoadFTPModelDao.Properties.Platform.eq("AL808")).list();
                                                } else {
                                                    localPath = Constants.SD_ROOT + Constants.TMP_NETWORK_RES_PATH + path.substring(path.lastIndexOf("/"));
                                                    downLoadFTPModels = downLoadFTPModelDao.queryBuilder().where(DownLoadFTPModelDao.Properties.Type.eq(1), DownLoadFTPModelDao.Properties.Platform.eq("AL808")).list();
                                                }

                                                if (downLoadFTPModels != null && downLoadFTPModels.size() > 0) {
                                                    if (downLoadFTPModels.get(0).getAnalysisStatus() == 2) {
                                                        File localFile = new File(localPath);
                                                        if (localFile.exists()) {
                                                            localFile.delete();
                                                        }
                                                        downLoadFTPModelDao.deleteInTx(downLoadFTPModels);
                                                    } else {
                                                        DownLoadFTPModel downLoadFTPModelTmp = downLoadFTPModels.get(0);
                                                        String infoLoacl = downLoadFTPModelTmp.getLoginName() + downLoadFTPModelTmp.getLoginPwd() + downLoadFTPModelTmp.getServerAddress()
                                                                + downLoadFTPModelTmp.getServerAddressPort() + downLoadFTPModelTmp.getUrl();
                                                        String infoSever = namePwds[0] + namePwds[1] + ipPorts[0] + ipPorts[1] + path;
                                                        if (infoSever.equals(infoLoacl)) {
                                                            if (downLoadFTPModels.get(0).getStatus() == 2) {
                                                                downLoadFTPModels.get(0).setStatus(0);
                                                                downLoadFTPModels.get(0).setAnalysisStatus(0);
                                                                downLoadFTPModels.get(0).setProtocolType(0);
                                                                downLoadFTPModels.get(0).setType(fileType);
                                                                downLoadFTPModels.get(0).setUpgradeType(0);
                                                                downLoadFTPModelDao.update(downLoadFTPModels.get(0));
                                                                File localFile = new File(localPath);
                                                                if (localFile.exists()) {
                                                                    localFile.delete();
                                                                }
                                                            }
                                                            startFTPDownloadService();
                                                            return;
                                                        } else {
                                                            downLoadFTPModelDao.deleteInTx(downLoadFTPModels);
                                                        }
                                                    }
                                                }
                                                DownLoadFTPModel downLoadFTPModel = new DownLoadFTPModel();
                                                downLoadFTPModel.setAnalysisStatus(0);
                                                downLoadFTPModel.setStatus(0);
                                                downLoadFTPModel.setPlatform("AL808");
                                                downLoadFTPModel.setLoginName(namePwds[0]);
                                                downLoadFTPModel.setLoginPwd(namePwds[1]);
                                                downLoadFTPModel.setLocalPath(localPath);
                                                downLoadFTPModel.setProtocolType(0);
                                                downLoadFTPModel.setServerAddress(ipPorts[0]);
                                                downLoadFTPModel.setServerAddressPort(Integer.valueOf(ipPorts[1]));
                                                downLoadFTPModel.setType(fileType);
                                                downLoadFTPModel.setUrl(path);
                                                downLoadFTPModel.setUpgradeType(0);
                                                downLoadFTPModelDao.insert(downLoadFTPModel);
                                                startFTPDownloadService();
                                            }
                                        }
                                    }
                                }
                                break;
                            default:
                                break;
                        }
                        break;
                    case 4:
                        ReportInfoModel reportQueryInfoModel = new ReportInfoModel();
                        reportQueryInfoModel.setTerminalID(((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", "")).trim());
                        SocketManage.getInstance().sendReq(GenerateAL808ReqPackage.generateQueryTerminalPropertiesResponse(reportQueryInfoModel));
                        break;
                    case 5:
                        LogUtils.d(TAG, "调度请求应答");
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                int result = JavaUtils.HexToInt(msg.substring(30, 32));
                                String stateMsg = "";
                                switch (result) {
                                    case 0:
                                        stateMsg = "不同意";
                                        break;
                                    case 1:
                                        stateMsg = "同意";
                                        break;
                                }
                                String serialNo = AppApplication.mapDispatch.get("" + JavaUtils.HexToInt(msg.substring(26, 30)));
                                LogUtils.d(TAG, "serialNo:" + serialNo + ",result:" + result);
                                String[] infos = serialNo.split(";");
                                if (infos != null && infos.length == 2) {
                                    StringBuffer ttsMsg = new StringBuffer();
                                    if (JavaUtils.isNumeric(infos[0])) {
                                        switch (Integer.parseInt(infos[0])) {
                                            case 1:
                                                ttsMsg.append("排班").append(stateMsg);
                                                break;
                                            case 2:
                                                ttsMsg.append("交班").append(stateMsg);
                                                break;
                                            case 3:
                                                ttsMsg.append("加油").append(stateMsg);
                                                break;
                                            case 4:
                                                ttsMsg.append("加气").append(stateMsg);
                                                break;
                                            case 5:
                                                ttsMsg.append("充电").append(stateMsg);
                                                break;
                                            case 6:
                                                ttsMsg.append("维修").append(stateMsg);
                                                break;
//                                            case 7:
//                                                if (result == 1) {
//                                                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.ISCHARTEREDBUS, true);
//                                                    isCharteredBus = true;
//                                                    String sLine = getResources().getString(R.string.main_line_en);
//                                                    tvLineName.setText(String.format(sLine, "包车"));
//                                                    tvSpeedLimit.setText("60");
//                                                    lyLine.setVisibility(View.GONE);
//                                                }
//                                                ttsMsg.append("包车").append(stateMsg);
//                                                break;
//                                        case 10:
//                                            ttsMsg.append("维修").append(stateMsg);
//                                            break;
//                                            case 131:
//                                                if (result == 1) {
//                                                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.ISCHARTEREDBUS, false);
//                                                    isCharteredBus = false;
//                                                    lyLine.setVisibility(View.VISIBLE);
//                                                    String directionName = String.valueOf(SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.BUSDIRECTIONNAME, ""));
//                                                    if (!"".equals(directionName.trim())) {
//                                                        mvpPresenter.getBusLineList(directionName.trim());
//                                                        isNextStation = false;
//                                                    }
//                                                }
//                                                ttsMsg.append("包车结束").append(stateMsg);
//                                                break;
                                            case 8:
                                                ttsMsg.append("中止任务").append(stateMsg);
                                                break;
                                            default:
                                                ttsMsg.append(infos[1]).append(stateMsg);
                                                break;
                                        }
                                    }

                                    LogUtils.d(TAG, "ttsMsg:" + ttsMsg.toString());
                                    VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                    voicePlayOperationParam.setOperation(3);
                                    voicePlayOperationParam.setContent(ttsMsg.toString());
                                    initMediaPlayer(voicePlayOperationParam);
                                }
                            }
                        });
                        break;
                    case 6:
                        String driverName = JavaUtils.stringToGBK(msg.trim().substring(40, msg.length() - 4));
                        LogUtils.d(TAG, "driverName:" + driverName);
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DRIVERNAME, driverName);
//                            if (status == 3) {//刷卡签到
//                                singInTip = getResources().getString(R.string.paycard_suss);
//                            } else if (status == 1 || status == 2) {//上下班签到
//                                singInTip = "手动签到成功";
//                                intentSignIn.putExtra("operation", status);
//                                sendBroadcast(intentSignIn);
//                            }

//                        String cardId = SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DRIVERCARDID, "").toString();
//                        if (cardId.length() >= 18) {
//                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.CARDSTATUSINFO, cardId.substring(10, 18) + "*" + status);
//                        }

//                        if (AppApplication.mSerial485Control != null && AppApplication.mSerial485Control.isOpen()) {
//                            AppApplication.send485Thread.send(ARTProtocol.createDriverAttendance(driverName));
//                        }

                        String cardStatusInfo = SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.CARDSTATUSINFO, "0").toString();
                        String[] cardStatusArray = cardStatusInfo.split("\\*");
                        String cardId = SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DRIVERCARDID, "").toString();
                        String card = JavaUtils.stringToGBK(cardId.substring(10, 18));
                        int status = 3;
                        if (cardStatusArray.length > 1) {
                            if (cardStatusArray[1].equals("3")) {
                                singInTip = "签到成功卡号" + card;
                                status = 3;
                            } else {
                                singInTip = "签退成功卡号" + card;
                                status = 4;
                            }
                        }

                        intentSignIn.putExtra("operation", status);
                        sendBroadcast(intentSignIn);
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.ISRFIDGETREPORT, true);
                        isRfidGetReport = true;

                        int finalStatus = status;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
//                                if (!JavaUtils.isEmpty(driverName)) {
//                                    tvDriver.setText(finalStatus == 3 ? "已签到 " + driverName : "已签退 " + driverName);
//                                } else {
                                tvDriver.setText(finalStatus == 3 ? "已签到 " + card : "已签退 " + card);
//                                }

                                if (!isRfidPlay) {
                                    isRfidPlay = true;
                                    VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                    voicePlayOperationParam.setOperation(3);
                                    voicePlayOperationParam.setContent(singInTip);
                                    initMediaPlayer(voicePlayOperationParam);
                                }
                            }
                        });

                        break;
                    case 7:
                        //int lineNumber = JavaUtils.HexToInt(msg.trim().substring(26, 34));
//                        byte[] byteMsg = JavaUtils.hexStringToByteArray(msg);
                        int index = 26;
//                        int i = index;
//                        int count = 0;
//                        for (; i < byteMsg.length; i++) {
//                            if (byteMsg[i] == (byte) 0x00) {
//                                count++;
//                                if (count == 3) {
//                                    break;
//                                }
//                            }
//                        }
//                        index = i;
//                        LogUtils.d(TAG, "1index:" + index);
//                        int direction = JavaUtils.HexToInt(msg.trim().substring((index + 1) * 2, (index + 2) * 2));
//                        index += 3;
//                        i = index;
//                        count = 0;
//                        LogUtils.d(TAG, "2index:" + index);
//                        for (; i < byteMsg.length; i++) {
//                            if (byteMsg[i] == (byte) 0x00) {
//                                count++;
//                                if (count == 4) {
//                                    break;
//                                }
//                            }
//                        }
//                        index = i;
//                        LogUtils.d(TAG, "3index:" + index);
                        String startData = JavaUtils.bcdString(JavaUtils.hexStringToByteArray(msg.substring(index * 2, (index + 6) * 2)));
                        index += 6;
                        String endData = JavaUtils.bcdString(JavaUtils.hexStringToByteArray(msg.substring(index * 2, (index + 6) * 2)));
                        index += 6;
//                        i = index;
//                        count = 0;
                        LogUtils.d(TAG, "startData:" + startData + ",endData:" + endData);
//                        LogUtils.d(TAG, "4index:" + index);
//                        for (; i < byteMsg.length; i++) {
//                            if (byteMsg[i] == (byte) 0x00) {
//                                count++;
//                                if (count == 1) {
//                                    break;
//                                }
//                            }
//                        }
//                        index = i;
//                        index += 4;
                        Calendar calendarTmp = Calendar.getInstance();
                        String[] timesTmp = new String[4];
                        if (startData != null && startData.length() > 10) {
                            timesTmp[0] = startData.substring(6, 8);
                            timesTmp[1] = startData.substring(8, 10);
                            calendarTmp.setTime(new Date());
                            calendarTmp.set(Calendar.HOUR_OF_DAY, Integer.valueOf(timesTmp[0]));
                            calendarTmp.set(Calendar.MINUTE, Integer.valueOf(timesTmp[1]));
                            calendarTmp.set(Calendar.SECOND, 0);
                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DEPARTURETIME, JavaUtils.dateToString(calendarTmp.getTime()));
                            //备注：{"ot":60,"ots":1,"sc":"17点50分00秒，发第2趟","ts":3}的解释：
                            //TS：设备收到发车通知（）分钟提醒一次（当前时间没有超过发车时间）（默认 3）
                            //OTS:当前时间超过发车时间，但不超过一个小时，设备（）分钟TTS 播读提醒一次（默认 1）
                            //OT:当前时间超过发车通知时间（）分钟时，设备不再提醒 （默认 60 0：设备默认时长）
                            //SC：要显示的具体文本内容：17点50分00秒，发第2趟；TTS播报内同并弹窗显示，同时提取发车时间和趟次在主界面右侧发车计划处显示
//                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.OT, strOT);
//                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.OTS, strOTS);
//                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.TS, strTS);
//                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.TIMESNO, timesNo);
                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 2);
                            reminderCount = 0;
                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.REMINDERCOUNT, 0);
                            departRemindAl808();
                        }

                        if (endData != null && endData.length() > 10) {
                            timesTmp[2] = endData.substring(6, 8);
                            timesTmp[3] = endData.substring(8, 10);
                            calendarTmp = Calendar.getInstance();
                            calendarTmp.setTime(new Date());
                            calendarTmp.set(Calendar.HOUR_OF_DAY, Integer.valueOf(timesTmp[2]));
                            calendarTmp.set(Calendar.MINUTE, Integer.valueOf(timesTmp[3]));
                            calendarTmp.set(Calendar.SECOND, 0);
                            SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.ARRIVESTATIONTIME, JavaUtils.dateToString(calendarTmp.getTime()));
                        }

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                voicePlayOperationParam.setOperation(3);
                                voicePlayOperationParam.setContent("收到新的调度信息，请按计划时间发车");
                                initMediaPlayer(voicePlayOperationParam);
                                tvPlannedTime1.setText(Html.fromHtml(getString(R.string.main_planned_time_al808, timesTmp[0] + ":" + timesTmp[1], timesTmp[2] + ":" + timesTmp[3])));
                            }
                        });

                        LogUtils.d(TAG, "startData:" + startData + ",endData:" + endData);

                        ReportInfoModel scheduleModel = new ReportInfoModel();
                        scheduleModel.setSerialNumber(msg.trim().substring(22, 26));
                        scheduleModel.setResponseID("8b01");
                        scheduleModel.setTerminalID(((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", "")).trim());
                        scheduleModel.setResult(0);
                        SocketManage.getInstance().sendReq(Generate808ReqPackage.generateGeneralResponse(scheduleModel));
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private Intent intentSignIn = new Intent("com.lhxy.istationdevice.ui.fragment.dispatch.AttendanceFragment.MsgReceiver");
        private String singInTip = "";

        @Override
        public void onSocketRead808Response(int type, String msg) {
            try {
                switch (type) {
                    case 5:
                        LogUtils.d(TAG, "业务变更指令协议:" + msg);
                        int lineNumber = JavaUtils.HexToInt(msg.trim().substring(26, 34));
                        String lineNumberTmp = SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.LINENUMBER, "0").toString();
                        ReportInfoModel reportInfoModel = new ReportInfoModel();
                        reportInfoModel.setSerialNumber(msg.trim().substring(22, 26));
                        reportInfoModel.setResponseID("8b02");
                        reportInfoModel.setTerminalID(((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", "")).trim());
                        int businessType = JavaUtils.HexToInt(msg.trim().substring(34, 36));
                        switch (businessType) {
                            case 1://切换上行
                            case 3://切换环线
                                platformSwitch("S", reportInfoModel, lineNumber);
                                break;
                            case 2://切换下行
                                platformSwitch("X", reportInfoModel, lineNumber);
                                break;
                        }
                        break;

                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    };


    private void platformSwitch(String directionCode, ReportInfoModel reportInfoModel, int lineNumber) {
        BusLineInfoModel busLineInfoModel = mvpPresenter.queryLineInfo(String.valueOf(lineNumber));
        if (busLineInfoModel != null) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                    voicePlayOperationParam.setOperation(3);
                    voicePlayOperationParam.setContent("线路切换成功");
                    initMediaPlayer(voicePlayOperationParam);
                }
            });
            reportInfoModel.setResult(0);

            if (dispatchProtocol.trim().equals("808") || dispatchProtocol.trim().equals("JQ808")) {
                byte[] mPkgAll = Generate808ReqPackage.generateGeneralResponse(reportInfoModel);
                SocketManage.getInstance().sendReq(mPkgAll);
            }

            if (AppApplication.listBusLine.size() > 0 && !AppApplication.listBusLine.get(0).getBusLineName().equals(busLineInfoModel.getLineName())) {
                isSwitchLine = true;
                SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.LINENUMBER, busLineInfoModel.getLineNumber());
            }
            switchType = 2;
//            isNextStation = false;
            mvpPresenter.getBusLineList(busLineInfoModel.getLineName() + directionCode);
        } else {
            reportInfoModel.setResult(2);
            if (dispatchProtocol.trim().equals("808") || dispatchProtocol.trim().equals("JQ808")) {
                byte[] mPkgAll = Generate808ReqPackage.generateGeneralResponse(reportInfoModel);
                SocketManage.getInstance().sendReq(mPkgAll);
            }
        }
    }

    private void startFTPDownloadService() {
        closeFTPDownloadService();
        intentFTPDownLoad = new Intent(this, FTPDownloadService.class);
        this.bindService(intentFTPDownLoad, connFTPDownLoad, Context.BIND_AUTO_CREATE);
    }

    private void closeFTPDownloadService() {
        if (intentFTPDownLoad != null) {
            this.unbindService(connFTPDownLoad);
            intentFTPDownLoad = null;
        }
    }

    /**
     * 发车提醒
     */
    private void departRemindAl808() {
        int state = (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0);
        if (state == 2) {
            String dataTime = (String) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DEPARTURETIME, "");
            if (!JavaUtils.isEmpty(dataTime)) {
                try {
                    String dataSize = JavaUtils.compareDifferTimeSize(dataTime, JavaUtils.dateToString(new Date()));
                    String[] dataSizeArray = dataSize.trim().split(",");
                    if (dataSizeArray[0].equals("0")) {
                        if (Integer.valueOf(dataSizeArray[1]) >= 0 && Integer.valueOf(dataSizeArray[2]) >= 0 && Integer.valueOf(dataSizeArray[3]) >= 0) {
                            int timerInterval = (Integer.valueOf(dataSizeArray[1]) * 60 * 60) + (Integer.valueOf(dataSizeArray[2]) * 60) + Integer.valueOf(dataSizeArray[3]);
                            if (timerInterval > 0) {
                                if (((timerInterval - 180) * 1000) > 0) {
                                    int interval = ((timerInterval - 180) * 1000);
                                    startDispatchTimerAl808(interval, interval + (120 * 1000), (timerInterval * 1000));
                                } else {
                                    if (((timerInterval - 60) * 1000) <= 0) {
                                        startDispatchTimerAl808(0, (timerInterval * 1000));
                                    } else {
                                        int interval = ((timerInterval - 120) * 1000);
                                        if (interval <= 0) {
                                            startDispatchTimerAl808(((timerInterval - 60) * 1000), (timerInterval * 1000));
                                        } else {
                                            startDispatchTimerAl808(interval + (60 * 1000), (timerInterval * 1000));
                                        }
                                    }
                                }
                            }
                        } else {
//                            if (reminderCount < 3) {
//                                startDispatchTimerAl808();
//                            } else {
//                                SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 1);
//                            }

                        }
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private Timer timer2;//发车时间后提醒
    private Timer timer3;//发车时间后1个小时关闭timer2的提醒
    private int reminderCount = 0;

    /**
     * 发车调度任务
     *
     * @param interval1
     * @param interval2
     */
    private void startDispatchTimerAl808(int interval1, int interval2, int interval3) {
        reverseDispatchTimer();
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                //do something
                if (MainActivity.this != null && 2 == (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0)) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                            voicePlayOperationParam.setOperation(3);
                            voicePlayOperationParam.setContent("请于3分钟后发车");
                            initMediaPlayer(voicePlayOperationParam);
                        }
                    });
                }
            }
        }, interval1);

        timer1 = new Timer();
        timer1.schedule(new TimerTask() {
            @Override
            public void run() {
                if (MainActivity.this != null && 2 == (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0)) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                            voicePlayOperationParam.setOperation(3);
                            voicePlayOperationParam.setContent("请于1分钟后发车");
                            initMediaPlayer(voicePlayOperationParam);
                        }
                    });
                }
            }
        }, interval2);

        timer2 = new Timer();
        timer2.schedule(new TimerTask() {
            @Override
            public void run() {
                if (MainActivity.this != null && 2 == (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0)) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                            voicePlayOperationParam.setOperation(3);
                            voicePlayOperationParam.setContent("发车时间到了,请确认");
                            initMediaPlayer(voicePlayOperationParam);
                            if (dialogSingleView != null) {
                                dialogSingleView.dismiss();
                                dialogSingleView = null;
                            }
                            reverseCloseTip();
                            dialogSingleView = new DialogSingleView.Builder(MainActivity.this).setContent("发车时间到了，请发车.").setOnOKClickListener(new DialogSingleView.OnOKCancelClickListener() {
                                @Override
                                public void onOKClick() {
                                    if (2 == (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0)) {
                                        reverseDispatchTimer();
                                        releaseCloseTipTimer();
                                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 1);
                                    }
                                    dialogSingleView.dismiss();
                                }
                            }).build();
                            dialogSingleView.show();
                        }
                    });
                }
            }
        }, interval3);

//        long lonOts = (1 * 60 * 1000);
//        timer3 = new Timer();
//        timer3.schedule(new TimerTask() {
//            @Override
//            public void run() {
//                //do something
//                if (MainActivity.this != null && 2 == (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0)) {
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
//                            voicePlayOperationParam.setOperation(3);
//                            voicePlayOperationParam.setContent("请发车");
//                            initMediaPlayer(voicePlayOperationParam);
//                        }
//                    });
//                    reminderCount++;
//                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.REMINDERCOUNT, reminderCount);
//                    if (reminderCount >= 3) {
//                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 1);
//                        timer3.cancel();
//                    }
//                } else {
//                    timer3.cancel();
//                }
//            }
//        }, interval3 + lonOts, lonOts);

    }

    /**
     * 发车调度任务
     *
     * @param interval1
     * @param interval2
     */
    private void startDispatchTimerAl808(int interval1, int interval2) {
        reverseDispatchTimer();
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                //do something
                if (MainActivity.this != null && 2 == (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0)) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                            voicePlayOperationParam.setOperation(3);
                            voicePlayOperationParam.setContent("请于1分钟后发车");
                            initMediaPlayer(voicePlayOperationParam);
                        }
                    });
                }
            }
        }, interval1);

        timer1 = new Timer();
        timer1.schedule(new TimerTask() {
            @Override
            public void run() {
                if (MainActivity.this != null && 2 == (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0)) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                            voicePlayOperationParam.setOperation(3);
                            voicePlayOperationParam.setContent("发车时间到了,请确认");
                            initMediaPlayer(voicePlayOperationParam);
                            if (dialogSingleView != null) {
                                dialogSingleView.dismiss();
                                dialogSingleView = null;
                            }
                            reverseCloseTip();
                            dialogSingleView = new DialogSingleView.Builder(MainActivity.this).setContent("发车时间到了，请发车.").setOnOKClickListener(new DialogSingleView.OnOKCancelClickListener() {
                                @Override
                                public void onOKClick() {
                                    if (2 == (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0)) {
                                        reverseDispatchTimer();
                                        releaseCloseTipTimer();
                                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 1);
                                    }
                                    dialogSingleView.dismiss();
                                }
                            }).build();
                            dialogSingleView.show();
                        }
                    });
                }
            }
        }, interval2);

//        long lonOts = (1 * 60 * 1000);
//        timer2 = new Timer();
//        timer2.schedule(new TimerTask() {
//            @Override
//            public void run() {
//                //do something
//                if (MainActivity.this != null && 2 == (int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 0)) {
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
//                            voicePlayOperationParam.setOperation(3);
//                            voicePlayOperationParam.setContent("请发车");
//                            initMediaPlayer(voicePlayOperationParam);
//                        }
//                    });
//                    reminderCount++;
//                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.REMINDERCOUNT, reminderCount);
//                    if (reminderCount >= 3) {
//                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 1);
//                        timer2.cancel();
//                    }
//                } else {
//                    timer2.cancel();
//                }
//            }
//        }, interval2 + lonOts, lonOts);

    }

    private void openGpsReport() {
        closeGpsReport();
        gpsReport = new GPSReport();
        gpsReport.start();
    }

    private void closeGpsReport() {
        if (gpsReport != null) {
            gpsReport.setSuspend(true);
            try {
                gpsReport.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            gpsReport = null;
        }
    }

    private GPSReport gpsReport;

    private class GPSReport extends Thread {

        private boolean suspend = false;

        public void setSuspend(boolean suspend) {
            this.suspend = suspend;
        }

        @Override
        public void run() {
            super.run();

            String time = (String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchInfoInterval", "5");
            while (!suspend) {
                if (dispatchProtocol.trim().equals("DVR")) {
                    assembleGPSData(1);
                } else {
                    assembleGPSData(2);
                }
                try {
                    Thread.sleep((Integer.valueOf(time) * 1000));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }


        }
    }

    String langitudeTmp;
    String longitudeTmp;
    String speedTmp;

    /**
     * 调用上报GPS接口
     *
     * @param operation
     */
    private void assembleGPSData(int operation) {
        if (AppApplication.listBusLine != null && AppApplication.listBusLine.size() > 0) {
            ReportInfoModel reportInfoModel = new ReportInfoModel();
            reportInfoModel.setBusLineName(AppApplication.listBusLine.get(0).getBusLineName());
            if (GPSMonitor.wszLatitudeE != null && !GPSMonitor.wszLatitudeE.trim().equals("")) {
                reportInfoModel.setLongitudeE(GPSMonitor.wszLatitudeE);
                reportInfoModel.setLatitudeN(GPSMonitor.wszLatitudeN);
            } else {
                reportInfoModel.setLongitudeE("0");
                reportInfoModel.setLatitudeN("0");
            }

            //转换成度:
            //1. 度的部分直接就是31,
            //2.剩下的 MM.MMMM/60=度, 所以 47.8749/60=0.797915
            //则 转换成度是 31.797915°

            if (GPSMonitor.wszLatitude != null && !GPSMonitor.wszLatitude.trim().equals("")) {
                //经纬度转成度
                langitudeTmp = GPSMonitor.wszLatitude;
                LogUtils.d(TAG, "langitudeTmp:" + langitudeTmp);
                double ff = Double.valueOf(langitudeTmp) / 100;
                String[] langitudes = String.valueOf(ff).split("\\.");
                String dd = langitudes[1].substring(0, 2) + "." + langitudes[1].substring(2);
                double latValue = ((Double.valueOf(dd) / 60) + Double.valueOf(langitudes[0]));
                reportInfoModel.setLatitude(String.format(Locale.CHINA, "%.6f", latValue));
                LogUtils.d(TAG, "latValue:" + reportInfoModel.getLatitude());
                //dd = langitudeTmp.substring(0, 2);
                //double ff = Double.valueOf(langitudeTmp.substring(2)) / 60;
                //double latValue = (Double.valueOf(dd) + ff);

                longitudeTmp = GPSMonitor.wszLongitude;
                LogUtils.d(TAG, "longitudeTmp:" + longitudeTmp);
                ff = Double.valueOf(longitudeTmp) / 100;
                langitudes = String.valueOf(ff).split("\\.");
                dd = langitudes[1].substring(0, 2) + "." + langitudes[1].substring(2);
                double longValue = ((Double.valueOf(dd) / 60) + Double.valueOf(langitudes[0]));
                reportInfoModel.setLongitude(String.format(Locale.CHINA, "%.6f", longValue));
                LogUtils.d(TAG, "longValue:" + reportInfoModel.getLongitude());
                //dd = longitudeTmp.substring(0, 3);
                //ff = Double.valueOf(longitudeTmp.substring(3)) / 60;
                //double longValue = (Double.valueOf(dd) + ff);
            } else {
                reportInfoModel.setLongitude("0");
                reportInfoModel.setLatitude("0");
            }

            if (GPSMonitor.wSpeed != null && !GPSMonitor.wSpeed.trim().equals("")) {
                speedTmp = String.valueOf((Double.valueOf(GPSMonitor.wSpeed.trim()) * 1.852));
                reportInfoModel.setSpeed(Float.valueOf(speedTmp).intValue());
            } else {
                reportInfoModel.setSpeed(0);
            }

            if (GPSMonitor.wCourse != null && !GPSMonitor.wCourse.trim().equals("")) {
                reportInfoModel.setAngle(Float.valueOf(GPSMonitor.wCourse.trim()).intValue());
            } else {
                reportInfoModel.setAngle(361);
            }

            reportInfoModel.setDirection(AppApplication.listBusLine.get(0).getDirection());
            reportInfoModel.setBusNo(currentStation);
            if (!isNextStation) {
                reportInfoModel.setStatus(0);
            } else {
                reportInfoModel.setStatus(1);
            }
            reportInfoModel.setOverSpeed(1);

            if (operation == 1) {
                DVRProtocol.getInstance().sendGPSReport(reportInfoModel);
            } else if (operation == 2) {
                if (SocketManage.getInstance().iHeartbeat) {
                    if (!SocketManage.getInstance().isClosed() && SocketManage.getInstance().isConnected()) {
                        byte[] mPkgAll = GenerateReqPackage.gpsReport(reportInfoModel);
                        SocketManage.getInstance().sendReq(mPkgAll);
                        mPkgAll = null;
                    } else {
                        SocketManage.getInstance().iHeartbeat = false;
                    }
                } else {
                    if (MainActivity.this != null) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                AppApplication.cmsState = getResources().getString(R.string.unconnected);
                                if (tvCMS != null) {
                                    tvCMS.setText(String.format(cmsValue, AppApplication.cmsState));
                                }
                            }
                        });
                    }
                }

                if (SocketManage.getInstance().heartbeatTime > 0) {
                    if (((System.currentTimeMillis() / 1000) - SocketManage.getInstance().heartbeatTime) > 45) {
                        LogUtils.d(TAG, "Main进入TCP重连.");
                        SocketManage.getInstance().closeAllSocket();
                        SocketManage.getInstance().connect();
                    }
                }

            }
            reportInfoModel = null;
        }
    }

    /**
     * 调用上报站点信息
     *
     * @param operation
     */
    private void assembleSiteInfoReport(int operation, BusLineModel busLineModel) {
        ReportInfoModel reportInfoModel = new ReportInfoModel();
        reportInfoModel.setBusLineName(busLineModel.getBusLineName());
        reportInfoModel.setDirection(busLineModel.getDirection());
        reportInfoModel.setBusNo(busLineModel.getBusNo());
        if (!isNextStation) {
            reportInfoModel.setStatus(0);
        } else {
            reportInfoModel.setStatus(1);
        }
        reportInfoModel.setBusName(busLineModel.getBusName());
        if (busLineModel.getSpeedLimit() != null && !busLineModel.getSpeedLimit().trim().equals("")) {
            reportInfoModel.setSpeedLimit(Integer.valueOf(busLineModel.getSpeedLimit()));
        } else {
            reportInfoModel.setSpeedLimit(0);
        }

        if (GPSMonitor.wSpeed != null && !GPSMonitor.wSpeed.trim().equals("")) {
            String speedTmp = String.valueOf((Double.valueOf(GPSMonitor.wSpeed.trim()) * 1.852));
            reportInfoModel.setSpeed(Float.valueOf(speedTmp).intValue());
        } else {
            reportInfoModel.setSpeed(0);
        }

        if (operation == 1) {
            DVRProtocol.getInstance().sendSiteInfo(reportInfoModel);
        } else if (operation == 2) {
            byte[] mPkgAll = GenerateReqPackage.siteInfo(reportInfoModel);
            SocketManage.getInstance().sendReq(mPkgAll);
            mPkgAll = null;
        }
        reportInfoModel = null;
    }

    private void assembleDriversSignInOut(int operation, String cardId) {
        if (AppApplication.currentBusLineModel != null) {
            ReportInfoModel reportInfoModel = new ReportInfoModel();
            reportInfoModel.setBusLineName(AppApplication.currentBusLineModel.getBusLineName());
            try {
                reportInfoModel.setCardNo(JavaUtils.stringToGBK(cardId.substring(2, 10)));
                reportInfoModel.setDriverId(Long.valueOf(JavaUtils.stringToGBK(cardId.substring(10, 18))));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            reportInfoModel.setdStatus(1);
            if (operation == 1) {
                DVRProtocol.getInstance().sendDriversSignInOut(reportInfoModel);
            } else if (operation == 2) {
                byte[] mPkgAll = GenerateReqPackage.driversSignInOut(reportInfoModel);
                SocketManage.getInstance().sendReq(mPkgAll);
                mPkgAll = null;
            }
        } else {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    toastShow(R.string.main_paycard_tip);
                }
            });
        }
    }

    /**
     * 调用上报超速报警信息
     *
     * @param operation
     */
    private void assembleSpeedReport(int operation, ReportInfoModel reportInfoModel) {
        if (!isNextStation) {
            reportInfoModel.setStatus(0);
        } else {
            reportInfoModel.setStatus(1);
        }

        if (operation == 1) {
            DVRProtocol.getInstance().sendSpeedAlarm(reportInfoModel);
        } else if (operation == 2) {
            byte[] mPkgAll = GenerateReqPackage.speedAlarm(reportInfoModel);
            SocketManage.getInstance().sendReq(mPkgAll);
            mPkgAll = null;
        }
    }

    /**
     * 调用发车上报消息
     *
     * @param operation
     */
    private void assembleFirstStationReport(int operation, BusLineModel busLineModel) {
        reverseDispatchTimer();
        ReportInfoModel reportInfoModel = new ReportInfoModel();
        reportInfoModel.setBusLineName(busLineModel.getBusLineName());
        reportInfoModel.setDirection((int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.UPLINK, 0));
        reportInfoModel.setLineGuid((int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.LINEGUID, 0));
        reportInfoModel.setScheduleNo((int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.SCHEDULENO, 0));
        reportInfoModel.setTimesNo((int) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.TIMESNO, 0));
        reportInfoModel.setBusName(AppApplication.listBusLine.get(AppApplication.listBusLine.size() - 1).getBusName());
        if (operation == 1) {
            DVRProtocol.getInstance().sendStartBusReport(reportInfoModel);
        } else if (operation == 2) {
            byte[] mPkgAll = GenerateReqPackage.startBusReport(reportInfoModel);
            SocketManage.getInstance().sendReq(mPkgAll);
            mPkgAll = null;
        }
        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DISPATCHSTATE, 1);
        reportInfoModel = null;
    }

    /**
     * 调用回复调度下发
     *
     * @param operation
     */
    private void assembleDispatchReply(int operation, ReportInfoModel reportInfoModel) {
        if (operation == 1) {
            DVRProtocol.getInstance().sendDispatchReply(reportInfoModel);
        } else if (operation == 2) {
            byte[] mPkgAll = GenerateReqPackage.dispatchReply(reportInfoModel);
            SocketManage.getInstance().sendReq(mPkgAll);
            mPkgAll = null;
        }
        reportInfoModel = null;
    }

    /**
     * 调用回复短息
     *
     * @param operation
     */
    private void assembleNoticeReply(int operation, ReportInfoModel reportInfoModel) {
        if (operation == 1) {
            DVRProtocol.getInstance().sendLowerReply(reportInfoModel);
        } else if (operation == 2) {
            byte[] mPkgAll = GenerateReqPackage.lowerReply(reportInfoModel);
            SocketManage.getInstance().sendReq(mPkgAll);
            mPkgAll = null;
        }
        reportInfoModel = null;
    }

    /**
     * 调用签到签退消息
     *
     * @param operation
     */
    private void assembleSignInOut(int operation, ReportInfoModel reportInfoModel) {
        reportInfoModel.setBusLineName("");
        reportInfoModel.setCardNo("");
        reportInfoModel.setDriverId(12);
        reportInfoModel.setStatus(1);//0:签退 1:签到
        if (operation == 1) {
            DVRProtocol.getInstance().sendDriversSignInOut(reportInfoModel);
        } else if (operation == 2) {
            byte[] mPkgAll = GenerateReqPackage.driversSignInOut(reportInfoModel);
            SocketManage.getInstance().sendReq(mPkgAll);
            mPkgAll = null;
        }
    }

    /**
     * 整点报时
     */
    private void startTimer() {
        if (((String) SPUserInfoUtils.get(MainActivity.this, "IfIntegralPoint", "否")).trim().equals("是")) {
            IntentFilter timeFilter = new IntentFilter();
            timeFilter.addAction(Intent.ACTION_TIME_TICK);
            registerReceiver(mTimeReceiver, timeFilter);
        }
    }

    private BroadcastReceiver mTimeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Calendar cal = Calendar.getInstance();
            int hour = cal.get(Calendar.HOUR_OF_DAY);
            int min = cal.get(Calendar.MINUTE);

            LogUtils.d("mTimeReceiver", "Time:" + System.currentTimeMillis() + ",hour:" + hour);
            if (min == 0) {
                nowTime(hour);
            }
        }
    };

    /**
     * 清除时间
     */
    private void clearTimer() {
        if (((String) SPUserInfoUtils.get(MainActivity.this, "IfIntegralPoint", "否")).trim().equals("是")) {
            unregisterReceiver(mTimeReceiver);
        }
    }

    private lhxy_rfid mDrvRfid;

    /**
     * 初始化刷卡
     */
    private void initRfid() {
        Log.v(TAG, "read rfid init");
        try {
            mDrvRfid = new lhxy_rfid();
            mDrvRfid.RfidInit();
            rfidThread = new RfidThread();
            rfidThread.start();
        } catch (Throwable throwable) {
            mDrvRfid = null;
            rfidThread = null;
            Log.w(TAG, "RFID unavailable, skip legacy RFID initialization in current runtime", throwable);
        }
    }


    private RfidThread rfidThread;

    private boolean isRfidPlay = true;
    private volatile boolean isRfidGetReport = true;

    private class RfidThread extends Thread {

        private boolean suspend = false;
        private byte[] rfidID = new byte[17];

        public void setSuspend(boolean suspend) {
            this.suspend = suspend;
        }

        @Override
        public void run() {
            super.run();
            while (!suspend) {
                rfidID = mDrvRfid.RfidGetId();
                if (rfidID[0] == (byte) 0xFF) {
                    String cardId = JavaUtils.bytesToHexString(rfidID, rfidID.length);
                    LogUtils.v(TAG, "read rfid success");
                    SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.DRIVERCARDID, cardId);
                    if (dispatchProtocol.trim().equals("DVR")) {
                        assembleDriversSignInOut(1, cardId);
                    } else if (dispatchProtocol.trim().equals("ALINK")) {
                        if (SocketManage.getInstance().iHeartbeat) {
                            assembleDriversSignInOut(2, cardId);
                        }
                    } else if (dispatchProtocol.trim().equals("808") || dispatchProtocol.trim().equals("JQ808")) {
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.ISRFIDGETREPORT, false);
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.CARDTIME, JavaUtils.dateToString(new Date(), "yyMMddHHmmss"));
                        isRfidGetReport = false;
                        isRfidPlay = false;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String cardStatusInfo1 = SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.CARDSTATUSINFO, "0").toString();
                                    String[] cardStatusArray = cardStatusInfo1.split("\\*");
                                    String singInTip = "";
                                    String singInShow = "";
                                    String card = JavaUtils.stringToGBK(cardId.substring(10, 18));
                                    if (cardStatusArray.length > 1) {
                                        if (cardStatusArray[0].equals(cardId.substring(10, 18))) {
                                            if (cardStatusArray[1].equals("3")) {
                                                singInTip = "签退成功卡号" + card;
                                                singInShow = "已签退 ";
                                            } else {
                                                singInTip = "签到成功卡号" + card;
                                                singInShow = "已签到 ";
                                            }
                                        } else {
                                            singInTip = "签到成功卡号" + card;
                                            singInShow = "已签到 ";
                                        }
                                    } else {
                                        singInTip = "签到成功卡号" + card;
                                        singInShow = "已签到 ";
                                    }
                                    tvDriver.setText(singInShow + card);
                                    VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                    voicePlayOperationParam.setOperation(3);
                                    voicePlayOperationParam.setContent(singInTip);
                                    initMediaPlayer(voicePlayOperationParam);
                                } catch (UnsupportedEncodingException e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                        if (SocketManage.getInstance().iHeartbeat) {
                            assembleDriversSignInOut(3, cardId);
                        }
                    } else if (dispatchProtocol.trim().equals("AL808")) {
                        String cardStatusInfo = SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.CARDSTATUSINFO, "0").toString();
                        String[] cardStatusArray = cardStatusInfo.split("\\*");
                        if (cardStatusArray.length > 1) {
                            if (cardStatusArray[0].equals(cardId.substring(10, 18))) {
                                if (cardStatusArray[1].equals("3")) {
                                    cardStatusInfo = cardId.substring(10, 18) + "*4";
                                } else {
                                    cardStatusInfo = cardId.substring(10, 18) + "*3";
                                }
                            } else {
                                cardStatusInfo = cardId.substring(10, 18) + "*3";
                            }
                        } else {
                            cardStatusInfo = cardId.substring(10, 18) + "*3";
                        }
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.CARDSTATUSINFO, cardStatusInfo);
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.ISRFIDGETREPORT, false);
                        SPUserInfoUtils.put(AppApplication.getContext(), SPUserInfoUtils.CARDTIME, JavaUtils.dateToString(new Date(), "yyMMddHHmmss"));
                        isRfidPlay = false;
                        isRfidGetReport = false;
                        if (SocketManage.getInstance().iHeartbeat) {
                            assembleDriversSignInOut(4, cardId);
                        }
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String cardStatusInfo1 = SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.CARDSTATUSINFO, "0").toString();
                                    String[] cardStatusArray = cardStatusInfo1.split("\\*");
                                    String singInTip = "";
                                    String singInShow = "";
                                    String card = JavaUtils.stringToGBK(cardId.substring(10, 18));
                                    if (cardStatusArray.length > 1) {
                                        if (cardStatusArray[0].equals(cardId.substring(10, 18))) {
                                            if (cardStatusArray[1].equals("3")) {
                                                singInTip = "签到成功卡号" + card;
                                                singInShow = "已签到 ";
                                            } else {
                                                singInTip = "签退成功卡号" + card;
                                                singInShow = "已签退 ";
                                            }
                                        } else {
                                            singInTip = "签到成功卡号" + card;
                                            singInShow = "已签到 ";
                                        }
                                    } else {
                                        singInTip = "签到成功卡号" + card;
                                        singInShow = "已签到 ";
                                    }
                                    tvDriver.setText(singInShow + card);
                                    VoicePlayOperationParam voicePlayOperationParam = new VoicePlayOperationParam();
                                    voicePlayOperationParam.setOperation(3);
                                    voicePlayOperationParam.setContent(singInTip);
                                    initMediaPlayer(voicePlayOperationParam);
                                } catch (UnsupportedEncodingException e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                    }
                    mDrvRfid.RfidWaitCardOff();
                } else if (!isRfidGetReport) {
                    String cardId = (String) SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.DRIVERCARDID, "");


//                    String cardStatusInfo = SPUserInfoUtils.get(AppApplication.getContext(), SPUserInfoUtils.CARDSTATUSINFO, "0").toString();
//                    String[] cardStatusArray = cardStatusInfo.split("\\*");
                    if (dispatchProtocol.trim().equals("AL808")) {
                        if (SocketManage.getInstance().iHeartbeat) {
                            assembleDriversSignInOut(4, cardId);
                        }
                    } else if (dispatchProtocol.trim().equals("808") || dispatchProtocol.trim().equals("JQ808")) {
                        if (SocketManage.getInstance().iHeartbeat) {
                            assembleDriversSignInOut(3, cardId);
                        }
                    }
                }

                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            rfidID = null;
        }

    }

    private void closeRfid() {
        if (rfidThread != null) {
            rfidThread.setSuspend(true);
        }
    }


    /**
     * 初始化本地离线TTS
     */
    private void initTTS() {
        systemTTS = SystemTTS.getInstance(getApplicationContext());
        systemTTS.setCallback(iCallBack);
    }

    ICallBack iCallBack = new ICallBack() {
        @Override
        public void onCompleted(int code) {
            switch (code) {
                case 0:
                    controlHorn(false, false, false, 0);
                    break;
            }
        }
    };

    private void stopTTS() {
        controlHorn(false, false, false, 0);
        if (systemTTS != null) {
            if (systemTTS.isPlaying()) {
                systemTTS.stopSpeak();
            }
        }
    }

    private void closeTTS() {
        if (systemTTS != null) {
            systemTTS.destroy();
        }
    }


    private void closeService() {

        if (netWorkReceiver != null) {
            unregisterReceiver(netWorkReceiver);
        }

        if (msgReceiver != null) {
            //注销广播
            unregisterReceiver(msgReceiver);
        }

        if (intentAdvertPlatform != null) {
            this.unbindService(connAdvertPlatform);
            intentAdvertPlatform = null;
        }

        closeResDownLoadService();

        if (intentUpApp != null) {
            this.unbindService(connUpApp);
            intentUpApp = null;
        }
    }

    @Override
    public void onBackPressed() {
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK)) {
            finish();
            return true;
        } else {
            return super.onKeyDown(keyCode, event);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (initThread != null) {
            initThread.setSuspend(true);
            try {
                initThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            initThread = null;
        }
        Running = false;
        gpsSerialPortResultListener = null;
        closeAllCamera();
        unregisterReceiver(netWorkStateReceiver);
        telephoneyManager.listen(phoneSignalStateListener, PhoneStateListener.LISTEN_NONE);
        phoneSignalStateListener = null;
        telephoneyManager = null;
        closeService();
        closeTTS();
        closeShouting();
        close485SerialPort();
        closeGpsReport();
        reverseDispatchTimer();
        DVRProtocol.getInstance().close232SerialPort();
        SocketManage.getInstance().closeAllSocket();
        mvpPresenter.detachView();
        closeRfid();
        shoutingHandle.removeCallbacksAndMessages(null);
        if (AppApplication.opd != null) {
            AppApplication.opd.closePorts();
            AppApplication.opd = null;
        }
        ButterKnife.unbind(this);
//        RefWatcher refWatcher = AppApplication.getRefWatcher(this);//1
//        refWatcher.watch(this);
    }
}
