package com.lhxy.istationdevice.common.utils.log;

import android.util.Log;

/**
 * 日志级别
 */
public enum Level {

    VERBOSE(Log.VERBOSE),

    DEBUG(Log.DEBUG),

    INFO(Log.INFO),

    WARN(Log.WARN),

    ERROR(Log.ERROR),

    ASSERT(Log.ASSERT),

    CLOSE(Log.ASSERT + 1);

    int value;

    Level(int value) {
        this.value = value;
    }
}
