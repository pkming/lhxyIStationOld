package com.lhxy.istationdevice.common.utils.log;

import android.content.Context;
import android.util.Log;

import com.lhxy.istationdevice.BuildConfig;
import com.lhxy.istationdevice.common.Constants;
import com.lhxy.istationdevice.common.utils.JavaUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Calendar;

/**
 * --
 * Created by 李凯 on 2018/8/19.
 */

public class LogUtils {

    private static com.lhxy.istationdevice.common.utils.log.Level currentLevel;
    private static boolean isWriter = false;
    private static FileOutputStream fos = null;//FileOutputStream会自动调用底层的close()方法，不用关闭
    private static OutputStreamWriter osWriter = null;
    private static BufferedWriter writer = null;
    private static final String LOG_FORMAT = "%s %s-%s/%s %s/%s ";
    private static String logFilePath = Constants.SD_ROOT + Constants.LOG_RES_PATH;
    private static String pkgName = "";
    private static File logFold;

    /**
     * 日志组件初始化
     *
     * @param appCtx   application 上下文
     * @param isWriter 是否保存文件
     * @param level    日志级别
     */
    public static void initialize(Context appCtx, boolean isWriter, Level level) {
        currentLevel = level;
        if (level == Level.CLOSE) {
            LogUtils.isWriter = false;
            return;
        }
        LogUtils.isWriter = isWriter;
        if (!LogUtils.isWriter) {//不保存日志到文件
            return;
        }

        pkgName = appCtx.getPackageName();
        logFold = new File(logFilePath);
        boolean flag = false;
        if (!(flag = logFold.exists()))
            flag = logFold.mkdirs();
        if (!flag) {
            LogUtils.isWriter = false;
            return;
        }
        logFilePath += "/info.log";
        try {
            File logFile = new File(logFilePath);
            if (!(flag = logFile.exists()))
                flag = logFile.createNewFile();
            LogUtils.isWriter = isWriter & flag;
            if (LogUtils.isWriter) {
                fos = new FileOutputStream(logFile, true);
                osWriter = new OutputStreamWriter(fos);
                writer = new BufferedWriter(osWriter);
            }
        } catch (IOException e) {
            e.printStackTrace();
            LogUtils.isWriter = false;
        }
    }


    public static void i(String tag, String msg) {
        if (currentLevel.value > Level.INFO.value)
            return;
        if (isWriter) {
            write(tag, msg, "I", null);
        }

        if (BuildConfig.DEBUG) {
            Log.i(tag, msg);
        }

    }

    public static void i(String tag, String msg, Throwable throwable) {
        if (currentLevel.value > Level.INFO.value)
            return;
        if (isWriter) {
            write(tag, msg, "I", throwable);
        }
        if (BuildConfig.DEBUG) {
            Log.i(tag, msg, throwable);
        }
    }

    public static void v(String tag, String msg) {
        if (currentLevel.value > Level.VERBOSE.value)
            return;
        if (isWriter) {
            write(tag, msg, "V", null);
        }
        if (BuildConfig.DEBUG) {
            Log.v(tag, msg);
        }
    }

    public static void v(String tag, String msg, Throwable throwable) {
        if (currentLevel.value > Level.VERBOSE.value)
            return;
        if (isWriter) {
            write(tag, msg, "V", throwable);
        }
        if (BuildConfig.DEBUG) {
            Log.v(tag, msg, throwable);
        }
    }

    public static void d(String tag, String msg) {
        if (currentLevel.value > Level.DEBUG.value)
            return;
        if (isWriter) {
            write(tag, msg, "D", null);
        }
        if (BuildConfig.DEBUG) {
            Log.d(tag, msg);
        }
    }

    public static void d(String tag, String msg, Throwable throwable) {
        if (currentLevel.value > Level.DEBUG.value)
            return;
        if (isWriter) {
            write(tag, msg, "D", throwable);
        }
        if (BuildConfig.DEBUG) {
            Log.d(tag, msg, throwable);
        }
    }

