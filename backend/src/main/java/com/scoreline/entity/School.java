package com.scoreline.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "school")
public class School {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_name", nullable = false)
    private String schoolName;

    @Column(name = "school_type", nullable = false)
    private String schoolType; // 高中, 初中

    @Column(name = "school_category")
    private String schoolCategory; // 委属市重点, 市重点, 区重点, 普高

    @Column(name = "college_exit_level")
    private String collegeExitLevel; // T1, T2, T3, T4, T5, T6

    @Column(name = "district_name")
    private String districtName;

    public School() {}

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
