package com.lhxy.istationdevice.mvp;


import com.lhxy.istationdevice.common.utils.JavaUtils;

import java.io.Serializable;

/**
 * --
 * Created by 李凯 on 2017/11/20.
 */

public class BaseModel implements Serializable {

    private static final long serialVersionUID = 1L;

    @Override
    public String toString() {
        return JavaUtils.toString(this);
    }
}
