package com.lhxy.istationdevice;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.StrictMode;
import android.support.multidex.MultiDex;

import com.lhxy.istationdevice.common.utils.language.LocalManageUtil;
import com.lhxy.istationdevice.common.utils.log.Level;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;
import com.lhxy.istationdevice.retrofit.request.UploadDownloadReqBody;
import com.squareup.leakcanary.LeakCanary;
import com.squareup.leakcanary.RefWatcher;
import com.tencent.bugly.crashreport.CrashReport;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import hcjy.ggx.SerialInterfaceAssistant.OpenDevs;

/**
 * --
 * Created by 李凯 on 17/4/10.
 */

public class AppApplication extends Application {

    @SuppressLint("StaticFieldLeak") //忽略警告
    private static AppApplication instance;

    @SuppressLint("StaticFieldLeak") //忽略警告
    protected static Context context;

    public static List<BusLineModel> listBusLine = new ArrayList<>();
    public static List<BusLineFriendRemindModel> listBusLineFriendRemindModel = new ArrayList<>();
    public static Map<String, BusLineModel> mapBusLine = new HashMap<String, BusLineModel>();
    public static BusLineModel currentBusLineModel;
    public static Map<String, String> mapDispatch = new HashMap<String, String>();

    public static String downloadUrl = "";
    //    public static Calendar calendar = Calendar.getInstance();
    public static boolean gotoSiteCollection = false;
    public static String gpsState = "";
    public static String simState = "无信号";
    public static String cmsState = "未连接";
    public static String wifiState = "无连接";
    public static OpenDevs opd;
//    public static SendBusLog sendBusLog;//发本地日志到邮箱
    //    public static boolean iDebug = false;//是否打印日志 true:打印 false:不打印
    public static UploadDownloadReqBody uploadDownloadReqBody = new UploadDownloadReqBody();
    public static Map<String, String> fileAnalyticStatistics = new HashMap<String, String>();
    /**
     * 维护Activity 的list
     */
    private static List<Activity> mActivitys = Collections
            .synchronizedList(new LinkedList<Activity>());

    public static boolean iLocalUpdate = false;//是否U盘更新公交数据
    public static boolean iLocalUpdateApp = false;//是否U盘更新App
//    private RefWatcher refWatcher;

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        //保存系统选择语言
        LocalManageUtil.onConfigurationChanged(getApplicationContext());
    }

    @Override
    public void onCreate() {
        super.onCreate();
        context = this.getApplicationContext();
        this.instance = this;
        registerActivityListener();
        LogUtils.initialize(context, false, Level.VERBOSE);
//        initEmailReporter();
        LocalManageUtil.setApplicationLanguage(this);

//        if (BuildConfig.DEBUG) {
//            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
//                    .detectAll()//监测所有内容
//                    .penaltyLog()//违规对log日志
//                    .penaltyDeath()//违规Crash
//                    .detectNetwork()
//                    .detectDiskReads()
//                    .detectDiskWrites()
//                    .build());
//
//            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
//                    .detectAll()//监测所以内容
//                    .penaltyLog()//违规对log日志
//                    .penaltyDeath()//违规Crash
//                    .detectLeakedClosableObjects()
//                    .detectLeakedSqlLiteObjects()
//                    .detectActivityLeaks()
//                    .build());
//        }
//        refWatcher= setupLeakCanary();//检查app有没有
        CrashReport.initCrashReport(getApplicationContext());
    }

    @Override
    protected void attachBaseContext(Context base) {
        //保存系统选择语言
        LocalManageUtil.saveSystemCurrentLanguage(base);
        super.attachBaseContext(LocalManageUtil.setLocal(base));
        MultiDex.install(this);
    }

    @Override
    public void onTerminate() {
        // 程序终止的时候执行
        super.onTerminate();
    }

    public static AppApplication getInstance() {
        return instance;
    }

    public static Context getContext() {
        return context;
    }

    private RefWatcher setupLeakCanary() {
        if (LeakCanary.isInAnalyzerProcess(this)) {
            return RefWatcher.DISABLED;
        }
        return LeakCanary.install(this);
    }

