package com.lhxy.istationdevice.common;

import android.os.Environment;

import java.io.File;

/**
 * --
 * Created by 李凯 on 2018/8/12.
 */

public class Constants {

    public static final String SD_ROOT = Environment
            .getExternalStorageDirectory().getPath() + File.separator;
    public static final String APP_PATH="IStationDevice";
    public static final String TMP_LOCAL_RES_PATH="IStationDevice/TmpLocalRes";
    public static final String TMP_NETWORK_RES_PATH="IStationDevice/TmpNetWorkRes";
    public static final String APK_RES_PATH="IStationDevice/ApkRes";
    public static final String APK_RES_PATH_NEW=SD_ROOT+"IStationDevice/ApkRes";
    public static final String APK_RES_NAME="K80.apk";
    public static final String BUS_RES_PATH="IStationDevice/BusRes";
    public static final String BUS_RES_SFile_PATH="IStationDevice/BusRes/SourceFile";
    public static final String LOG_RES_PATH="IStationDevice/Log";
    public static final String MONITOR_VIDEO_RES_PATH="IStationDevice/MonitorVideo";
    public static final String ADVERT_RES_PATH="IStationDevice/Advert";
    public static final String TTS_PATH="IStationDevice/TTSVoicePkt";
    public static final String TTS_KEY="dwinvcmxonftxk6xr3x5qdkfmi6p3akqtyinfuye";
    public static final String TTS_SECRET="5187bab7d633015ba4bd2c3d6297bebf";

    public static final int FTP_CONNECT_SUCCESS = 0x0;// ftp连接成功
    public static final int FTP_CONNECT_FAIL = 0x1;// ftp连接失败
    public static final int FTP_DISCONNECT_SUCCESS = 0x2;// ftp断开连接
    public static final int FTP_FILE_NOTEXISTS = 0x3;// ftp上文件不存在

    public static final int FTP_UPLOAD_SUCCESS = 0x4;// ftp文件上传成功
    public static final int FTP_UPLOAD_FAIL = 0x5;// ftp文件上传失败
    public static final int FTP_UPLOAD_LOADING = 0x6;// ftp文件正在上传

    public static final int FTP_DOWN_INIT = 0x14;// ftp数据初绐化
    public static final int FTP_DOWN_LOADING = 0x7;// ftp文件正在下载
    public static final int FTP_DOWN_SUCCESS = 0x8;// ftp文件下载成功
    public static final int FTP_DOWN_FAIL = 0x9;// ftp文件下载失败

    public static final int FTP_DELETEFILE_SUCCESS = 0x10;// ftp文件删除成功
    public static final int FTP_DELETEFILE_FAIL = 0x11;// ftp文件删除失败

    public static final int FTP_LISTFILE_SUCCESS = 0x12;// ftp文件获取成功
    public static final int FTP_LISTFILE_FAIL = 0x13;// ftp文件获取失败

}
