package com.lhxy.istationdevice.greendao.gen;

import com.lhxy.istationdevice.mvp.BaseModel;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

/**
 * 下载公交资源文件信息
 * Created by 李凯 on 2018/8/16.
 */

@Entity
public class BusMediaModel extends BaseModel{

    @Id
    private Long _id;
    private String downloadUrls;
    private int downloadState;// 下载状态，0未下载，1已下载
    private int fileResult;//解析文件状态 0 正常 1 异常
    private int dataState;//数据状态 0 新数据  1 旧数据
    private int programId;
    private int contentType;
    @Generated(hash = 90571926)
    public BusMediaModel(Long _id, String downloadUrls, int downloadState,
            int fileResult, int dataState, int programId, int contentType) {
        this._id = _id;
        this.downloadUrls = downloadUrls;
        this.downloadState = downloadState;
        this.fileResult = fileResult;
        this.dataState = dataState;
        this.programId = programId;
        this.contentType = contentType;
    }
    @Generated(hash = 435660144)
    public BusMediaModel() {
    }
    public Long get_id() {
        return this._id;
    }
    public void set_id(Long _id) {
        this._id = _id;
    }
    public String getDownloadUrls() {
        return this.downloadUrls;
    }
    public void setDownloadUrls(String downloadUrls) {
        this.downloadUrls = downloadUrls;
    }
    public int getDownloadState() {
        return this.downloadState;
    }
    public void setDownloadState(int downloadState) {
        this.downloadState = downloadState;
    }
    public int getProgramId() {
        return this.programId;
    }
    public void setProgramId(int programId) {
        this.programId = programId;
    }
    public int getContentType() {
        return this.contentType;
    }
    public void setContentType(int contentType) {
        this.contentType = contentType;
    }
    public int getFileResult() {
        return this.fileResult;
    }
    public void setFileResult(int fileResult) {
        this.fileResult = fileResult;
    }
    public int getDataState() {
        return this.dataState;
    }
    public void setDataState(int dataState) {
        this.dataState = dataState;
    }

}
