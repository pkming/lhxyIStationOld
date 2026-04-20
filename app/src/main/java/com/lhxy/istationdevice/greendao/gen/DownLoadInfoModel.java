package com.lhxy.istationdevice.greendao.gen;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

/**
 * --
 * Created by 李凯 on 2018/11/5.
 */
@Entity
public class DownLoadInfoModel {

    @Id
    private Long _id;
    private int thread_id;
    private Long start_pos;
    private Long end_pos;
    private Long compelete_size;
    private String url;
    private String file_createtime;//时间戳
    @Generated(hash = 956058785)
    public DownLoadInfoModel(Long _id, int thread_id, Long start_pos, Long end_pos,
            Long compelete_size, String url, String file_createtime) {
        this._id = _id;
        this.thread_id = thread_id;
        this.start_pos = start_pos;
        this.end_pos = end_pos;
        this.compelete_size = compelete_size;
        this.url = url;
        this.file_createtime = file_createtime;
    }
    @Generated(hash = 990446259)
    public DownLoadInfoModel() {
    }
    public Long get_id() {
        return this._id;
    }
    public void set_id(Long _id) {
        this._id = _id;
    }
    public int getThread_id() {
        return this.thread_id;
    }
    public void setThread_id(int thread_id) {
        this.thread_id = thread_id;
    }
    public Long getStart_pos() {
        return this.start_pos;
    }
    public void setStart_pos(Long start_pos) {
        this.start_pos = start_pos;
    }
    public Long getEnd_pos() {
        return this.end_pos;
    }
    public void setEnd_pos(Long end_pos) {
        this.end_pos = end_pos;
    }
    public Long getCompelete_size() {
        return this.compelete_size;
    }
    public void setCompelete_size(Long compelete_size) {
        this.compelete_size = compelete_size;
    }
    public String getUrl() {
        return this.url;
    }
    public void setUrl(String url) {
        this.url = url;
    }
    public String getFile_createtime() {
        return this.file_createtime;
    }
    public void setFile_createtime(String file_createtime) {
        this.file_createtime = file_createtime;
    }


}
