package com.scoreline.dto;

public class SchoolListQueryRequest {
    private String districtName;
    private String schoolType; // 高中, 初中
    private String schoolCategory;
    private String collegeExitLevel;

    public SchoolListQueryRequest() {}

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }
    public String getSchoolType() { return schoolType; }
    public void setSchoolType(String schoolType) { this.schoolType = schoolType; }
    public String getSchoolCategory() { return schoolCategory; }
    public void setSchoolCategory(String schoolCategory) { this.schoolCategory = schoolCategory; }
    public String getCollegeExitLevel() { return collegeExitLevel; }
    public void setCollegeExitLevel(String collegeExitLevel) { this.collegeExitLevel = collegeExitLevel; }
}
