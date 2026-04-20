package com.lhxy.istationdevice.common.service.download;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.greendao.gen.DownLoadInfoModel;

import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.CountDownLatch;

/**
 * --实现下载功能的内部类，通过读取断点来设置向服务器请求的数据区间。
 * Created by 李凯 on 2018/11/6.
 */
public class DownLoadThread implements Runnable {

    private RandomAccessFile randomAccessFile = null;
    private CountDownLatch latch = null;
    private HttpURLConnection connection = null;
    private String url;
    private URL downUrl;
    private DownLoadInfoModel downLoadInfoModel;
    private String filePath;
    private InputStream is;
    private long compeleteSize;
    private String operationType;//1:下载公交,2:下载Apk

    public DownLoadThread(String filePath, String url,
                          CountDownLatch latch, DownLoadInfoModel downLoadInfoModel,String operationType) {
        this.compeleteSize = 0l;
        this.url = url;
        this.filePath = filePath;
        this.latch = latch;
        this.downLoadInfoModel = downLoadInfoModel;
        this.operationType=operationType;
    }

    @Override
    public void run() {
        try {
            String urlPath = URLEncoder.encode(url, "UTF-8").replaceAll("\\+", "%20");
            urlPath = urlPath.replaceAll("%3A", ":").replaceAll("%2F", "/");
            downUrl = new URL(urlPath);
            connection = (HttpURLConnection) downUrl.openConnection();
            connection.setConnectTimeout(5000 * 4);
            connection.setReadTimeout(20 * 1000);
            connection.setRequestMethod("GET");
            // 设置范围，格式为Range：bytes x-y;
            connection.setRequestProperty("Range", "bytes=" + (downLoadInfoModel.getStart_pos() + downLoadInfoModel.getCompelete_size()) + "-" + downLoadInfoModel.getEnd_pos());
            connection.connect();
            randomAccessFile = new RandomAccessFile(filePath, "rwd");
            randomAccessFile.seek(downLoadInfoModel.getStart_pos() + downLoadInfoModel.getCompelete_size());
            compeleteSize = downLoadInfoModel.getCompelete_size();
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_PARTIAL) {
                if(operationType.equals("1")){
                    AppApplication.downloadUrl=url;
                }
                is = connection.getInputStream();
                byte[] buffer = new byte[1024*20];
                int length = -1;
                while ((length = is.read(buffer)) != -1) {
                    randomAccessFile.write(buffer, 0, length);
                    compeleteSize += length;
                    downLoadInfoModel.setCompelete_size(compeleteSize);
                    DownLoadManage.getInstance().updataInfos(downLoadInfoModel);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (randomAccessFile != null) {
                try {
                    if (is != null) {
                        is.close();
                    }
                    randomAccessFile.close();
                    connection.disconnect();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
            latch.countDown();
        }


    }
}
