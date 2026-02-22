package com.ymkj.property.utils.faceUtil;

import java.util.Calendar;
import java.util.Date;

public class PersonnelModel {


public String Personnel_Name;	//姓名
public String Personnel_No;// 人员编号
public String Personnel_AddTime;// 创建时间
public String Personnel_CardNo;// 卡号
public String Personnel_EffDate;// 有效期止
public int Personnel_Enable;// 启用状态：0-禁用，1-启用，2-已删除。默认值 0
public String Personnel_GroupName;// 人员分组（部门等方式分组）
public String Personnel_IDCard;// 身份证号
public String Personnel_IDCardAdd;// 身份证地址
public String Personnel_IDCardEff;// 身份证有效期起
public String Personnel_IDCardExp;// 身份证有效期止
public String Personnel_IDCardIsSue;// 身份证签发机关
public String Personnel_Nation;// 民族
public String Personnel_Phone;// 手机号码
public int Personnel_Sex;// 性别:1-男，2-女
public String Personnel_StartDate;// 有效期起
public int Personnel_Type;// 人员类型：1-白名单，2-黑名单，3-身份证，4-IC卡，5-未知



public PersonnelModel(String personnel_Name, String personnel_No,
		String personnel_AddTime, String personnel_CardNo,
		String personnel_EffDate, int personnel_Enable,
		String personnel_GroupName, String personnel_IDCard,
		String personnel_IDCardAdd, String personnel_IDCardEff,
		String personnel_IDCardExp, String personnel_IDCardIsSue,
		String personnel_Nation, String personnel_Phone, int personnel_Sex,
		String personnel_StartDate, int personnel_Type) {
	super();
	Personnel_Name = personnel_Name;
	Personnel_No = personnel_No;
	Personnel_AddTime = personnel_AddTime;
	Personnel_CardNo = personnel_CardNo;
	Personnel_EffDate = personnel_EffDate;
	Personnel_Enable = personnel_Enable;
	Personnel_GroupName = personnel_GroupName;
	Personnel_IDCard = personnel_IDCard;
	Personnel_IDCardAdd = personnel_IDCardAdd;
	Personnel_IDCardEff = personnel_IDCardEff;
	Personnel_IDCardExp = personnel_IDCardExp;
	Personnel_IDCardIsSue = personnel_IDCardIsSue;
	Personnel_Nation = personnel_Nation;
	Personnel_Phone = personnel_Phone;
	Personnel_Sex = personnel_Sex;
	Personnel_StartDate = personnel_StartDate;
	Personnel_Type = personnel_Type;
}
public String getPersonnel_Name() {
	return Personnel_Name;
}
public void setPersonnel_Name(String personnel_Name) {
	Personnel_Name = personnel_Name;
}
public String getPersonnel_No() {
	return Personnel_No;
}
public void setPersonnel_No(String personnel_No) {
	Personnel_No = personnel_No;
}
public String getPersonnel_AddTime() {
	return Personnel_AddTime;
}
public void setPersonnel_AddTime(String personnel_AddTime) {
	Personnel_AddTime = personnel_AddTime;
}
public String getPersonnel_CardNo() {
	return Personnel_CardNo;
}
public void setPersonnel_CardNo(String personnel_CardNo) {
	Personnel_CardNo = personnel_CardNo;
}
public String getPersonnel_EffDate() {
	return Personnel_EffDate;
}
public void setPersonnel_EffDate(String personnel_EffDate) {
	Personnel_EffDate = personnel_EffDate;
}
public int getPersonnel_Enable() {
	return Personnel_Enable;
}
public void setPersonnel_Enable(int personnel_Enable) {
	Personnel_Enable = personnel_Enable;
}
public String getPersonnel_GroupName() {
	return Personnel_GroupName;
}
public void setPersonnel_GroupName(String personnel_GroupName) {
	Personnel_GroupName = personnel_GroupName;
}
public String getPersonnel_IDCard() {
	return Personnel_IDCard;
}
public void setPersonnel_IDCard(String personnel_IDCard) {
	Personnel_IDCard = personnel_IDCard;
}
public String getPersonnel_IDCardAdd() {
	return Personnel_IDCardAdd;
}
public void setPersonnel_IDCardAdd(String personnel_IDCardAdd) {
	Personnel_IDCardAdd = personnel_IDCardAdd;
}
public String getPersonnel_IDCardEff() {
	return Personnel_IDCardEff;
}
public void setPersonnel_IDCardEff(String personnel_IDCardEff) {
	Personnel_IDCardEff = personnel_IDCardEff;
}
public String getPersonnel_IDCardExp() {
	return Personnel_IDCardExp;
}
public void setPersonnel_IDCardExp(String personnel_IDCardExp) {
	Personnel_IDCardExp = personnel_IDCardExp;
}
public String getPersonnel_IDCardIsSue() {
	return Personnel_IDCardIsSue;
}
public void setPersonnel_IDCardIsSue(String personnel_IDCardIsSue) {
	Personnel_IDCardIsSue = personnel_IDCardIsSue;
}
public String getPersonnel_Nation() {
	return Personnel_Nation;
}
public void setPersonnel_Nation(String personnel_Nation) {
	Personnel_Nation = personnel_Nation;
}
public String getPersonnel_Phone() {
	return Personnel_Phone;
}
public void setPersonnel_Phone(String personnel_Phone) {
	Personnel_Phone = personnel_Phone;
}
public int getPersonnel_Sex() {
	return Personnel_Sex;
}
public void setPersonnel_Sex(int personnel_Sex) {
	Personnel_Sex = personnel_Sex;
}
public String getPersonnel_StartDate() {
	return Personnel_StartDate;
}
public void setPersonnel_StartDate(String personnel_StartDate) {
	Personnel_StartDate = personnel_StartDate;
}
public int getPersonnel_Type() {
	return Personnel_Type;
}
public void setPersonnel_Type(int personnel_Type) {
	Personnel_Type = personnel_Type;
}
  
}
