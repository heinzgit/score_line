package com.scoreline.dto;

import java.util.List;

public class SchoolCompareDTO {
    private String schoolName1;
    private String batchType1;
    private String schoolName2;
    private String batchType2;
    private List<CompareRow> comparison;

    public String getSchoolName1() { return schoolName1; }
    public void setSchoolName1(String schoolName1) { this.schoolName1 = schoolName1; }
    public String getBatchType1() { return batchType1; }
    public void setBatchType1(String batchType1) { this.batchType1 = batchType1; }
    public String getSchoolName2() { return schoolName2; }
    public void setSchoolName2(String schoolName2) { this.schoolName2 = schoolName2; }
    public String getBatchType2() { return batchType2; }
    public void setBatchType2(String batchType2) { this.batchType2 = batchType2; }
    public List<CompareRow> getComparison() { return comparison; }
    public void setComparison(List<CompareRow> comparison) { this.comparison = comparison; }

    public static class CompareRow {
        private Integer year;
        private Double score1;
        private Double score2;
        private Double diff;

        public Integer getYear() { return year; }
        public void setYear(Integer year) { this.year = year; }
        public Double getScore1() { return score1; }
        public void setScore1(Double score1) { this.score1 = score1; }
        public Double getScore2() { return score2; }
        public void setScore2(Double score2) { this.score2 = score2; }
        public Double getDiff() { return diff; }
        public void setDiff(Double diff) { this.diff = diff; }
    }
}