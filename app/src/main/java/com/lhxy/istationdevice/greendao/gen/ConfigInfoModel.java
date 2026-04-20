package com.lhxy.istationdevice.greendao.gen;

import com.lhxy.istationdevice.mvp.BaseModel;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

/**
 * 配置信息
 * Created by 李凯 on 2018/8/16.
 */

@Entity
public class ConfigInfoModel extends BaseModel{

    @Id
    private Long _id;
    private String configItem;//配置项
    private String configValue;//配置值
    private String configExplain;//配置说明
    private String filePath;//文件路径

    @Generated(hash = 275799621)
    public ConfigInfoModel(Long _id, String configItem, String configValue,
            String configExplain, String filePath) {
        this._id = _id;
        this.configItem = configItem;
        this.configValue = configValue;
        this.configExplain = configExplain;
        this.filePath = filePath;
    }
    @Generated(hash = 1250498586)
    public ConfigInfoModel() {
    }
    public Long get_id() {
        return this._id;
    }
    public void set_id(Long _id) {
        this._id = _id;
    }
    public String getConfigItem() {
        return this.configItem;
    }
    public void setConfigItem(String configItem) {
        this.configItem = configItem;
    }
    public String getConfigValue() {
        return this.configValue;
    }
    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }
    public String getConfigExplain() {
        return this.configExplain;
    }
    public void setConfigExplain(String configExplain) {
        this.configExplain = configExplain;
    }
    public String getFilePath() {
        return this.filePath;
    }
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

}
