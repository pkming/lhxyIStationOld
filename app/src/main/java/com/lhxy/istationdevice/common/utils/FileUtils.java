package com.lhxy.istationdevice.common.utils;

import android.content.Context;

import com.lhxy.istationdevice.common.Constants;
import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModel;
import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;
import com.lhxy.istationdevice.greendao.gen.BusLineModelDao;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModel;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModelDao;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FileUtils {

    /**
     * 将fromPath文件copy到sd卡
     *
     * @param fromPath copy文件的路径
     * @param toPath   copy目的地路径
     * @throws IOException
     */
    public static boolean copySDToSD(String fromPath, String toPath) {
        InputStream myInput = null;
        OutputStream myOutput = null;
        try {
            int index = toPath.lastIndexOf("/");
            String dir = toPath.substring(0, index);

            // 创建除文件的路径
            File fileDir = new File(dir);
            if (!fileDir.exists()) {
                fileDir.mkdirs();
            }

            // 再创建路径下的文件
            File file = null;
            try {
                file = new File(toPath);
                if (!file.exists()) {
                    file.createNewFile();
                } else {
                    File fromFile = new File(fromPath);
                    File toFile = new File(toPath);
                    int fromFileSize = 0;
                    int toFileSize = 0;
                    try {
                        fromFileSize = (int) getFileSizes(fromFile);
                        toFileSize = (int) getFileSizes(toFile);
                        if (fromFileSize == toFileSize) {
                            return true;
                        } else {
                            // FileUtils.DeleteFolder(toPath);
                            file.createNewFile();
                        }
                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }

                }

            } catch (IOException e) {
                e.printStackTrace();
            }

            myOutput = new FileOutputStream(toPath);

            myInput = new FileInputStream(fromPath);
            byte[] buffer = new byte[1024];

            int c = 0;
            while ((c = myInput.read(buffer)) > 0) {
                myOutput.write(buffer, 0, c);
            }

            return true;
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            try {
                if (myOutput != null) {
                    myOutput.flush();
                }

                if (myInput != null) {
                    myInput.close();
                }

                if (myOutput != null) {
                    myOutput.close();
                }

            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

        }
        return false;
    }

    /**
     * 取得文件大小
     *
     * @param f 本地文件
     * @return
     * @throws Exception
     */
    public static long getFileSizes(File f) throws Exception {
        long s = 0;
        if (f.exists()) {
            FileInputStream fis = null;
            fis = new FileInputStream(f);
            s = fis.available();
            fis.close();
        } else {
            f.createNewFile();
        }
        return s;
    }

    // 删除指定文件夹下所有文件
    // param path 文件夹完整绝对路径
    public static boolean delAllFile(String path) {
        boolean flag = false;
        File file = new File(path);
        if (!file.exists()) {
            return false;
        }
        if (!file.isDirectory()) {
            return false;
        }
        String[] tempList = file.list();
        File temp = null;
        for (int i = 0; i < tempList.length; i++) {
            if (path.endsWith(File.separator)) {
                temp = new File(path + tempList[i]);
            } else {
                temp = new File(path + File.separator + tempList[i]);
            }
            if (temp.isFile()) {
                temp.delete();
            }
            if (temp.isDirectory()) {
                delAllFile(path + "/" + tempList[i]);// 先删除文件夹里面的文件
                delFolder(path + "/" + tempList[i]);// 再删除空文件夹
                flag = true;
            }
        }
        return flag;
    }


    // 删除文件夹
    // param folderPath 文件夹完整绝对路径

    public static void delFolder(String folderPath) {
        try {
            delAllFile(folderPath); // 删除完里面所有内容
            String filePath = folderPath;
            filePath = filePath.toString();
            File myFilePath = new File(filePath);
            myFilePath.delete(); // 删除空文件夹
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 对Excel文件进行数据读取 后缀xls
     *
     * @param file       需要读取的Excel文件
     * @param ignoreRows 从第几行开始读取
     */
    public static String[][] getXLSData(File file, int ignoreRows)
            throws FileNotFoundException, IOException {
        List<String[]> result = new ArrayList<String[]>();
        int rowSize = 0;
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(file));

        // 打开HSSFWorkbook
        POIFSFileSystem fs = new POIFSFileSystem(in);
        HSSFWorkbook wb = new HSSFWorkbook(fs);
        HSSFCell cell = null;

        for (int sheetIndex = 0; sheetIndex < wb.getNumberOfSheets(); sheetIndex++) {
            HSSFSheet st = wb.getSheetAt(sheetIndex);
            // 第一行为标题，不取
            for (int rowIndex = ignoreRows; rowIndex <= st.getLastRowNum(); rowIndex++) {
                HSSFRow row = st.getRow(rowIndex);
                if (row == null) {
                    continue;
                }

                int tempRowSize = row.getLastCellNum() + 1;
                if (tempRowSize > rowSize) {
                    rowSize = tempRowSize;
                }

                String[] values = new String[rowSize];
                Arrays.fill(values, "");
                boolean hasValue = false;
                for (short columnIndex = 0; columnIndex <= row.getLastCellNum(); columnIndex++) {
                    String value = "";
                    cell = row.getCell(columnIndex);
                    if (cell != null) {

                        // 注意：一定要设成这个，否则可能会出现乱码
                        cell.setEncoding(HSSFCell.ENCODING_UTF_16);
                        switch (cell.getCellType()) {
                            case HSSFCell.CELL_TYPE_STRING:
                                value = cell.getStringCellValue();
                                break;
                            case HSSFCell.CELL_TYPE_NUMERIC:
                                if (HSSFDateUtil.isCellDateFormatted(cell)) {
                                    Date date = cell.getDateCellValue();
                                    if (date != null) {
                                        value = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date);
                                    } else {
                                        value = "";
                                    }
                                } else {
                                    value = new DecimalFormat("0").format(cell.getNumericCellValue());
                                }
                                break;
                            case HSSFCell.CELL_TYPE_FORMULA:
                                // 导入时如果为公式生成的数据则无值
                                if (!cell.getStringCellValue().equals("")) {
                                    value = cell.getStringCellValue();
                                } else {
                                    value = cell.getNumericCellValue() + "";
                                }
                                break;
                            case HSSFCell.CELL_TYPE_BLANK:
                                break;
                            case HSSFCell.CELL_TYPE_ERROR:
                                value = "";
                                break;
                            case HSSFCell.CELL_TYPE_BOOLEAN:
                                value = (cell.getBooleanCellValue() == true ? "Y" : "N");
                                break;
                            default:
                                value = "";
                        }
                    }

                    if (columnIndex == 0 && value.trim().equals("")) {
                        break;
                    }

                    values[columnIndex] = rightTrim(value);
                    hasValue = true;
                }

                if (hasValue) {
                    result.add(values);
                    values = null;
                }
            }
        }

        cell = null;
        wb = null;
        fs = null;
        in.close();

        String[][] returnArray = new String[result.size()][rowSize];
        for (int i = 0; i < returnArray.length; i++) {
            returnArray[i] = (String[]) result.get(i);
        }
        result = null;
        return returnArray;

    }

    /**
     * 创建新excel.xls
     *
     * @param fileDir   excel的路径
     * @param sheetName 要创建的表格索引
     * @param titleRow  excel的第一行即表格头
     */
    public static void createXLSExcel(String fileDir, String sheetName, String titleRow[]) {
        //创建workbook
        HSSFWorkbook workbook = new HSSFWorkbook();
        //添加Worksheet（不添加sheet时生成的xls文件打开时会报错)
        HSSFSheet worksheet = workbook.createSheet(sheetName);
        //新建文件
        FileOutputStream out = null;
        try {
            //添加表头
            HSSFRow row = worksheet.createRow(0);    //创建第一行
            for (short i = 0; i < titleRow.length; i++) {
                HSSFCell cell = row.createCell(i);
                cell.setEncoding(HSSFCell.ENCODING_UTF_16);
                cell.setCellValue(new String(titleRow[i].getBytes("utf-8"), "utf-8"));
            }
            out = new FileOutputStream(fileDir);
            workbook.write(out);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (out != null)
                    out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 往excel.xls中写入(已存在的数据无法写入).
     *
     * @param fileDir   文件路径
     * @param sheetName 表格索引
     * @param mapList
     * @throws Exception
     */
    public static void writeToXLSExcel(String fileDir, String sheetName, List<Map> mapList) {
        //创建workbook
        File file = new File(fileDir);
        FileOutputStream out = null;
        FileInputStream input = null;
        try {
            input = new FileInputStream(file);
            HSSFWorkbook workbook = new HSSFWorkbook(input);
            //流
            HSSFSheet sheet = workbook.getSheet(sheetName);
            // 获取表格的总行数
            // int rowCount = sheet.getLastRowNum() + 1; // 需要加一
            // 获取表头的列数
            int columnCount = sheet.getRow(0).getLastCellNum() + 1;
            // 获得表头行对象
            HSSFRow titleRow = sheet.getRow(0);
            if (titleRow != null) {
                for (int rowId = 0; rowId < mapList.size(); rowId++) {
                    Map map = mapList.get(rowId);
                    HSSFRow newRow = sheet.createRow(rowId + 1);
                    for (short columnIndex = 0; columnIndex < columnCount; columnIndex++) {//遍历表头
                        HSSFCell cell = newRow.createCell(columnIndex);
                        cell.setEncoding(HSSFCell.ENCODING_UTF_16);
                        String column = titleRow.getCell(columnIndex).getStringCellValue();
                        if (column.equals("站台编号")) {
                            cell.setCellValue((map.get(column) == null ? 0 : Integer.valueOf(map.get(column).toString())));
                        } else if (column.equals("限速")) {
                            cell.setCellValue((map.get(column) == null ? 0 : Integer.valueOf(map.get(column).toString())));
                        } else if (column.equals("站前里程")) {
                            cell.setCellValue((map.get(column) == null ? 0 : Integer.valueOf(map.get(column).toString())));
                        } else if (column.equals("编号")) {
                            cell.setCellValue((map.get(column) == null ? 0 : Integer.valueOf(map.get(column).toString())));
                        } else if (column.equals("属性(1:对开 2:环线 3:防反)")) {
                            cell.setCellValue((map.get(column) == null ? 0 : Integer.valueOf(map.get(column).toString())));
                        } else {
                            cell.setCellValue(new String((map.get(column) == null ? "" : map.get(column).toString()).getBytes("utf-8"), "utf-8"));
                        }

                    }

                }
            }
            out = new FileOutputStream(fileDir);
            workbook.write(out);
            titleRow = null;
            sheet = null;
            workbook = null;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                mapList = null;
                if (out != null) {
                    out.close();
                }

                if (input != null) {
                    input.close();
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 去掉字符串右边的空格
     *
     * @param str 要处理的字符串
     * @return 处理后的字符串
     */

    public static String rightTrim(String str) {
        if (str == null) {
            return "";
        }

        int length = str.length();
        for (int i = length - 1; i >= 0; i--) {
            if (str.charAt(i) != 0x20) {
                break;
            }
            length--;
        }
        return str.substring(0, length);

    }

    /**
     * 根据文件路径删除文件
     *
     * @param filePath
     */
    public static boolean deleteByPath(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            if (file.isFile())
                return file.delete();
        }
        return false;
    }

    /**
     * 将arrets文件copy到sd卡
     *
     * @param context
     * @param strOutFileName copy目的地路径
     * @param arretsPath     arrets文件的路径
     * @throws IOException
     */
    public static void copyArretsFileToSD(Context context, String[] arretsPath, String strOutFileName) {
        InputStream myInput = null;
        OutputStream myOutput = null;
        if (!new File(strOutFileName).exists()) {
            new File(strOutFileName).mkdirs();
        }

        try {
            for (String path : arretsPath) {
                myInput = context.getClass().getClassLoader().getResourceAsStream("assets/" + path);

                if (-1 != path.lastIndexOf("/")) {
                    path = path.substring(path.lastIndexOf("/") + 1);
                }

                myOutput = new FileOutputStream(new File(strOutFileName + "/" + path));
                int len = 0;
                byte[] buffer = new byte[1024];
                while ((len = myInput.read(buffer)) != -1) {
                    myOutput.write(buffer, 0, len);
                    myOutput.flush();
                }
                myInput.close();
                myOutput.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    // 读取公交站点xls文件数据
    public static void readBusLineXls(String filePath, int direction, String bugLine, String busFilePath, StringBuffer sbReadBusLine) {
        BusLineModelDao busLineModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineModelDao();
//        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.BusLineName.eq(bugLine), BusLineModelDao.Properties.Direction.eq(direction)).orderAsc(BusLineModelDao.Properties.BusNo).list();
        if (sbReadBusLine.toString().trim().equals("")) {
            busLineModelDao.deleteAll();
            sbReadBusLine.append("deleteAll");
        }
        try {
            String[][] strData = getXLSData(new File(filePath), 1);
            if (strData != null) {
                for (int i = 0; i < strData.length; i++) {
                    BusLineModel busLineModel = new BusLineModel();
                    if (strData[i] != null && strData[i].length > 0) {
                        for (int j = 0; j < strData[i].length; j++) {
                            switch (j) {
                                case 0:
                                    busLineModel.setBusNo(Integer.parseInt(strData[i][j].trim()));
                                    break;
                                case 1:
                                    busLineModel.setBusSound(strData[i][j].trim());
                                    break;
                                case 2:
                                    busLineModel.setBusName(strData[i][j].trim());
                                    break;
                                case 3:
                                    busLineModel.setLongitude(strData[i][j].trim());
                                    break;
                                case 4:
                                    busLineModel.setLatitude(strData[i][j].trim());
                                    break;
                                case 5:
                                    busLineModel.setAngle(strData[i][j].trim());
                                    break;
                                case 6:
                                    busLineModel.setAltitude(strData[i][j].trim());
                                    break;
                                case 7:
                                    busLineModel.setStationAdvert(strData[i][j].trim());
                                    break;
                                case 8:
                                    busLineModel.setDepartureAdvert(strData[i][j].trim());
                                    break;
                                case 9:
                                    busLineModel.setStationPrompt(strData[i][j].trim());
                                    break;
                                case 10:
                                    busLineModel.setDeparturePrompt(strData[i][j].trim());
                                    break;
                                case 11:
                                    busLineModel.setStationExpansion(strData[i][j].trim());
                                    break;
                                case 12:
                                    busLineModel.setDepartureExpansion(strData[i][j].trim());
                                    break;
                                case 13:
                                    busLineModel.setSpeedLimit(strData[i][j].trim());
                                    break;
                                case 14:
                                    busLineModel.setMileage(strData[i][j].trim());
                                    break;
                                case 15:
                                    busLineModel.setiMajorStation(strData[i][j].trim());
                                    break;
                                case 16:
                                    busLineModel.setVoiceNot(strData[i][j].trim());
                                    break;
                            }
                        }

                        if (direction == 1) {
                            busLineModel.setDirectionName(bugLine + "S");
                        } else {
                            busLineModel.setDirectionName(bugLine + "X");
                        }
                        busLineModel.setDirection(direction);
                        busLineModel.setBusLineName(bugLine);
                        busLineModel.setBusFilePath(busFilePath);
                        busLineModelDao.insert(busLineModel);
                        busLineModel = null;
                    }
                }
            }
            strData = null;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        busLineModelDao = null;
    }


    // 读取公交信息xls文件数据
    public static void readLineInfoXls(String filePath, String busFilePath, String fileFormat) {
        LogUtils.d(FileUtils.class, "readLineInfoCsv Start filePath:" + filePath + ",busFilePath" + busFilePath);
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
//        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.BusLineName.eq(bugLine), BusLineModelDao.Properties.Direction.eq(direction)).orderAsc(BusLineModelDao.Properties.BusNo).list();
//        busLineModelDao.deleteInTx(lineModels);
        busLineInfoModelDao.deleteAll();

        try {
            String[][] strData = getXLSData(new File(filePath), 1);
            if (strData != null) {
                for (int i = 0; i < strData.length; i++) {
                    BusLineInfoModel busLineInfoModel = new BusLineInfoModel();
                    if (strData[i] != null && strData[i].length > 0) {
                        for (int j = 0; j < strData[i].length; j++) {
                            switch (j) {
                                case 0:
                                    busLineInfoModel.setLineNo(Integer.parseInt(strData[i][j].trim()));
                                    break;
                                case 1:
                                    busLineInfoModel.setLineName(strData[i][j].trim());
                                    break;
                                case 2:
                                    if (!strData[i][j].trim().equals("")) {
                                        busLineInfoModel.setStrSelect(strData[i][j].trim());
                                    } else {
                                        busLineInfoModel.setStrSelect("");
                                    }
                                    break;
                                case 3:
                                    if (!strData[i][j].trim().equals("")) {
                                        busLineInfoModel.setAttribute(Integer.parseInt(strData[i][j].trim()));
                                    } else {
                                        busLineInfoModel.setAttribute(0);
                                    }
                                    break;
                                case 4:
                                    busLineInfoModel.setLineNumber(strData[i][j].trim());
                                    break;
                            }
                        }

                        busLineInfoModel.setFilePath(busFilePath);
                        busLineInfoModel.setFileFormat(fileFormat);

//                        BusLineInfoModel busLineInfoModel1 = busLineInfoModelDao.queryBuilder().where(BusLineInfoModelDao.Properties.LineName.eq(busLineInfoModel.getLineName())).unique();
//                        if (busLineInfoModel1 != null) {
//                            if (!busLineInfoModel.getStrSelect().equals("")) {
//                                if ("是".equals(busLineInfoModel.getStrSelect())) {
//                                    busLineInfoModel1.setISelect(true);
//                                } else {
//                                    busLineInfoModel1.setISelect(false);
//                                }
//                            }
//
//                            if (busLineInfoModel.getAttribute() > 0) {
//                                busLineInfoModel1.setAttribute(busLineInfoModel.getAttribute());
//                            }
//
//                            busLineInfoModel1.setLineNo(busLineInfoModel.getLineNo());
//                            busLineInfoModel1.setFilePath(busLineInfoModel.getFilePath());
//                            busLineInfoModelDao.update(busLineInfoModel1);
//                        } else {
                        if ("是".equals(busLineInfoModel.getStrSelect())) {
                            busLineInfoModel.setISelect(true);
                        } else {
                            busLineInfoModel.setISelect(false);
                        }

                        if (busLineInfoModel.getAttribute() == 0) {
                            busLineInfoModel.setAttribute(1);
                        }
                        busLineInfoModelDao.insert(busLineInfoModel);
//                        }
                        busLineInfoModel = null;
                    }
                }
            }
            strData = null;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        busLineInfoModelDao = null;
    }

    // 读取配置信息xls文件数据
    public static void readConfigInfoXls(String filePath, String busFilePath) {
        LogUtils.d(FileUtils.class, "readConfigInfoCsv Start filePath:" + filePath + ",busFilePath" + busFilePath);
        ConfigInfoModelDao configInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getConfigInfoModelDao();
//        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.BusLineName.eq(bugLine), BusLineModelDao.Properties.Direction.eq(direction)).orderAsc(BusLineModelDao.Properties.BusNo).list();
//        busLineModelDao.deleteInTx(lineModels);
//        configInfoModelDao.deleteAll();


        try {
            String[][] strData = getXLSData(new File(filePath), 1);
            if (strData != null) {
                for (int i = 0; i < strData.length; i++) {
                    ConfigInfoModel configInfoModel = new ConfigInfoModel();
                    if (strData[i] != null && strData[i].length > 0) {
                        for (int j = 0; j < strData[i].length; j++) {
                            switch (j) {
                                case 0:
                                    configInfoModel.setConfigItem(strData[i][j].trim());
                                    break;
                                case 1:
                                    configInfoModel.setConfigValue(strData[i][j].trim());
                                    break;
                                case 2:
                                    configInfoModel.setConfigExplain(strData[i][j]);
                                    break;
                            }
                        }
                        configInfoModel.setFilePath(busFilePath);

                        ConfigInfoModel configInfoModel1 = configInfoModelDao.queryBuilder().where(ConfigInfoModelDao.Properties.ConfigItem.eq(configInfoModel.getConfigItem())).unique();
                        if (configInfoModel1 != null) {
                            if (configInfoModel.getConfigValue() != null && !configInfoModel.getConfigValue().trim().equals("")) {
                                configInfoModel1.setConfigValue(configInfoModel.getConfigValue());
                            }
                            configInfoModel1.setConfigExplain(configInfoModel.getConfigExplain());
                            configInfoModel1.setFilePath(configInfoModel.getFilePath());
                            configInfoModelDao.update(configInfoModel1);
                        } else {
                            if (configInfoModel.getConfigValue() == null || configInfoModel.getConfigValue().trim().equals("")) {
                                if (configInfoModel.getConfigItem() != null && !configInfoModel.getConfigItem().trim().equals("")) {
                                    if (configInfoModel.getConfigItem().trim().equals("NetDispatchID")) {
                                        configInfoModel.setConfigValue("1");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetDispatchIP")) {
                                        configInfoModel.setConfigValue("211.154.159.34");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetDispatchPort")) {
                                        configInfoModel.setConfigValue("7000");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetDdispatchHeartbeatInterval")) {
                                        configInfoModel.setConfigValue("10");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetDispatchInfoInterval")) {
                                        configInfoModel.setConfigValue("5");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertID")) {
                                        configInfoModel.setConfigValue("lhxy01");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertIP")) {
                                        configInfoModel.setConfigValue("39.104.66.194");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertPort")) {
                                        configInfoModel.setConfigValue("8081");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertInterfaceInterval")) {
                                        configInfoModel.setConfigValue("10");
                                    } else if (configInfoModel.getConfigItem().trim().equals("IfNetAdvert")) {
                                        configInfoModel.setConfigValue("否");
                                    } else if (configInfoModel.getConfigItem().trim().equals("IfSound")) {
                                        configInfoModel.setConfigValue("是");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertUser")) {
                                        configInfoModel.setConfigValue("admin");
                                    } else if (configInfoModel.getConfigItem().trim().equals("IfEnglish")) {
                                        configInfoModel.setConfigValue("否");
                                    } else if (configInfoModel.getConfigItem().trim().equals("IfDialect")) {
                                        configInfoModel.setConfigValue("否");
                                    } else if (configInfoModel.getConfigItem().trim().equals("IfIntegralPoint")) {
                                        configInfoModel.setConfigValue("否");
                                    } else if (configInfoModel.getConfigItem().trim().equals("IfSpeed")) {
                                        configInfoModel.setConfigValue("否");
                                    } else if (configInfoModel.getConfigItem().trim().equals("IfAngle")) {
                                        configInfoModel.setConfigValue("否");
                                    } else if (configInfoModel.getConfigItem().trim().equals("InnerVolume")) {
                                        configInfoModel.setConfigValue("7");
                                    } else if (configInfoModel.getConfigItem().trim().equals("ExternalVolume")) {
                                        configInfoModel.setConfigValue("7");
                                    } else if (configInfoModel.getConfigItem().trim().equals("NetDispatchProtocol")) {
                                        configInfoModel.setConfigValue("无");
                                    } else if (configInfoModel.getConfigItem().trim().equals("RS232-1Protocol")) {
                                        configInfoModel.setConfigValue("无");
                                    } else if (configInfoModel.getConfigItem().trim().equals("RS232-2Protocol")) {
                                        configInfoModel.setConfigValue("无");
                                    } else if (configInfoModel.getConfigItem().trim().equals("RS485Protocol")) {
                                        configInfoModel.setConfigValue("无");
                                    } else if (configInfoModel.getConfigItem().trim().equals("RS232-1Baud")) {
                                        configInfoModel.setConfigValue("9600");
                                    } else if (configInfoModel.getConfigItem().trim().equals("RS232-2Baud")) {
                                        configInfoModel.setConfigValue("9600");
                                    } else if (configInfoModel.getConfigItem().trim().equals("RS485Baud")) {
                                        configInfoModel.setConfigValue("9600");
                                    } else if (configInfoModel.getConfigItem().trim().equals("IfTTSReportStation")) {
                                        configInfoModel.setConfigValue("否");
                                    } else if (configInfoModel.getConfigItem().trim().equals("TTSInnerVolume")) {
                                        configInfoModel.setConfigValue("7");
                                    } else if (configInfoModel.getConfigItem().trim().equals("TTSExternalVolume")) {
                                        configInfoModel.setConfigValue("7");
                                    } else if (configInfoModel.getConfigItem().trim().equals("ShoutingVolume")) {
                                        configInfoModel.setConfigValue("50");
                                    } else if (configInfoModel.getConfigItem().trim().equals("DispatchVolume")) {
                                        configInfoModel.setConfigValue("7");
                                    } else if (configInfoModel.getConfigItem().trim().equals("LanguageSettings")) {
                                        configInfoModel.setConfigValue("0");
                                    }
                                }
                            }
                            configInfoModelDao.insert(configInfoModel);
                        }
                        configInfoModel = null;
                    }
                }
            }
            strData = null;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        configInfoModelDao = null;
    }

    // 读取线路友情提醒xls文件数据
    public static void readBusLineFRXls(String filePath, int direction, String bugLine, String busFilePath, StringBuffer sbBusLineFR) {
        LogUtils.d(FileUtils.class, "readBusLineFRCsv Start filePath:" + filePath + ",direction:" + direction + ",bugLine" + bugLine + ",busFilePath" + busFilePath);
        BusLineFriendRemindModelDao busLineFriendRemindModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineFriendRemindModelDao();
//        List<BusLineFriendRemindModel> busLineFriendRemindModels = busLineFriendRemindModelDao.queryBuilder().where(BusLineFriendRemindModelDao.Properties.BusLineName.eq(bugLine), BusLineFriendRemindModelDao.Properties.Direction.eq(direction)).orderAsc(BusLineFriendRemindModelDao.Properties.FrNo).list();
        if (sbBusLineFR.toString().trim().equals("")) {
            busLineFriendRemindModelDao.deleteAll();
            sbBusLineFR.append("deleteAll");
        }

        try {
            String[][] strData = getXLSData(new File(filePath), 1);
            if (strData != null) {
                for (int i = 0; i < strData.length; i++) {
                    BusLineFriendRemindModel busLineFriendRemindModel = new BusLineFriendRemindModel();
                    if (strData[i] != null && strData[i].length > 0) {
                        for (int j = 0; j < strData[i].length; j++) {
                            switch (j) {
                                case 0:
                                    busLineFriendRemindModel.setFrNo(Integer.parseInt(strData[i][j].trim()));
                                    break;
                                case 1:
                                    busLineFriendRemindModel.setFrVoice(strData[i][j].trim());
                                    break;
                                case 2:
                                    busLineFriendRemindModel.setLongitude(strData[i][j].trim());
                                    break;
                                case 3:
                                    busLineFriendRemindModel.setLatitude(strData[i][j].trim());
                                    break;
                                case 4:
                                    busLineFriendRemindModel.setAngle(strData[i][j].trim());
                                    break;
                                case 5:
                                    busLineFriendRemindModel.setAltitude(strData[i][j].trim());
                                    break;
                                case 6:
                                    busLineFriendRemindModel.setMileage(strData[i][j].trim());
                                    break;
                                case 7:
                                    busLineFriendRemindModel.setVoiceNot(strData[i][j].trim());
                                    break;
                            }
                        }
                        busLineFriendRemindModel.setDirection(direction);
                        busLineFriendRemindModel.setBusLineName(bugLine);
                        busLineFriendRemindModel.setFilePath(busFilePath);
                        if (direction == 1) {
                            busLineFriendRemindModel.setDirectionName(bugLine + "S");
                        } else {
                            busLineFriendRemindModel.setDirectionName(bugLine + "X");
                        }
                        busLineFriendRemindModelDao.insert(busLineFriendRemindModel);
                        busLineFriendRemindModel = null;
                    }
                }
            }
            strData = null;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        busLineFriendRemindModelDao = null;
    }

    // 写入公交站点xls文件数据
    public static void writeBusLineXls(List<BusLineModel> objList, File filePath) {
        //创建文件
        String title[] = {"站台编号", "报站语音", "站名", "经度", "纬度", "角度", "海拔", "进站广告", "出站广告", "进站提示", "出站提示",
                "进站扩展", "出站扩展", "限速", "站前里程", "是否大站", "外音开否"};
        String exlName = filePath.getPath().substring(filePath.getPath().lastIndexOf("/") + 1, filePath.getPath().lastIndexOf("."));
        createXLSExcel(filePath.getPath(), exlName, title);//创建xls
        List<Map> listBusLineModel = new ArrayList<Map>();
        for (BusLineModel busLineModel : objList) {
            Map<String, String> map = new HashMap<String, String>();
            map.put(title[0], "" + busLineModel.getBusNo());
            map.put(title[1], busLineModel.getBusSound());
            map.put(title[2], busLineModel.getBusName());
            map.put(title[3], busLineModel.getLongitude());
            map.put(title[4], busLineModel.getLatitude());
            map.put(title[5], busLineModel.getAngle());
            map.put(title[6], busLineModel.getAltitude());
            map.put(title[7], busLineModel.getStationAdvert());
            map.put(title[8], busLineModel.getDepartureAdvert());
            map.put(title[9], busLineModel.getStationPrompt());
            map.put(title[10], busLineModel.getDeparturePrompt());
            map.put(title[11], busLineModel.getStationExpansion());
            map.put(title[12], busLineModel.getDepartureExpansion());
            map.put(title[13], busLineModel.getSpeedLimit());
            map.put(title[14], busLineModel.getMileage());
            map.put(title[15], busLineModel.getIMajorStation());
            map.put(title[16], busLineModel.getVoiceNot());
            listBusLineModel.add(map);
            busLineModel = null;
            map = null;
        }
        writeToXLSExcel(filePath.getPath(), exlName, listBusLineModel);//往xls写入数据
    }

    // 写入公交提醒xls文件数据
    public static void writeBusLineFRXls(List<BusLineFriendRemindModel> objList, File filePath) {
        //创建文件
        String title[] = {"编号", "提醒语音", "经度", "纬度", "角度", "海拔", "站前里程", "外音开否"};
        String exlName = filePath.getPath().substring(filePath.getPath().lastIndexOf("/") + 1, filePath.getPath().lastIndexOf("."));
        createXLSExcel(filePath.getPath(), exlName, title);//创建xls
        List<Map> listbusLineFriendRemind = new ArrayList<Map>();
        for (BusLineFriendRemindModel busLineFriendRemindModel : objList) {
            Map<String, String> map = new HashMap<String, String>();
            map.put(title[0], "" + busLineFriendRemindModel.getFrNo());
            map.put(title[1], busLineFriendRemindModel.getFrVoice());
            map.put(title[2], busLineFriendRemindModel.getLongitude());
            map.put(title[3], busLineFriendRemindModel.getLatitude());
            map.put(title[4], busLineFriendRemindModel.getAngle());
            map.put(title[5], busLineFriendRemindModel.getAltitude());
            map.put(title[6], busLineFriendRemindModel.getMileage());
            map.put(title[7], busLineFriendRemindModel.getVoiceNot());
            listbusLineFriendRemind.add(map);
            busLineFriendRemindModel = null;
            map = null;
        }
        writeToXLSExcel(filePath.getPath(), exlName, listbusLineFriendRemind);//往xls写入数据
    }

    // 写入公交信息xls文件数据
    public static void writeLineInfoXls(List<BusLineInfoModel> objList, File filePath) {
        //创建文件
        String title[] = {"编号", "线路名称", "是否当前线路", "属性(1:对开 2:环线 3:防反)", "线路编号"};
        String exlName = filePath.getPath().substring(filePath.getPath().lastIndexOf("/") + 1, filePath.getPath().lastIndexOf("."));
        createXLSExcel(filePath.getPath(), exlName, title);//创建xls
        List<Map> listbusLineInfoModel = new ArrayList<Map>();
        for (BusLineInfoModel busLineInfoModel : objList) {
            Map<String, String> map = new HashMap<String, String>();
            map.put(title[0], "" + busLineInfoModel.getLineNo());
            map.put(title[1], busLineInfoModel.getLineName());
            map.put(title[2], busLineInfoModel.getISelect() ? "是" : "否");
            map.put(title[3], "" + busLineInfoModel.getAttribute());
            map.put(title[4], busLineInfoModel.getLineNumber());
            listbusLineInfoModel.add(map);
            busLineInfoModel = null;
            map = null;
        }
        writeToXLSExcel(filePath.getPath(), exlName, listbusLineInfoModel);//往xls写入数据
    }

    // 写入配置信息xls文件数据
    public static void writeConfigInfoXls(List<ConfigInfoModel> objList, File filePath) {
        //创建文件
        String title[] = {"配置项", "配置值", "说明"};
        String exlName = filePath.getPath().substring(filePath.getPath().lastIndexOf("/") + 1, filePath.getPath().lastIndexOf("."));
        createXLSExcel(filePath.getPath(), exlName, title);//创建xls
        List<Map> listbusLineInfoModel = new ArrayList<Map>();
        for (ConfigInfoModel configInfoModel : objList) {
            Map<String, String> map = new HashMap<String, String>();
            map.put(title[0], configInfoModel.getConfigItem());
            map.put(title[1], configInfoModel.getConfigValue());
            map.put(title[2], configInfoModel.getConfigExplain());
            listbusLineInfoModel.add(map);
            configInfoModel = null;
            map = null;
        }
        writeToXLSExcel(filePath.getPath(), exlName, listbusLineInfoModel);//往xls写入数据
    }

    // 读取公交站点csv文件数据
    public static void readBusLineCsv(String filePath, int direction, String bugLine, String busFilePath, StringBuffer sbReadBusLine) {
        LogUtils.d(FileUtils.class, "readBusLineCsv Start filePath:" + filePath + ",direction:" + direction + ",bugLine" + bugLine + ",busFilePath" + busFilePath);
        BusLineModelDao busLineModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineModelDao();
//        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.BusLineName.eq(bugLine), BusLineModelDao.Properties.Direction.eq(direction)).orderAsc(BusLineModelDao.Properties.BusNo).list();
        if (sbReadBusLine.toString().trim().equals("")) {
            busLineModelDao.deleteAll();
            sbReadBusLine.append("deleteAll");
        }
        BufferedReader reader = null;
        CSVParser csvParser = null;
        Iterable<CSVRecord> csvRecords = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), "GBK"));  // 防止出现乱码
            csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim());
            csvRecords = csvParser.getRecords();
            for (CSVRecord csvRecord : csvRecords) {
                String busNoValue = getCsvValue(csvRecord, "站台编号", "");
                if (!"".equals(busNoValue)) {
                    BusLineModel busLineModel = new BusLineModel();
                    busLineModel.setBusNo(Integer.parseInt(busNoValue));
                    busLineModel.setBusSound(getCsvValue(csvRecord, "报站语音", ""));
                    busLineModel.setBusName(getCsvValue(csvRecord, "站名", ""));
                    busLineModel.setLongitude(getCsvValue(csvRecord, "经度", "0"));
                    busLineModel.setLatitude(getCsvValue(csvRecord, "纬度", "0"));
                    busLineModel.setAngle(getCsvValue(csvRecord, "角度", "0"));
                    busLineModel.setAltitude(getCsvValue(csvRecord, "海拔", "0"));
                    busLineModel.setStationAdvert(getCsvValue(csvRecord, "进站广告", ""));
                    busLineModel.setDepartureAdvert(getCsvValue(csvRecord, "出站广告", ""));
                    busLineModel.setStationPrompt(getCsvValue(csvRecord, "进站提示", ""));
                    busLineModel.setDeparturePrompt(getCsvValue(csvRecord, "出站提示", ""));
                    busLineModel.setStationExpansion(getCsvValue(csvRecord, "进站扩展", ""));
                    busLineModel.setDepartureExpansion(getCsvValue(csvRecord, "出站扩展", ""));
                    busLineModel.setSpeedLimit(getCsvValue(csvRecord, "限速", "0"));
                    busLineModel.setMileage(getCsvValue(csvRecord, "站前里程", "0"));
                    busLineModel.setIMajorStation(getCsvValue(csvRecord, "是否大站", "否"));
                    busLineModel.setVoiceNot(getCsvValue(csvRecord, "外音开否", "否"));
                    if (direction == 1) {
                        busLineModel.setDirectionName(bugLine + "S");
                    } else {
                        busLineModel.setDirectionName(bugLine + "X");
                    }
                    busLineModel.setDirection(direction);
                    busLineModel.setBusLineName(bugLine);
                    busLineModel.setBusFilePath(busFilePath);
                    busLineModelDao.insert(busLineModel);
                    busLineModel = null;
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                csvRecords = null;
                if (csvParser != null) {
                    csvParser.close();
                }
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            busLineModelDao = null;
        }
    }

    // 读取公交信息csv文件数据
    public static void readLineInfoCsv(String filePath, String busFilePath, String fileFormat) {
        LogUtils.d(FileUtils.class, "readLineInfoCsv Start filePath:" + filePath + ",busFilePath" + busFilePath);
        BusLineInfoModelDao busLineInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineInfoModelDao();
//        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.BusLineName.eq(bugLine), BusLineModelDao.Properties.Direction.eq(direction)).orderAsc(BusLineModelDao.Properties.BusNo).list();
//        busLineModelDao.deleteInTx(lineModels);
        busLineInfoModelDao.deleteAll();

        BufferedReader reader = null;
        CSVParser csvParser = null;
        Iterable<CSVRecord> csvRecords = null;

        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), "GBK"));  // 防止出现乱码
            csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim());
            csvRecords = csvParser.getRecords();
            for (CSVRecord csvRecord : csvRecords) {
                String lineNoValue = getCsvValue(csvRecord, "编号", "");
                if (!"".equals(lineNoValue)) {
                    BusLineInfoModel busLineInfoModel = new BusLineInfoModel();
                    busLineInfoModel.setLineNo(Integer.parseInt(lineNoValue));
                    busLineInfoModel.setLineName(getCsvValue(csvRecord, "线路名称", ""));
                    busLineInfoModel.setLineNumber(getCsvValue(csvRecord, "线路编号", ""));
                    busLineInfoModel.setFilePath(busFilePath);
                    busLineInfoModel.setFileFormat(fileFormat);

//                    BusLineInfoModel busLineInfoModel1 = busLineInfoModelDao.queryBuilder().where(BusLineInfoModelDao.Properties.LineName.eq(busLineInfoModel.getLineName())).unique();
//                    if (busLineInfoModel1 != null) {
//                        if (!csvRecord.get("是否当前线路").trim().equals("")) {
//                            if ("是".equals(csvRecord.get("是否当前线路").trim())) {
//                                busLineInfoModel1.setISelect(true);
//                            } else {
//                                busLineInfoModel1.setISelect(false);
//                            }
//                        }
//
//                        if (!csvRecord.get("属性(1:对开 2:环线 3:防反)").trim().equals("")) {
//                            busLineInfoModel1.setAttribute(Integer.parseInt(csvRecord.get("属性(1:对开 2:环线 3:防反)").trim()));
//                        }
//
//                        busLineInfoModel1.setLineNo(busLineInfoModel.getLineNo());
//                        busLineInfoModel1.setFilePath(busLineInfoModel.getFilePath());
//                        busLineInfoModelDao.update(busLineInfoModel1);
//                    } else {
                    if ("是".equals(getCsvValue(csvRecord, "是否当前线路", "否"))) {
                        busLineInfoModel.setISelect(true);
                    } else {
                        busLineInfoModel.setISelect(false);
                    }
                    String attributeValue = getCsvValue(csvRecord, "属性(1:对开 2:环线 3:防反)", "1");
                    if (!attributeValue.trim().equals("")) {
                        busLineInfoModel.setAttribute(Integer.parseInt(attributeValue.trim()));
                    } else {
                        busLineInfoModel.setAttribute(1);
                    }
                    busLineInfoModelDao.insert(busLineInfoModel);
//                    }
                    busLineInfoModel = null;
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                csvRecords = null;
                if (csvParser != null) {
                    csvParser.close();
                }
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            busLineInfoModelDao = null;
        }
    }

    // 读取配置信息csv文件数据
    public static void readConfigInfoCsv(String filePath, String busFilePath) {
        LogUtils.d(FileUtils.class, "readConfigInfoCsv Start filePath:" + filePath + ",busFilePath" + busFilePath);
        ConfigInfoModelDao configInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getConfigInfoModelDao();
//        List<BusLineModel> lineModels = busLineModelDao.queryBuilder().where(BusLineModelDao.Properties.BusLineName.eq(bugLine), BusLineModelDao.Properties.Direction.eq(direction)).orderAsc(BusLineModelDao.Properties.BusNo).list();
//        busLineModelDao.deleteInTx(lineModels);
//        configInfoModelDao.deleteAll();
        BufferedReader reader = null;
        CSVParser csvParser = null;
        Iterable<CSVRecord> csvRecords = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), "GBK"));  // 防止出现乱码
            csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim());
            csvRecords = csvParser.getRecords();
            for (CSVRecord csvRecord : csvRecords) {
                if (csvRecord.get("配置项") != null && !"".equals(csvRecord.get("配置项").trim())) {
                    ConfigInfoModel configInfoModel = new ConfigInfoModel();
                    configInfoModel.setConfigItem(csvRecord.get("配置项").trim());
                    configInfoModel.setConfigValue(csvRecord.get("配置值").trim());
                    configInfoModel.setConfigExplain(csvRecord.get("说明"));
                    configInfoModel.setFilePath(busFilePath);

                    ConfigInfoModel configInfoModel1 = configInfoModelDao.queryBuilder().where(ConfigInfoModelDao.Properties.ConfigItem.eq(configInfoModel.getConfigItem())).unique();
                    if (configInfoModel1 != null) {
                        if (configInfoModel.getConfigValue() != null && !configInfoModel.getConfigValue().trim().equals("")) {
                            configInfoModel1.setConfigValue(configInfoModel.getConfigValue());
                        }
                        configInfoModel1.setConfigExplain(configInfoModel.getConfigExplain());
                        configInfoModel1.setFilePath(configInfoModel.getFilePath());
                        configInfoModelDao.update(configInfoModel1);
                    } else {
                        if (configInfoModel.getConfigValue() == null || configInfoModel.getConfigValue().trim().equals("")) {
                            if (configInfoModel.getConfigItem() != null && !configInfoModel.getConfigItem().trim().equals("")) {
                                if (configInfoModel.getConfigItem().trim().equals("NetDispatchID")) {
                                    configInfoModel.setConfigValue("1");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetDispatchIP")) {
                                    configInfoModel.setConfigValue("211.154.159.34");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetDispatchPort")) {
                                    configInfoModel.setConfigValue("7000");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetDdispatchHeartbeatInterval")) {
                                    configInfoModel.setConfigValue("10");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetDispatchInfoInterval")) {
                                    configInfoModel.setConfigValue("5");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertID")) {
                                    configInfoModel.setConfigValue("lhxy01");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertIP")) {
                                    configInfoModel.setConfigValue("39.104.66.194");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertPort")) {
                                    configInfoModel.setConfigValue("8081");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertInterfaceInterval")) {
                                    configInfoModel.setConfigValue("10");
                                } else if (configInfoModel.getConfigItem().trim().equals("IfNetAdvert")) {
                                    configInfoModel.setConfigValue("否");
                                } else if (configInfoModel.getConfigItem().trim().equals("IfSound")) {
                                    configInfoModel.setConfigValue("是");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetAdvertUser")) {
                                    configInfoModel.setConfigValue("admin");
                                } else if (configInfoModel.getConfigItem().trim().equals("IfEnglish")) {
                                    configInfoModel.setConfigValue("否");
                                } else if (configInfoModel.getConfigItem().trim().equals("IfDialect")) {
                                    configInfoModel.setConfigValue("否");
                                } else if (configInfoModel.getConfigItem().trim().equals("IfIntegralPoint")) {
                                    configInfoModel.setConfigValue("否");
                                } else if (configInfoModel.getConfigItem().trim().equals("IfSpeed")) {
                                    configInfoModel.setConfigValue("否");
                                } else if (configInfoModel.getConfigItem().trim().equals("IfAngle")) {
                                    configInfoModel.setConfigValue("否");
                                } else if (configInfoModel.getConfigItem().trim().equals("InnerVolume")) {
                                    configInfoModel.setConfigValue("7");
                                } else if (configInfoModel.getConfigItem().trim().equals("ExternalVolume")) {
                                    configInfoModel.setConfigValue("7");
                                } else if (configInfoModel.getConfigItem().trim().equals("NetDispatchProtocol")) {
                                    configInfoModel.setConfigValue("无");
                                } else if (configInfoModel.getConfigItem().trim().equals("RS232-1Protocol")) {
                                    configInfoModel.setConfigValue("无");
                                } else if (configInfoModel.getConfigItem().trim().equals("RS232-2Protocol")) {
                                    configInfoModel.setConfigValue("无");
                                } else if (configInfoModel.getConfigItem().trim().equals("RS485Protocol")) {
                                    configInfoModel.setConfigValue("无");
                                } else if (configInfoModel.getConfigItem().trim().equals("RS232-1Baud")) {
                                    configInfoModel.setConfigValue("9600");
                                } else if (configInfoModel.getConfigItem().trim().equals("RS232-2Baud")) {
                                    configInfoModel.setConfigValue("9600");
                                } else if (configInfoModel.getConfigItem().trim().equals("RS485Baud")) {
                                    configInfoModel.setConfigValue("9600");
                                } else if (configInfoModel.getConfigItem().trim().equals("IfTTSReportStation")) {
                                    configInfoModel.setConfigValue("否");
                                } else if (configInfoModel.getConfigItem().trim().equals("TTSInnerVolume")) {
                                    configInfoModel.setConfigValue("7");
                                } else if (configInfoModel.getConfigItem().trim().equals("TTSExternalVolume")) {
                                    configInfoModel.setConfigValue("7");
                                } else if (configInfoModel.getConfigItem().trim().equals("ShoutingVolume")) {
                                    configInfoModel.setConfigValue("50");
                                } else if (configInfoModel.getConfigItem().trim().equals("DispatchVolume")) {
                                    configInfoModel.setConfigValue("7");
                                } else if (configInfoModel.getConfigItem().trim().equals("LanguageSettings")) {
                                    configInfoModel.setConfigValue("0");
                                }
                            }
                        }
                        configInfoModelDao.insert(configInfoModel);
                    }
                    configInfoModel = null;
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                csvRecords = null;
                if (csvParser != null) {
                    csvParser.close();
                }
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            configInfoModelDao = null;
        }
    }

    // 读取线路友情提醒csv文件数据
    public static void readBusLineFRCsv(String filePath, int direction, String bugLine, String busFilePath, StringBuffer sbBusLineFR) {
        BusLineFriendRemindModelDao busLineFriendRemindModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusLineFriendRemindModelDao();
//        List<BusLineFriendRemindModel> busLineFriendRemindModels = busLineFriendRemindModelDao.queryBuilder().where(BusLineFriendRemindModelDao.Properties.BusLineName.eq(bugLine), BusLineFriendRemindModelDao.Properties.Direction.eq(direction)).orderAsc(BusLineFriendRemindModelDao.Properties.FrNo).list();

        if (sbBusLineFR.toString().trim().equals("")) {
            busLineFriendRemindModelDao.deleteAll();
            sbBusLineFR.append("deleteAll");
        }


        BufferedReader reader = null;
        CSVParser csvParser = null;
        Iterable<CSVRecord> csvRecords = null;

        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), "GBK"));  // 防止出现乱码
            csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim());
            csvRecords = csvParser.getRecords();
            for (CSVRecord csvRecord : csvRecords) {
                String remindNoValue = getCsvValue(csvRecord, "编号", "");
                if (!"".equals(remindNoValue)) {
                    BusLineFriendRemindModel busLineFriendRemindModel = new BusLineFriendRemindModel();
                    busLineFriendRemindModel.setFrNo(Integer.parseInt(remindNoValue));
                    busLineFriendRemindModel.setFrVoice(getCsvValue(csvRecord, "提醒语音", ""));
                    busLineFriendRemindModel.setLongitude(getCsvValue(csvRecord, "经度", "0"));
                    busLineFriendRemindModel.setLatitude(getCsvValue(csvRecord, "纬度", "0"));
                    busLineFriendRemindModel.setAngle(getCsvValue(csvRecord, "角度", "0"));
                    busLineFriendRemindModel.setAltitude(getCsvValue(csvRecord, "海拔", "0"));
                    busLineFriendRemindModel.setMileage(getCsvValue(csvRecord, "站前里程", "0"));
                    busLineFriendRemindModel.setVoiceNot(getCsvValue(csvRecord, "外音开否", "否"));
                    busLineFriendRemindModel.setDirection(direction);
                    busLineFriendRemindModel.setBusLineName(bugLine);
                    busLineFriendRemindModel.setFilePath(busFilePath);
                    if (direction == 1) {
                        busLineFriendRemindModel.setDirectionName(bugLine + "S");
                    } else {
                        busLineFriendRemindModel.setDirectionName(bugLine + "X");
                    }
                    busLineFriendRemindModelDao.insert(busLineFriendRemindModel);
                    busLineFriendRemindModel = null;
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                csvRecords = null;
                if (csvParser != null) {
                    csvParser.close();
                }
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            busLineFriendRemindModelDao = null;
        }
    }

    private static String getCsvValue(CSVRecord csvRecord, String header, String defaultValue) {
        if (csvRecord == null || header == null || "".equals(header.trim())) {
            return defaultValue;
        }
        try {
            String value = csvRecord.get(header);
            if (value == null) {
                return defaultValue;
            }
            String trimmed = value.trim();
            return "".equals(trimmed) ? defaultValue : trimmed;
        } catch (IllegalArgumentException ignored) {
            try {
                String normalizedHeader = normalizeCsvHeader(header);
                for (java.util.Map.Entry<String, String> entry : csvRecord.toMap().entrySet()) {
                    if (normalizeCsvHeader(entry.getKey()).equals(normalizedHeader)) {
                        String value = entry.getValue();
                        if (value == null) {
                            return defaultValue;
                        }
                        String trimmed = value.trim();
                        return "".equals(trimmed) ? defaultValue : trimmed;
                    }
                }
            } catch (Exception ignoredAgain) {
            }
            return defaultValue;
        }
    }

    private static String normalizeCsvHeader(String header) {
        if (header == null) {
            return "";
        }
        return header.replaceAll("\\s+", "").trim();
    }

    // 写入公交站点csv文件数据
    public static void writeBusLineCsv(List<BusLineModel> objList, File filePath) {
        BufferedWriter writer = null;
        CSVPrinter csvPrinter = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath), "GBK"));  // 防止出现乱码
            // 添加头部
            csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("站台编号", "报站语音", "站名", "经度", "纬度", "角度", "海拔", "进站广告", "出站广告", "进站提示", "出站提示",
                    "进站扩展", "出站扩展", "限速", "站前里程", "是否大站", "外音开否"));
            // 添加内容
            for (BusLineModel busLineModel : objList) {
                csvPrinter.printRecord("" + busLineModel.getBusNo(), busLineModel.getBusSound(), busLineModel.getBusName(), busLineModel.getLongitude(), busLineModel.getLatitude(),
                        busLineModel.getAngle(), busLineModel.getAltitude(), busLineModel.getStationAdvert(), busLineModel.getDepartureAdvert(), busLineModel.getStationPrompt(), busLineModel.getDeparturePrompt(),
                        busLineModel.getStationExpansion(), busLineModel.getDepartureExpansion(), busLineModel.getSpeedLimit(), busLineModel.getMileage(), busLineModel.getIMajorStation(),
                        busLineModel.getVoiceNot());
            }
            csvPrinter.printRecord();
            csvPrinter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (csvPrinter != null) {
                    csvPrinter.close();
                }
                if (csvPrinter != null) {
                    writer.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    // 写入公交提醒csv文件数据
    public static void writeBusLineFRCsv(List<BusLineFriendRemindModel> objList, File filePath) {
        BufferedWriter writer = null;
        CSVPrinter csvPrinter = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath), "GBK"));  // 防止出现乱码
            // 添加头部
            csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("编号", "提醒语音", "经度", "纬度", "角度", "海拔", "站前里程", "外音开否"));
            // 添加内容
            for (BusLineFriendRemindModel busLineFriendRemindModel : objList) {
                csvPrinter.printRecord("" + busLineFriendRemindModel.getFrNo(), busLineFriendRemindModel.getFrVoice(), busLineFriendRemindModel.getLongitude(),
                        busLineFriendRemindModel.getLatitude(), busLineFriendRemindModel.getAngle(), busLineFriendRemindModel.getAltitude(), busLineFriendRemindModel.getMileage(), busLineFriendRemindModel.getVoiceNot());
            }
            csvPrinter.printRecord();
            csvPrinter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (csvPrinter != null) {
                    csvPrinter.close();
                }
                if (csvPrinter != null) {
                    writer.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // 写入公交信息csv文件数据
    public static void writeLineInfoCsv(List<BusLineInfoModel> objList, File filePath) {
        BufferedWriter writer = null;
        CSVPrinter csvPrinter = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath), "GBK"));  // 防止出现乱码
            // 添加头部
            csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("编号", "线路名称", "是否当前线路", "属性(1:对开 2:环线 3:防反)", "线路编号"));
            // 添加内容
            for (BusLineInfoModel busLineInfoModel : objList) {
                csvPrinter.printRecord("" + busLineInfoModel.getLineNo(), busLineInfoModel.getLineName(), busLineInfoModel.getISelect() ? "是" : "否", "" + busLineInfoModel.getAttribute(), busLineInfoModel.getLineNumber());
            }
            csvPrinter.printRecord();
            csvPrinter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (csvPrinter != null) {
                    csvPrinter.close();
                }
                if (csvPrinter != null) {
                    writer.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // 写入配置信息csv文件数据
    public static void writeConfigInfoCsv(List<ConfigInfoModel> objList, File filePath) {
        BufferedWriter writer = null;
        CSVPrinter csvPrinter = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath), "GBK"));  // 防止出现乱码
            // 添加头部
            csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("配置项", "配置值", "说明"));
            // 添加内容
            for (ConfigInfoModel configInfoModel : objList) {
                csvPrinter.printRecord("" + configInfoModel.getConfigItem(), configInfoModel.getConfigValue(), configInfoModel.getConfigExplain());
            }
            csvPrinter.printRecord();
            csvPrinter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (csvPrinter != null) {
                    csvPrinter.close();
                }
                if (csvPrinter != null) {
                    writer.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean analysisBusFile(String tmpFromFile) {
        LogUtils.d(FileUtils.class, "analysisBusFile Start tmpFromFile:" + tmpFromFile);
        try {
            String zipFile = Constants.SD_ROOT + Constants.BUS_RES_PATH;
            FileUtils.delAllFile(zipFile);
            if (ZipUtils.unManage(tmpFromFile, zipFile)) {
                LogUtils.d(FileUtils.class, "analysisBusFile zipFile:" + zipFile);

                File fBus = new File(zipFile + "/SourceFile/Bus");
                if (fBus.exists()) {
                    StringBuffer sbReadBusLine = new StringBuffer();
                    StringBuffer sbBusLineFR = new StringBuffer();
                    String fileFormat = "csv";
                    for (File fBusTmp : fBus.listFiles()) {
                        LogUtils.d(FileUtils.class, "analysisBusFile fBusTmp:" + fBusTmp.getPath());
                        if (fBusTmp.isDirectory()) {
                            LogUtils.d(FileUtils.class, "analysisBusFile 目录 fBusTmp:" + fBusTmp.getPath());

                            //公交上行站点信息
                            File fileExcelS = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "S.csv");
                            if (fileExcelS.exists()) {
                                fileFormat = "csv";
                                FileUtils.readBusLineCsv(fileExcelS.getPath(), 1, fBusTmp.getName(), fBusTmp.getPath(), sbReadBusLine);
                            } else {
                                fileExcelS = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "S.xls");
                                if (fileExcelS.exists()) {
                                    fileFormat = "xls";
                                    FileUtils.readBusLineXls(fileExcelS.getPath(), 1, fBusTmp.getName(), fBusTmp.getPath(), sbReadBusLine);
                                }
                            }

                            //公交下行站点信息
                            File fileExcelX = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "X.csv");
                            if (fileExcelX.exists()) {
                                fileFormat = "csv";
                                FileUtils.readBusLineCsv(fileExcelX.getPath(), 2, fBusTmp.getName(), fBusTmp.getPath(), sbReadBusLine);
                            } else {
                                fileExcelX = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "X.xls");
                                if (fileExcelX.exists()) {
                                    fileFormat = "xls";
                                    FileUtils.readBusLineXls(fileExcelX.getPath(), 2, fBusTmp.getName(), fBusTmp.getPath(), sbReadBusLine);
                                }
                            }

                            //公交上行站点提醒信息
                            File fileExcelRemindS = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "SRemind.csv");
                            if (fileExcelRemindS.exists()) {
                                FileUtils.readBusLineFRCsv(fileExcelRemindS.getPath(), 1, fBusTmp.getName(), fBusTmp.getPath(), sbBusLineFR);
                            } else {
                                fileExcelRemindS = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "SRemind.xls");
                                if (fileExcelRemindS.exists()) {
                                    FileUtils.readBusLineFRXls(fileExcelRemindS.getPath(), 1, fBusTmp.getName(), fBusTmp.getPath(), sbBusLineFR);
                                }
                            }

                            //公交下行站点提醒信息
                            File fileExcelRemindX = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "XRemind.csv");
                            if (fileExcelRemindX.exists()) {
                                FileUtils.readBusLineFRCsv(fileExcelRemindX.getPath(), 2, fBusTmp.getName(), fBusTmp.getPath(), sbBusLineFR);
                            } else {
                                fileExcelRemindX = new File(fBusTmp.getPath() + "/" + fBusTmp.getName() + "XRemind.xls");
                                if (fileExcelRemindX.exists()) {
                                    FileUtils.readBusLineFRXls(fileExcelRemindX.getPath(), 2, fBusTmp.getName(), fBusTmp.getPath(), sbBusLineFR);
                                }
                            }
                        }
                    }

                    File fileExcellLineInfo = new File(fBus.getPath() + "/" + "lineInfo.csv");
                    if (fileExcellLineInfo.exists()) {
                        FileUtils.readLineInfoCsv(fileExcellLineInfo.getPath(), fBus.getPath(), fileFormat);
                    } else {
                        fileExcellLineInfo = new File(fBus.getPath() + "/" + "lineInfo.xls");
                        if (fileExcellLineInfo.exists()) {
                            FileUtils.readLineInfoXls(fileExcellLineInfo.getPath(), fBus.getPath(), fileFormat);
                        }
                    }

                    File fileExcelConfig = new File(fBus.getPath() + "/" + "config.csv");
                    if (fileExcelConfig.exists()) {
                        FileUtils.readConfigInfoCsv(fileExcelConfig.getPath(), fBus.getPath());
                    } else {
                        fileExcelConfig = new File(fBus.getPath() + "/" + "config.xls");
                        if (fileExcelConfig.exists()) {
                            FileUtils.readConfigInfoXls(fileExcelConfig.getPath(), fBus.getPath());
                        }
                    }

                }
            } else {
                return false;
            }
            return true;
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return false;
        }
    }


}
