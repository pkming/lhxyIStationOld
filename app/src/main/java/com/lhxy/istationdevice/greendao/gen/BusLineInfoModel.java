package com.lhxy.istationdevice.greendao.gen;

import com.lhxy.istationdevice.mvp.BaseModel;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Generated;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Transient;

/**
 * 线路信息
 * Created by 李凯 on 2018/8/16.
 */

@Entity
public class BusLineInfoModel extends BaseModel {

    @Id
    private Long _id;
    private int lineNo;//编号
    private String lineName;//线路号
    private boolean iSelect;//是否选中线路
    private int attribute;//属性 1:对开 2:环线 3:防反
    private String filePath;//文件路径
    private String fileFormat;//导入文件格式csv xls

    private String lineNumber;//线路编号

    @Transient
    private String strSelect;//是否选中线路 中间介

    @Generated(hash = 151208806)
    public BusLineInfoModel(Long _id, int lineNo, String lineName, boolean iSelect,
            int attribute, String filePath, String fileFormat, String lineNumber) {
        this._id = _id;
        this.lineNo = lineNo;
        this.lineName = lineName;
        this.iSelect = iSelect;
        this.attribute = attribute;
        this.filePath = filePath;
        this.fileFormat = fileFormat;
        this.lineNumber = lineNumber;
    }

    @Generated(hash = 259489050)
    public BusLineInfoModel() {
    }

    public Long get_id() {
        return this._id;
    }

    public void set_id(Long _id) {
        this._id = _id;
    }

    public int getLineNo() {
        return this.lineNo;
    }

    public void setLineNo(int lineNo) {
        this.lineNo = lineNo;
    }

    public String getLineName() {
        return this.lineName;
    }

    public void setLineName(String lineName) {
        this.lineName = lineName;
    }

    public boolean getISelect() {
        return this.iSelect;
    }

    public void setISelect(boolean iSelect) {
        this.iSelect = iSelect;
    }

    public int getAttribute() {
        return this.attribute;
    }

    public void setAttribute(int attribute) {
        this.attribute = attribute;
    }

    public String getFilePath() {
        return this.filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileFormat() {
        return this.fileFormat;
    }

    public void setFileFormat(String fileFormat) {
        this.fileFormat = fileFormat;
    }

    public String getLineNumber() {
        return this.lineNumber;
    }

    public void setLineNumber(String lineNumber) {
        this.lineNumber = lineNumber;
    }

    public boolean isiSelect() {
        return iSelect;
    }

    public void setiSelect(boolean iSelect) {
        this.iSelect = iSelect;
    }

    public String getStrSelect() {
        return strSelect;
    }

    public void setStrSelect(String strSelect) {
        this.strSelect = strSelect;
    }
}
