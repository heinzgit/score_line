package com.scoreline.dto;

public class SchoolInfoDTO {
    private Long id;
    private String schoolName;
    private String schoolType;
    private String schoolCategory;
    private String collegeExitLevel;
    private String districtName;

    public SchoolInfoDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }
    public String getSchoolType() { return schoolType; }
    public void setSchoolType(String schoolType) { this.schoolType = schoolType; }
    public String getSchoolCategory() { return schoolCategory; }
    public void setSchoolCategory(String schoolCategory) { this.schoolCategory = schoolCategory; }
    public String getCollegeExitLevel() { return collegeExitLevel; }
    public void setCollegeExitLevel(String collegeExitLevel) { this.collegeExitLevel = collegeExitLevel; }
    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }
}
