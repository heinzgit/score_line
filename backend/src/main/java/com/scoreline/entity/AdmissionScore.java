package com.scoreline.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "admission_score")
public class AdmissionScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_name", nullable = false)
    private String schoolName;

    @Column(name = "district_name", nullable = false)
    private String districtName;

    @Column(name = "batch_type")
    private String batchType; // 名额分配到区, 名额分配到校, 平行志愿

    @Column(name = "junior_high_name")
    private String juniorHighName; // 仅名额分配到校时使用

    private Integer year;

    private BigDecimal score;

    public AdmissionScore() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }
    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }
    public String getBatchType() { return batchType; }
    public void setBatchType(String batchType) { this.batchType = batchType; }
    public String getJuniorHighName() { return juniorHighName; }
    public void setJuniorHighName(String juniorHighName) { this.juniorHighName = juniorHighName; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
}
