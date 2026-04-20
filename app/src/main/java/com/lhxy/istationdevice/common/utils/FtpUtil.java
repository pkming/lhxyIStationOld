package com.lhxy.istationdevice.common.utils;

import android.util.Log;


import com.lhxy.istationdevice.common.Constants;

import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPClientConfig;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPFileFilter;
import org.apache.commons.net.ftp.FTPReply;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;


public class FtpUtil {
    private final static String TAG = "FtpUtil";
    private final static boolean DEBUG = true;
    /**
     * 服务器名.
     */
    private String hostName;

    /**
     * 端口号
     */
    private int serverPort = 8090;

    /**
     * 用户名.
     */
    private String userName = "root";

    /**
     * 密码.
     */
    private String password = "xixunled";

    /**
     * FTP连接.
     */
    private FTPClient ftpClient;

    public boolean isFtpClose = false;

    public FtpUtil(String hostName) {
        this.hostName = hostName;
        ftpClient = new FTPClient();
    }

    public FtpUtil(String hostName, int serverPort, String userName, String password) {
        this.hostName = hostName;
        this.serverPort = serverPort;
        this.userName = userName;
        this.password = password;
        ftpClient = new FTPClient();
    }

    // -------------------------------------------------------文件上传方法------------------------------------------------

    /**
     * 上传单个文件.
     *
     * @param singleFile 本地文件
     * @param remotePath FTP目录
     * @param listener   监听器
     * @throws IOException
     */
    public void uploadSingleFile(File singleFile, String remotePath, FtpProgressListener listener) throws IOException {

        // 上传之前初始化
        this.uploadBeforeOperate(remotePath, listener);

        boolean flag;
        flag = uploadingSingle(singleFile, listener);
        if (flag) {
            listener.onFtpProgress(Constants.FTP_UPLOAD_SUCCESS, 0, 0, 0, singleFile);
        } else {
            listener.onFtpProgress(Constants.FTP_UPLOAD_FAIL, 0, 0, 0, singleFile);
        }

        // 上传完成之后关闭连接
        this.uploadAfterOperate(listener);
    }

    /**
     * 上传多个文件.
     *
     * @param fileList   本地文件List<File>
     * @param remotePath FTP目录
     * @param listener   监听器
     * @throws IOException
     */
    public void uploadMultiFile(LinkedList<File> fileList, String remotePath, FtpProgressListener listener) throws IOException {

        // 上传之前初始化
        this.uploadBeforeOperate(remotePath, listener);

        boolean flag;

        for (File singleFile : fileList) {
            flag = uploadingSingle(singleFile, listener);
            if (flag) {
                listener.onFtpProgress(Constants.FTP_UPLOAD_SUCCESS, 0, 0, 0, singleFile);
            } else {
                listener.onFtpProgress(Constants.FTP_UPLOAD_FAIL, 0, 0, 0, singleFile);
            }
        }

        // 上传完成之后关闭连接
        this.uploadAfterOperate(listener);
    }

    /**
     * 上传单个文件.
     *
     * @param localFile 本地文件
     * @return true上传成功, false上传失败
     * @throws IOException
     */
    private boolean uploadingSingle(File localFile, FtpProgressListener listener) throws IOException {
        boolean flag = true;
        /** 不带进度的方式 */
        // // 创建输入流
        // InputStream inputStream = new FileInputStream(localFile);
        // // 上传单个文件
        // flag = ftpClient.storeFile(localFile.getName(), inputStream);
        // // 关闭文件流
        // inputStream.close();

        // 带有进度的方式
        BufferedInputStream buffIn = new BufferedInputStream(new FileInputStream(localFile));
        ProgressInputStream progressInput = new ProgressInputStream(buffIn, listener, localFile);
        flag = ftpClient.storeFile(localFile.getName(), progressInput);
        buffIn.close();

        return flag;
    }

