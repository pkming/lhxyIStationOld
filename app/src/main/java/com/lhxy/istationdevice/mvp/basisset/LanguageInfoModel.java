package com.lhxy.istationdevice.mvp.basisset;

import com.lhxy.istationdevice.mvp.BaseModel;

/**
 * --
 * Created by 李凯 on 2018/8/19.
 */

public class LanguageInfoModel extends BaseModel {

    private String languageName;
    private String languageSummary;
    private String identification;
    private boolean isChecked; //每条item的状态

    public String getLanguageName() {
        return languageName;
    }

    public void setLanguageName(String languageName) {
        this.languageName = languageName;
    }

    public String getLanguageSummary() {
        return languageSummary;
    }

    public void setLanguageSummary(String languageSummary) {
        this.languageSummary = languageSummary;
    }

    public String getIdentification() {
        return identification;
    }

    public void setIdentification(String identification) {
        this.identification = identification;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }
}