    public static void e(String tag, String msg) {
        if (currentLevel.value > Level.ERROR.value)
            return;
        if (isWriter) {
            write(tag, msg, "E", null);
        }
        if (BuildConfig.DEBUG) {
            Log.e(tag, msg);
        }
    }

    public static void e(String tag, String msg, Throwable throwable) {
        if (currentLevel.value > Level.ERROR.value)
            return;
        if (isWriter) {
            write(tag, msg, "E", throwable);
        }
        if (BuildConfig.DEBUG) {
            Log.e(tag, msg, throwable);
        }
    }

    public static void w(String tag, String msg) {
        if (currentLevel.value > Level.WARN.value)
            return;
        if (isWriter) {
            write(tag, msg, "W", null);
        }
        if (BuildConfig.DEBUG) {
            Log.w(tag, msg);
        }
    }

    public static void w(String tag, String msg, Throwable throwable) {
        if (currentLevel.value > Level.WARN.value)
            return;
        if (isWriter) {
            write(tag, msg, "W", throwable);
        }
        if (BuildConfig.DEBUG) {
            Log.w(tag, msg, throwable);
        }
    }

    public static void i(Object target, String msg) {
        i(target.getClass().getSimpleName(), msg);
    }

    public static void i(Object target, String msg, Throwable throwable) {
        i(target.getClass().getSimpleName(), msg, throwable);
    }

    public static void v(Object target, String msg) {
        v(target.getClass().getSimpleName(), msg);
    }

    public static void v(Object target, String msg, Throwable throwable) {
        v(target.getClass().getSimpleName(), msg, throwable);
    }

    public static void d(Object target, String msg) {
        d(target.getClass().getSimpleName(), msg);
    }

    public static void d(Object target, String msg, Throwable throwable) {
        d(target.getClass().getSimpleName(), msg, throwable);
    }

    public static void e(Object target, String msg) {
        e(target.getClass().getSimpleName(), msg);
    }

    public static void e(Object target, String msg, Throwable throwable) {
        e(target.getClass().getSimpleName(), msg, throwable);
    }

    public static void w(Object target, String msg) {
        w(target.getClass().getSimpleName(), msg);
    }

    public static void w(Object target, String msg, Throwable throwable) {
        w(target.getClass().getSimpleName(), msg, throwable);
    }

    /**
     * 写文件操作
     *
     * @param tag       日志标签
     * @param msg       日志内容
     * @param level     日志级别
     * @param throwable 异常捕获
     */
    private static void write(String tag, String msg, String level, Throwable throwable) {
        String timeStamp = JavaUtils.dateToString(Calendar.getInstance().getTime());
        try {
            File logFile = new File(logFilePath);
            if (!logFile.exists()) {
                logFile.createNewFile();
                if (LogUtils.isWriter) {
                    fos = new FileOutputStream(logFile, true);
                    osWriter = new OutputStreamWriter(fos);
                    writer = new BufferedWriter(osWriter);
                }
            }

            writer.write(String.format(LOG_FORMAT, timeStamp, "" + android.os.Process.myPid(), "" + android.os.Process.myPid(), pkgName, level, tag));
            writer.write(msg);
            writer.newLine();
            writer.flush();
            osWriter.flush();
            fos.flush();
            if (throwable != null)
                saveCrash(throwable);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 保存异常
     *
     * @param throwable
     * @throws IOException
     */
    private static void saveCrash(Throwable throwable) throws IOException {
        StringWriter sWriter = new StringWriter();
        PrintWriter pWriter = new PrintWriter(sWriter);
        throwable.printStackTrace(pWriter);
        Throwable cause = throwable.getCause();
        while (cause != null) {
            cause.printStackTrace(pWriter);
            cause = cause.getCause();
        }
        pWriter.flush();
        pWriter.close();
        sWriter.flush();
        String crashInfo = writer.toString();
        sWriter.close();
        writer.write(crashInfo);
        writer.newLine();
        writer.flush();
        osWriter.flush();
        fos.flush();
    }

}
