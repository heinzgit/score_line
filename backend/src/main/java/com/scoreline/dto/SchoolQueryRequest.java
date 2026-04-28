package com.scoreline.dto;

import java.math.BigDecimal;

public class SchoolQueryRequest {
    private String districtName;
    private BigDecimal score;
    private Integer year;
    private String batchType; // 名额分配到区, 名额分配到校, 平行志愿
    private String juniorHighName; // 仅名额分配到校时使用

    public SchoolQueryRequest() {}

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public String getBatchType() { return batchType; }
    public void setBatchType(String batchType) { this.batchType = batchType; }
    public String getJuniorHighName() { return juniorHighName; }
    public void setJuniorHighName(String juniorHighName) { this.juniorHighName = juniorHighName; }
}
