package com.ymkj.property.utils;

import com.ymkj.property.entity.response.CheckMemDetail;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.junit.Test;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Author: lemon
 * @Date: 2020/1/2 17:15
 */
@Component
public class ExcllUtil {
    private final String outPutSheetName="考勤系统";//Excel文件的标题
    public List<Teacher> getFromExcel(String filePath){
        List<Teacher> teachers=null;
        try{
            Workbook wb =null;
            Sheet sheet = null;
            Row row = null;
            teachers =new ArrayList<Teacher>();
            wb = readExcel(filePath);//指定Excel对象
            if(wb != null){
                //获取第一个表
                sheet = wb.getSheetAt(0);
                //获取最大行数
                int rownum = sheet.getPhysicalNumberOfRows();
                //获取最大列数
                String Email,Major,Name,Password;
                for (int i = 2; i<rownum; i++) {//这里从第三行开始读取数据
                    row = sheet.getRow(i);//获得制定行数
                    Cell cell0=row.getCell(0);//分别从每个格子中获取内容
                    Cell cell1=row.getCell(1);
                    Cell cell2=row.getCell(2);
                    Cell cell3=row.getCell(3);
                    cell0.setCellType(CellType.STRING);
                    cell1.setCellType(CellType.STRING);
                    cell2.setCellType(CellType.STRING);
                    cell3.setCellType(CellType.STRING);
                    //设置Excel内容为文本类型    ,不加执行不了
                    Email=cell0.toString();
                    Major=cell1.toString();
                    Name=cell2.toString();
                    Password=cell3.toString();//toString获得内容
                    teachers.add(new Teacher(Email, Password, Name, Major));
                }
            }

        }catch (Exception e) {
            System.out.print("文件格式不正确！");
            e.printStackTrace();
        }
        return teachers;
    }
    //读取excel
    public Workbook readExcel(String filePath){
        Workbook wb = null;
        if(filePath==null){
            return null;
        }
        String extString = filePath.substring(filePath.lastIndexOf("."));//获取文件格式
        InputStream is = null;
        try {
            is = new FileInputStream(filePath);
            if(".xls".equals(extString)){//判断Excel文件格式
                return new HSSFWorkbook(is);
            }else if(".xlsx".equals(extString)){
                return new XSSFWorkbook(is);
            }else{
                return null;
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return wb;
    }
    /**导出xlsx文件
     * https://www.2cto.com/kf/201605/510933.html
     * https://www.cnblogs.com/f-anything/p/5996380.html
     */
    public  void outPutToAExcel(List<CheckMemDetail> checkMemDetails, OutputStream outputStream) throws IOException {
        XSSFWorkbook wb=new XSSFWorkbook();
        XSSFCellStyle style;
        style = createCellStyle(wb);
        XSSFSheet sheet=wb.createSheet(outPutSheetName);
        //这里的是表格内像素的转换公式,例如第列宽24像素,第二列宽20像素等等..
        sheet.setColumnWidth(0, 256*10+184);//sheet.setColumnWidth(0, 256*width+184);http://blog.csdn.net/duqian42707/article/details/51491312
        sheet.setColumnWidth(1, 256*20+184);
        sheet.setColumnWidth(2, 256*10+184);
        sheet.setColumnWidth(4, 256*10+184);
        sheet.setColumnWidth(5, 256*10+184);
        sheet.setColumnWidth(6, 256*10+184);
        sheet.setColumnWidth(7, 256*10+184);
        sheet.setColumnWidth(8, 256*10+184);
        sheet.setColumnWidth(9, 256*10+184);
        sheet.setColumnWidth(10, 256*10+184);
        sheet.setColumnWidth(11, 256*10+184);
        sheet.setColumnWidth(12, 256*10+184);
        sheet.setColumnWidth(13, 256*10+184);
        sheet.setColumnWidth(14, 256*10+184);
        sheet.setColumnWidth(15, 256*10+184);

        //合并第一行
        CellRangeAddress region1 = new CellRangeAddress(0, 0, (short) 0, (short) 3); //参数1：起始行 参数2：终止行 参数3：起始列 参数4：终止列
        sheet.addMergedRegion(region1);//合并单元格
        XSSFCell cell_=sheet.createRow(0).createCell(0);
        cell_.setCellStyle(style);
        cell_.setCellValue("考勤列表");//手动居中~
        //输出表头,即第一行
        XSSFRow row=null;
        XSSFCell cell0_,cell1_,cell2_,cell4_,cell5_,cell6_,cell7_,cell8_,cell9_,cell10_,cell11_,cell12_,cell13_,cell14_,cell15_;
        XSSFRow row0=sheet.createRow((int)1);
        XSSFCell cell0=row0.createCell(0);
        XSSFCell cell1=row0.createCell(1);
        XSSFCell cell2=row0.createCell(2);
        XSSFCell cell4=row0.createCell(4);
        XSSFCell cell5=row0.createCell(5);
        XSSFCell cell6=row0.createCell(6);
        XSSFCell cell7=row0.createCell(7);
        XSSFCell cell8=row0.createCell(8);
        XSSFCell cell9=row0.createCell(9);
        XSSFCell cell10=row0.createCell(10);
        XSSFCell cell11=row0.createCell(11);
        XSSFCell cell12=row0.createCell(12);
        XSSFCell cell13=row0.createCell(13);
        XSSFCell cell14=row0.createCell(14);
        XSSFCell cell15=row0.createCell(15);
        //表格样式
        cell0.setCellStyle(style);
        cell1.setCellStyle(style);
        cell2.setCellStyle(style);
        cell4.setCellStyle(style);
        cell5.setCellStyle(style);
        cell6.setCellStyle(style);
        cell7.setCellStyle(style);
        cell8.setCellStyle(style);
        cell9.setCellStyle(style);
        cell10.setCellStyle(style);
        cell11.setCellStyle(style);
        cell12.setCellStyle(style);
        cell13.setCellStyle(style);
        cell14.setCellStyle(style);
        cell15.setCellStyle(style);


        cell0.setCellValue("id");
        cell1.setCellValue("姓名");
        cell2.setCellValue("考勤日期");
        cell4.setCellValue("考勤规则");
        cell5.setCellValue("考勤班次");
        cell6.setCellValue("部门");
        cell7.setCellValue("手机号");
        cell8.setCellValue("上班时间");
        cell9.setCellValue("下班时间");
        cell10.setCellValue("签到时间");
        cell11.setCellValue("签退时间");
        cell12.setCellValue("迟到时长");
        cell13.setCellValue("早退时长");
        cell14.setCellValue("上班时长");
        cell15.setCellValue("是否打卡异常");


        for(int i=0;i<checkMemDetails.size();i++){
            row=sheet.createRow(i+2);
            cell0_=row.createCell(0);
            cell1_=row.createCell(1);
            cell2_=row.createCell(2);
            cell4_=row.createCell(4);
            cell5_=row.createCell(5);
            cell6_=row.createCell(6);
            cell7_=row.createCell(7);
            cell8_=row.createCell(8);
            cell9_=row.createCell(9);
            cell10_=row.createCell(10);
            cell11_=row.createCell(11);
            cell12_=row.createCell(12);
            cell13_=row.createCell(13);
            cell14_=row.createCell(14);
            cell15_=row.createCell(15);
            cell0_.setCellStyle(style);
            cell1_.setCellStyle(style);
            cell2_.setCellStyle(style);
            cell4_.setCellStyle(style);
            cell5_.setCellStyle(style);
            cell6_.setCellStyle(style);
            cell7_.setCellStyle(style);
            cell8_.setCellStyle(style);
            cell9_.setCellStyle(style);
            cell10_.setCellStyle(style);
            cell11_.setCellStyle(style);
            cell12_.setCellStyle(style);
            cell13_.setCellStyle(style);
            cell14_.setCellStyle(style);
            cell15_.setCellStyle(style);

            cell0_.setCellValue(i+1);
            cell1_.setCellValue(checkMemDetails.get(i).getName());
            cell2_.setCellValue(checkMemDetails.get(i).getStatisticsData().toString());
            cell4_.setCellValue(checkMemDetails.get(i).getCheckRuleName());
            cell5_.setCellValue(checkMemDetails.get(i).getCheckClassName());
            cell6_.setCellValue(checkMemDetails.get(i).getJob());
            cell7_.setCellValue(checkMemDetails.get(i).getPhone());
            cell8_.setCellValue(checkMemDetails.get(i).getOnWorkTime());
            cell9_.setCellValue(checkMemDetails.get(i).getEndWorkTime());
            cell10_.setCellValue(checkMemDetails.get(i).getSignOnTime());
            cell11_.setCellValue(checkMemDetails.get(i).getSignEndTime());
            cell12_.setCellValue(checkMemDetails.get(i).getLateTimeSec());
            cell13_.setCellValue(checkMemDetails.get(i).getLeaveEarly());
            cell14_.setCellValue(checkMemDetails.get(i).getWorkTime());
            cell15_.setCellValue(checkMemDetails.get(i).getCheckStatus());
        }
        try{
            wb.write(outputStream);
            wb.close();
            outputStream.flush();
        } catch (FileNotFoundException e){
            System.err.println("获取不到位置");
            e.printStackTrace();
        } catch (IOException e){
            e.printStackTrace();
        }
    }


    /**
     * 设置导出Excel表格样式
     * @param workbook 表格
     * @return 样式
     */
    private XSSFCellStyle createCellStyle(XSSFWorkbook workbook){
        XSSFFont font=workbook.createFont();
        //在对应的workbook中新建字体
        font.setFontName("微软雅黑");
        //字体微软雅黑
        font.setFontHeightInPoints((short)11);
        //设置字体大小
        XSSFCellStyle style=workbook.createCellStyle();
        //新建Cell字体
        style.setFont(font);
        return style;
    }

    @Test
    public  void outPutToAExcel() throws IOException {
        //导出Excel测试

//        List<Teacher> teachers=new ArrayList<Teacher>();
//        Teacher a=new Teacher("111@qq.com", "123456", "Eason", "Computer Science");
//        Teacher a1=new Teacher("111@qq.com", "123456", "czwon", "Computer Science");
//        teachers.add(a);
//        teachers.add(a1);
//        outPutToAExcel(teachers,"C:\\Users\\lemon\\Desktop\\练习代码\\teacher.xlsx");

        List<CheckMemDetail> checkMemDetails = new ArrayList<>();
        CheckMemDetail checkMemDetail = CheckMemDetail.
                builder().
                memberId(2).
                propertyId(1).
                name("33").
                statisticsData(new Date()).
                checkRuleName("55").
                checkClassName("66").
                onWorkTime("77").
                endWorkTime("66").
                signOnTime("88").
                signEndTime("99").
                lateTimeSec("10").
                leaveEarly("11").
                workTime("12").
                checkStatus(1).
                job("13").
                phone("14").
                build();
        checkMemDetails.add(checkMemDetail);
        //outPutToAExcel(checkMemDetails,"C:\\Users\\lemon\\Desktop\\练习代码\\aaaa.xlsx");


        //导入Excel测试
//        TeacherTableEnhanced one=new TeacherTableEnhanced("C:/Users/XPS/Desktop/教师表格.xlsx");//这里需要输入导入的地址
//        List<Teacher> teachers=one.getFromExcel();//从Excel文件中获取List
//        for(Teacher a:teachers){
//            System.out.println(a);
//        }
    }

}