    /**
     * 上传文件之前初始化相关参数
     *
     * @param remotePath FTP目录
     * @param listener   监听器
     * @throws IOException
     */
    private void uploadBeforeOperate(String remotePath, FtpProgressListener listener) throws IOException {

        // 打开FTP服务
        try {
            this.openConnect();
            listener.onFtpProgress(Constants.FTP_CONNECT_SUCCESS, 0, 0, 0, null);
        } catch (IOException e1) {
            e1.printStackTrace();
            listener.onFtpProgress(Constants.FTP_CONNECT_FAIL, 0, 0, 0, null);
            return;
        }

        // 设置模式
        ftpClient.setFileTransferMode(org.apache.commons.net.ftp.FTP.STREAM_TRANSFER_MODE);
        // FTP下创建文件夹
        ftpClient.makeDirectory(remotePath);
        // 改变FTP目录
        ftpClient.changeWorkingDirectory(remotePath);
        // 上传单个文件

    }

    /**
     * 上传完成之后关闭连接
     *
     * @param listener
     * @throws IOException
     */
    private void uploadAfterOperate(FtpProgressListener listener) throws IOException {
        this.closeConnect();
        listener.onFtpProgress(Constants.FTP_DISCONNECT_SUCCESS, 0, 0, 0, null);
    }

    // -------------------------------------------------------文件下载方法------------------------------------------------

    /**
     * 下载单个文件，可实现断点下载.
     *
     * @param serverPath Ftp目录及文件路径
     * @param localPath  本地目录
     * @param fileSize   文件大小
     * @param compeleteSize   下载完成文件大小
     * @param listener   监听器
     * @throws IOException
     */
    public void downloadSingleFile(String serverPath, String localPath, long fileSize, long compeleteSize, FtpProgressListener listener) throws Exception {

        // 打开FTP服务
        try {
            this.openConnect();
            listener.onFtpProgress(Constants.FTP_CONNECT_SUCCESS, 0, 0, 0, null);
        } catch (IOException e1) {
            e1.printStackTrace();
            listener.onFtpProgress(Constants.FTP_CONNECT_FAIL, 0, 0, 0, null);
            return;
        }

        // 先判断服务器文件是否存在
        FTPFile[] files = null;
        try {
            files = ftpClient.listFiles(serverPath);
        } catch (Exception e1) {
            e1.printStackTrace();
            listener.onFtpProgress(Constants.FTP_CONNECT_FAIL, 0, 0, 0, null);
            return;
        }
        if (files.length == 0) {
            listener.onFtpProgress(Constants.FTP_FILE_NOTEXISTS, 0, 0, 0, null);
            return;
        }

        // 创建本地文件夹
        String localPathTmp = localPath.substring(0, localPath.lastIndexOf("/"));
        File mkFile = new File(localPathTmp);
        if (!mkFile.exists()) {
            mkFile.mkdirs();
        }

        // 接着判断下载的文件是否能断点下载
        long serverSize = files[0].getSize(); // 获取远程文件的长度
        File localFile = new File(localPath);
        long localSize = 0;
        if (localFile.exists()) {
            if (compeleteSize > 0) {
                if (serverSize != fileSize) {
                    listener.onFtpProgress(Constants.FTP_DOWN_INIT, 0, serverSize, 0, null);
                    localFile.delete();
                } else {
                    localSize = compeleteSize;
                }
            } else {
                if (fileSize == 0) {
                    listener.onFtpProgress(Constants.FTP_DOWN_INIT, 0, serverSize, 0, null);
                }
                localFile.delete();
            }
        } else {
            listener.onFtpProgress(Constants.FTP_DOWN_INIT, 0, serverSize, 0, null);
        }

        if (localSize < serverSize) {
            // 进度
            float step = serverSize / 100;
            float process = 0.0f;
            long currentSize = localSize;
            // 开始准备下载文件
            OutputStream out = new FileOutputStream(localFile, true);
            ftpClient.setRestartOffset(localSize);
            InputStream input = null;
            try {
                input = ftpClient.retrieveFileStream(serverPath);
            } catch (Exception e1) {
                e1.printStackTrace();
                listener.onFtpProgress(Constants.FTP_CONNECT_FAIL, 0, 0, 0, null);
                return;
            }
            byte[] b = new byte[1024 * 20];
            int length = 0;
            while (!isFtpClose && (length = input.read(b)) != -1) {
                out.write(b, 0, length);
                currentSize = currentSize + length;
                process = currentSize / step;
//                if (process % 5 == 0) { // 每隔%5的进度返回一次
                listener.onFtpProgress(Constants.FTP_DOWN_LOADING, Math.round(process), serverSize, currentSize, null);
//                }
            }
            out.flush();
            out.close();
            input.close();

            // 此方法是来确保流处理完毕，如果没有此方法，可能会造成现程序死掉
            if (ftpClient.completePendingCommand()) {
                listener.onFtpProgress(Constants.FTP_DOWN_SUCCESS, 0, 0, 0, new File(localPath));
            } else {
                listener.onFtpProgress(Constants.FTP_DOWN_FAIL, 0, 0, 0, null);
            }
        } else {
            listener.onFtpProgress(Constants.FTP_DOWN_SUCCESS, 0, 0, 0, new File(localPath));
        }

        // 下载完成之后关闭连接
        this.closeConnect();
        listener.onFtpProgress(Constants.FTP_DISCONNECT_SUCCESS, 0, 0, 0, null);

        return;
    }