//    public static RefWatcher getRefWatcher(Context context) {
//        AppApplication leakApplication = (AppApplication) context.getApplicationContext();
//        return leakApplication.refWatcher;
//    }

    /**
     * 使用EMAIL发送日志
     */
    private void initEmailReporter() {
//        CrashEmailReporter reporter = new CrashEmailReporter(this);
//        reporter.setReceiver("353567523@qq.com");
//        reporter.setSender("likai_java@163.com");
//        reporter.setSendPassword("13789180587lika");
//        reporter.setSMTPHost("smtp.163.com");
//        reporter.setPort("465");
//        AndroidCrash.getInstance().setCrashReporter(reporter).init(this);

        //发本地日志到邮箱
//        sendBusLog = SendBusLog.getInstance();
//        sendBusLog.setReceiver("353567523@qq.com");
//        sendBusLog.setSender("likai_java@163.com");
//        sendBusLog.setSendPassword("13789180587lika");
//        sendBusLog.setSMTPHost("smtp.163.com");
//        sendBusLog.setPort("465");
//        sendBusLog.setFile(new File(Constants.SD_ROOT + Constants.LOG_RES_PATH + "/info.log"));
    }

    /**
     * 使用HTTP发送日志
     */
    private void initHttpReporter() {
//        CrashHttpReporter reporter = new CrashHttpReporter(this) {
//            /**
//             * 重写此方法，可以弹出自定义的崩溃提示对话框，而不使用系统的崩溃处理。
//             * @param thread
//             * @param ex
//             */
//            @Override
//            public void closeApp(Thread thread, Throwable ex) {
//                final Activity activity = currentActivity();
//                Toast.makeText(activity, "发生异常，正在退出", Toast.LENGTH_SHORT).show();
//                // 自定义弹出对话框
//                new AlertDialog.Builder(activity).
//                        setMessage("程序发生异常，现在退出").
//                        setPositiveButton("确定", new DialogInterface.OnClickListener() {
//                            @Override
//                            public void onClick(DialogInterface dialog, int which) {
//                                AppApplication.appExit(activity);
//                            }
//                        }).create().show();
//                Log.d("MyApplication", "thead:" + Thread.currentThread().getName());
//            }
//        };
//        reporter.setUrl("接收你请求的API").setFileParam("fileName")
//                .setToParam("to").setTo("你的接收邮箱")
//                .setTitleParam("subject").setBodyParam("message");
//        reporter.setCallback(new CrashHttpReporter.HttpReportCallback() {
//            @Override
//            public boolean isSuccess(int i, String s) {
//                return s.endsWith("ok");
//            }
//        });
//        AndroidCrash.getInstance().setCrashReporter(reporter).init(this);
    }

    /**
     * @param activity 作用说明 ：添加一个activity到管理里
     */
    public void pushActivity(Activity activity) {
        mActivitys.add(activity);
    }

    /**
     * @param activity 作用说明 ：删除一个activity在管理里
     */
    public void popActivity(Activity activity) {
        mActivitys.remove(activity);
    }


    /**
     * get current Activity 获取当前Activity（栈中最后一个压入的）
     */
    public static Activity currentActivity() {
        if (mActivitys == null || mActivitys.isEmpty()) {
            return null;
        }
        Activity activity = mActivitys.get(mActivitys.size() - 1);
        return activity;
    }

    /**
     * 结束当前Activity（栈中最后一个压入的）
     */
    public static void finishCurrentActivity() {
        if (mActivitys == null || mActivitys.isEmpty()) {
            return;
        }
        Activity activity = mActivitys.get(mActivitys.size() - 1);
        finishActivity(activity);
    }

    /**
     * 结束指定的Activity
     */
    public static void finishActivity(Activity activity) {
        if (mActivitys == null || mActivitys.isEmpty()) {
            return;
        }
        if (activity != null) {
            mActivitys.remove(activity);
            activity.finish();
            activity = null;
        }
    }

    /**
     * 结束指定类名的Activity
     */
    public static void finishActivity(Class<?> cls) {
        if (mActivitys == null || mActivitys.isEmpty()) {
            return;
        }
        for (Activity activity : mActivitys) {
            if (activity.getClass().equals(cls)) {
                finishActivity(activity);
            }
        }
    }

    /**
     * 返回所以打开的Activity
     *
     * @return
     */
    public static List<Activity> findActivitys() {
        return mActivitys;
    }

    /**
     * 按照指定类名找到activity
     *
     * @param cls
     * @return
     */
    public static Activity findActivity(Class<?> cls) {
        Activity targetActivity = null;
        if (mActivitys != null) {
            for (Activity activity : mActivitys) {
                if (activity.getClass().equals(cls)) {
                    targetActivity = activity;
                    break;
                }
            }
        }
        return targetActivity;
    }

    /**
     * @return 作用说明 ：获取当前最顶部activity的实例
     */
    public Activity getTopActivity() {
        Activity mBaseActivity = null;
        synchronized (mActivitys) {
            final int size = mActivitys.size() - 1;
            if (size < 0) {
                return null;
            }
            mBaseActivity = mActivitys.get(size);
        }
        return mBaseActivity;

    }

    /**
     * @return 作用说明 ：获取当前最顶部的acitivity 名字
     */
    public String getTopActivityName() {
        Activity mBaseActivity = null;

        synchronized (mActivitys) {
            final int size = mActivitys.size() - 1;
            if (size < 0) {
                return null;
            }
            mBaseActivity = mActivitys.get(size);
        }
        return mBaseActivity.getClass().getName();
    }

    /**
     * 结束所有Activity
     */
    public static void finishAllActivity() {
        if (mActivitys == null) {
            return;
        }
        for (Activity activity : mActivitys) {
            activity.finish();
        }
        mActivitys.clear();
    }

    /**
     * 退出应用程序
     */
    public static void appExit() {
        try {
            finishAllActivity();
        } catch (Exception e) {
        }
    }

    /**
     * 退出应用程序
     */
    @SuppressLint("MissingPermission")
    public static void appExit(Context context) {
        try {
            finishAllActivity();
            ActivityManager manager = (ActivityManager) context
                    .getSystemService(Context.ACTIVITY_SERVICE);
            manager.killBackgroundProcesses(context.getPackageName());
            System.exit(0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void registerActivityListener() {
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                /**
                 *  监听到 Activity创建事件 将该 Activity 加入list
                 */
                pushActivity(activity);

            }

            @Override
            public void onActivityStarted(Activity activity) {

            }

            @Override
            public void onActivityResumed(Activity activity) {

            }

            @Override
            public void onActivityPaused(Activity activity) {

            }

            @Override
            public void onActivityStopped(Activity activity) {

            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {

            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (null == mActivitys && mActivitys.isEmpty()) {
                    return;
                }
                if (mActivitys.contains(activity)) {
                    /**
                     *  监听到 Activity销毁事件 将该Activity 从list中移除
                     */
                    popActivity(activity);
                }
            }
        });
    }

}
