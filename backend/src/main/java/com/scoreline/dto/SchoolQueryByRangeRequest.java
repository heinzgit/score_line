package com.scoreline.dto;

public class SchoolQueryByRangeRequest {
    private String districtName;
    private Integer scoreMin;
    private Integer scoreMax;
    private Integer year;
    private String juniorHighName;

    public SchoolQueryByRangeRequest() {}

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }
    public Integer getScoreMin() { return scoreMin; }
    public void setScoreMin(Integer scoreMin) { this.scoreMin = scoreMin; }
    public Integer getScoreMax() { return scoreMax; }
    public void setScoreMax(Integer scoreMax) { this.scoreMax = scoreMax; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public String getJuniorHighName() { return juniorHighName; }
    public void setJuniorHighName(String juniorHighName) { this.juniorHighName = juniorHighName; }
}