    // -------------------------------------------------------文件删除方法------------------------------------------------

    /**
     * 删除Ftp下的文件.
     *
     * @param serverPath Ftp目录及文件路径
     * @param listener   监听器
     * @throws IOException
     */
    public void deleteSingleFile(String serverPath, FtpDeleteFileListener listener) throws Exception {

        // 打开FTP服务
        try {
            this.openConnect();
            listener.onFtpDelete(Constants.FTP_CONNECT_SUCCESS);
        } catch (IOException e1) {
            e1.printStackTrace();
            listener.onFtpDelete(Constants.FTP_CONNECT_FAIL);
            return;
        }

        // 先判断服务器文件是否存在
        FTPFile[] files = ftpClient.listFiles(serverPath);
        if (files.length == 0) {
            listener.onFtpDelete(Constants.FTP_FILE_NOTEXISTS);
            return;
        }

        // 进行删除操作
        boolean flag = true;
        flag = ftpClient.deleteFile(serverPath);
        if (flag) {
            listener.onFtpDelete(Constants.FTP_DELETEFILE_SUCCESS);
        } else {
            listener.onFtpDelete(Constants.FTP_DELETEFILE_FAIL);
        }

        // 删除完成之后关闭连接
        this.closeConnect();
        listener.onFtpDelete(Constants.FTP_DISCONNECT_SUCCESS);

        return;
    }

    // -------------------------------------------------------获取FTP服务器文件-----------------------------------------

    /**
     * @param serverPath 服务器路径
     * @param filter     过滤器
     * @param listener   监听器
     * @return 返回FTPFile
     * @throws Exception
     * @Description TODO 获取指定服务器指定目录下的文件
     */
    public List<FTPFile> listsFiles(String serverPath, FTPFileFilter filter, FtpListFileListener listener) throws Exception {
        List<FTPFile> ftpFileList = new ArrayList<FTPFile>();
        // 打开FTP服务
        try {
            this.openConnect();
            listener.onFtpListFile(Constants.FTP_CONNECT_SUCCESS, ftpFileList);
            if (DEBUG) {
                Log.d(TAG, "--FTP_CONNECT_SUCCESS--");
            }
        } catch (IOException e1) {
            e1.printStackTrace();
            listener.onFtpListFile(Constants.FTP_CONNECT_FAIL, ftpFileList);
            return null;
        }
        FTPFile[] ftpFiles = ftpClient.listFiles(serverPath, filter);
        if (0 == ftpFiles.length) {
            listener.onFtpListFile(Constants.FTP_LISTFILE_FAIL, ftpFileList);
        } else {
            if (DEBUG) {
                Log.d(TAG, "--FTP_LISTFILE_SUCCESS--");
                for (FTPFile ftpfile : ftpFiles) {
                    Log.d(TAG, "ftpfile = " + ftpfile.getName());
                }
            }
            for (FTPFile ftpfile : ftpFiles) {
                ftpFileList.add(ftpfile);
            }
            listener.onFtpListFile(Constants.FTP_LISTFILE_SUCCESS, ftpFileList);
        }
        // 关闭连接
        this.closeConnect();
        listener.onFtpListFile(Constants.FTP_DISCONNECT_SUCCESS, ftpFileList);
        return ftpFileList;
    }

