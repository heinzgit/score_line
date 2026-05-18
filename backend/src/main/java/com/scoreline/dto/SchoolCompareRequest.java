package com.scoreline.dto;

public class SchoolCompareRequest {
    private String schoolName1;
    private String batchType1;
    private String schoolName2;
    private String batchType2;
    private String districtName;
    private Integer year;

    public String getSchoolName1() { return schoolName1; }
    public void setSchoolName1(String schoolName1) { this.schoolName1 = schoolName1; }
    public String getBatchType1() { return batchType1; }
    public void setBatchType1(String batchType1) { this.batchType1 = batchType1; }
    public String getSchoolName2() { return schoolName2; }
    public void setSchoolName2(String schoolName2) { this.schoolName2 = schoolName2; }
    public String getBatchType2() { return batchType2; }
    public void setBatchType2(String batchType2) { this.batchType2 = batchType2; }
    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
}