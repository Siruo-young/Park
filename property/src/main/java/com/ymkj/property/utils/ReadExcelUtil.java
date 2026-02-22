package com.ymkj.property.utils;

import com.ymkj.property.entity.Person;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.MyException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-26 10:13
 */
@Slf4j
public class ReadExcelUtil {

    private static final String EXCEL_XLS = ".xls";

    private static final String EXCEL_XLSX = ".xlsx";



    /**
     * 读取 文件中的信息
     * @param excelFile
     * @return
     * @throws Exception
     */
    public static List<Person> readExcelInfo(File excelFile, int begin, int end) throws Exception {
        return readExcelInfo(excelFile, null, begin, end);
    }

    /**
     * 读取 文件中的信息
     * @param excelFile
     * @return
     * @throws Exception
     */
    public static int getCountRow(File excelFile) throws Exception {
        Sheet sheet = getSheet(excelFile, null);
        return sheet.getPhysicalNumberOfRows();
    }

    /**
     * 读取 文件中的信息
     * @param excelFile
     * @param sheetName
     * @return
     * @throws Exception
     */
    public static List<Person> readExcelInfo(File excelFile, String sheetName, int begin, int end) throws Exception {
        Sheet sheet = getSheet(excelFile, sheetName);
        List<Person> list = new ArrayList<Person>();
        for (int i = begin; i < end; i++) {
            Person person = getCellValue(sheet.getRow(i), i);
            list.add(person);
        }
        return list;
    }

    /**
     * 获取表
     * @param excelFile
     * @param sheetName
     * @return
     * @throws IOException
     * @throws MyException
     */
    public static Sheet getSheet(File excelFile, String sheetName) throws IOException, MyException {
        Workbook workBook = getWorkBook(excelFile);
        Sheet sheet = null;
        if (StringUtils.isBlank(sheetName)) {
            sheet = workBook.getSheetAt(0);
        } else {
            sheet = workBook.getSheet(sheetName);
        }
        return sheet;
    }

    /**
     * 获取数据
     * @param row
     * @return
     */
    public static Person getCellValue(Row row, int rowNumber) throws MyException {
        if (row == null) {
            throw new MyException(ResponseCode.BAD_REQUEST.code, "表格为空！");
        }
        Person person = new Person();
        person.setPhoto(getStringValue(row, 0, rowNumber));
        person.setName(getStringValue(row, 1, rowNumber));
        person.setSex(getSexValue(row, 2, rowNumber));
        person.setCardId(getStringValue(row, 3, rowNumber));
        person.setPhone(getStringValue(row, 4, rowNumber));
        person.setRole(getIntegerValue(row, 5, rowNumber));
        person.setChannel(0);
        person.setFaceIds(getStringValue(row, 6, rowNumber));
        person.setBeginTime(getDateValue(row, 7, rowNumber));
        person.setEndTime(getDateValue(row, 8, rowNumber));
        return person;
    }

    /**
     * 获取字符串
     * @param row
     * @param column
     * @return
     */
    public static String getStringValue(Row row, int column, int rowNumber) throws MyException {
        Cell cell = row.getCell(column);
        if (cell == null) {
            throw new MyException(ResponseCode.BAD_REQUEST.code, "表格中第" + (rowNumber + 1) + "行，第" + (column + 1) + "列数据为空，请检查！");
        }
        cell.setCellType(CellType.STRING);
        String value = cell.getStringCellValue();
        if (StringUtils.isBlank(value)) {
            throw new MyException(ResponseCode.BAD_REQUEST.code, "表格中第" + (rowNumber + 1) + "行，第" + (column + 1) + "列数据为空，请检查！");
        }
        return value;
    }

    /**
     * 获取字符串
     * @param row
     * @param column
     * @return
     */
    public static Integer getIntegerValue(Row row, int column, int rowNumber) throws MyException {
        String value = getStringValue(row, column, rowNumber);
        int intValue = 0;
        try {
            intValue = Integer.parseInt(value);
        } catch (Exception e) {
            throw new MyException(ResponseCode.BAD_REQUEST.code, "表格中第" + (rowNumber + 1) + "行，第" + (column + 1) + "列数据不是数字类型，请检查！");
        }
        return intValue;
    }

    /**
     * 获取字符串
     * @param row
     * @param column
     * @return
     */
    public static Integer getSexValue(Row row, int column, int rowNumber) throws MyException {
        String value = getStringValue(row, column, rowNumber);
        if ("男".equals(value)) {
            return 0;
        } else if ("女".equals(value)) {
            return 1;
        } else {
            throw new MyException(ResponseCode.BAD_REQUEST.code, "表格中第" + (rowNumber + 1) + "行，第" + (column + 1)
                    + "列数据不是符合的性别表示，请检查！");
        }
    }


    /**
     * 获取字符串
     * @param row
     * @param column
     * @return
     */
    public static Date getDateValue(Row row, int column, int rowNumber) throws MyException {
        String value = getStringValue(row, column, rowNumber);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            return dateFormat.parse(value);
        } catch (Exception e) {
            throw new MyException(ResponseCode.BAD_REQUEST.code, "表格中第" + (rowNumber + 1) + "行，第" + (column + 1)
                    + "列数据不是符合的时间格式（yyyy-MM-dd HH:mm:ss），请检查！");
        }
    }


    /**
     * 获取表单
     * @param file
     * @return
     * @throws MyException
     * @throws IOException
     */
    public static Workbook getWorkBook(File file) throws MyException, IOException {
        if (!file.exists()) {
            throw new MyException(ResponseCode.EXPECTATION_FAILED.code, "文件不存在！");
        }
        if (!file.isFile() || (!file.getName().endsWith(EXCEL_XLS) && !file.getName().endsWith(EXCEL_XLSX))) {
            throw new MyException(ResponseCode.EXPECTATION_FAILED.code, "文件不是Excel");
        }
        InputStream stream = new FileInputStream(file);
        Workbook workbook = null;
        if (file.getName().endsWith(EXCEL_XLS)) {
            workbook = new HSSFWorkbook(stream);
        } else if (file.getName().endsWith(EXCEL_XLSX)) {
            workbook = new XSSFWorkbook(stream);
        }
        return workbook;
    }



}