    // -------------------------------------------------------打开关闭连接------------------------------------------------

    /**
     * 打开FTP服务.
     *
     * @throws IOException
     */
    public void openConnect() throws IOException {
        //设置超时时间
        ftpClient.setDataTimeout(20000);
        ftpClient.setDefaultTimeout(20000);
        ftpClient.setConnectTimeout(20000);
        //设置缓冲大小
        ftpClient.setBufferSize(1024 * 1024 * 20);
        // 中文转码
        ftpClient.setControlEncoding("UTF-8");
        int reply; // 服务器响应值
        // 连接至服务器
        ftpClient.connect(hostName, serverPort);
        // 获取响应值
        reply = ftpClient.getReplyCode();
        if (!FTPReply.isPositiveCompletion(reply)) {
            // 断开连接
            ftpClient.disconnect();
            throw new IOException("connect fail: " + reply);
        }
        // 登录到服务器
        ftpClient.login(userName, password);
        // 获取响应值
        reply = ftpClient.getReplyCode();
        if (!FTPReply.isPositiveCompletion(reply)) {
            // 断开连接
            ftpClient.disconnect();
            throw new IOException("connect fail: " + reply);
        } else {
            // 获取登录信息
            FTPClientConfig config = new FTPClientConfig(ftpClient.getSystemType().split(" ")[0]);
            config.setServerLanguageCode("zh");
            ftpClient.configure(config);
            // 使用被动模式设为默认
            ftpClient.enterLocalPassiveMode();
            // 二进制文件支持
            ftpClient.setFileType(org.apache.commons.net.ftp.FTP.BINARY_FILE_TYPE);
        }
    }

    /**
     * 关闭FTP服务.
     *
     * @throws IOException
     */
    public void closeConnect() throws IOException {
        if (ftpClient != null) {
            // 退出FTP
            ftpClient.logout();
            // 断开连接
            ftpClient.disconnect();
        }
    }

    // ---------------------------------------------------上传下载进度、删除、获取文件监听---------------------------------------------

    /*
     * 进度监听器
     */
    public interface FtpProgressListener {
        /**
         * @param currentStatus 当前FTP状态
         * @param process       当前进度
         * @param fileSize      文件大小
         * @param compeleteSize 下载了多少
         * @param targetFile    目标文件
         * @Description TODO FTP 文件长传下载进度触发
         */
        public void onFtpProgress(int currentStatus, long process, long fileSize, long compeleteSize, File targetFile);
    }

    /*
     * 文件删除监听
     */
    public interface FtpDeleteFileListener {
        /**
         * @param currentStatus 当前FTP状态
         * @Description TODO 删除FTP文件
         */
        public void onFtpDelete(int currentStatus);
    }

    /*
     * 获取文件监听
     */
    public interface FtpListFileListener {
        /**
         * @param currentStatus 当前FTP状态
         * @param ftpFileList   获取的List<FTPFile>
         * @Description TODO 列出FTP文件
         */
        public void onFtpListFile(int currentStatus, List<FTPFile> ftpFileList);
    }

}
