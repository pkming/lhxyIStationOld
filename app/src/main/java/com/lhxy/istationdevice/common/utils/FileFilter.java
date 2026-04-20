package com.lhxy.istationdevice.common.utils;

import java.io.File;
import java.io.FilenameFilter;

/**
 * --
 * Created by 李凯 on 2018/8/12.
 */

public class FileFilter implements FilenameFilter {
    String filterString;

    public FileFilter(String fString) {
        this.filterString = fString;
    }

    public boolean accept(File dir, String name) {
        return name.endsWith(filterString);
    }
}
