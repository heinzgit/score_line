package com.scoreline.repository;

import com.scoreline.entity.AdmissionScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface AdmissionScoreRepository extends JpaRepository<AdmissionScore, Long> {

    @Query("SELECT a FROM AdmissionScore a WHERE a.districtName = :districtName AND a.year >= :startYear ORDER BY a.score DESC")
    List<AdmissionScore> findByDistrictNameAndYearAfter(@Param("districtName") String districtName, @Param("startYear") Integer startYear);

    @Query("SELECT a FROM AdmissionScore a WHERE a.districtName = :districtName AND a.year = :year ORDER BY a.score DESC")
    List<AdmissionScore> findByDistrictNameAndYear(@Param("districtName") String districtName, @Param("year") Integer year);

    @Query("SELECT a FROM AdmissionScore a WHERE a.schoolName LIKE :schoolNamePattern")
    List<AdmissionScore> findBySchoolNameLike(@Param("schoolNamePattern") String schoolNamePattern);

    @Query("SELECT a FROM AdmissionScore a WHERE a.schoolName LIKE :schoolNamePattern AND (:districtName IS NULL OR a.districtName = :districtName) AND (:year IS NULL OR a.year = :year) AND (:batchType IS NULL OR a.batchType = :batchType) ORDER BY a.batchType, a.year DESC, a.score DESC")
    List<AdmissionScore> findBySchoolNameLikeWithOptionalFilters(
            @Param("schoolNamePattern") String schoolNamePattern,
            @Param("districtName") String districtName,
            @Param("year") Integer year,
            @Param("batchType") String batchType);

    @Query("SELECT a FROM AdmissionScore a WHERE a.districtName = :districtName AND a.batchType = :batchType AND a.juniorHighName = :juniorHighName AND a.year >= :startYear ORDER BY a.score DESC")
    List<AdmissionScore> findByDistrictNameAndBatchTypeAndJuniorHighNameAndYearAfter(
            @Param("districtName") String districtName,
            @Param("batchType") String batchType,
            @Param("juniorHighName") String juniorHighName,
            @Param("startYear") Integer startYear);

    @Query("SELECT a FROM AdmissionScore a WHERE a.districtName = :districtName AND a.batchType = :batchType AND a.juniorHighName = :juniorHighName AND a.year = :year ORDER BY a.score DESC")
    List<AdmissionScore> findByDistrictNameAndBatchTypeAndJuniorHighNameAndYear(
            @Param("districtName") String districtName,
            @Param("batchType") String batchType,
            @Param("juniorHighName") String juniorHighName,
            @Param("year") Integer year);

    @Query("SELECT a FROM AdmissionScore a WHERE a.districtName = :districtName AND a.year >= :startYear AND a.score >= :scoreMin AND a.score <= :scoreMax AND (:batchType IS NULL OR a.batchType = :batchType) ORDER BY a.batchType, a.year DESC, a.score DESC")
    List<AdmissionScore> findByDistrictNameAndScoreRange(
            @Param("districtName") String districtName,
            @Param("startYear") Integer startYear,
            @Param("scoreMin") BigDecimal scoreMin,
            @Param("scoreMax") BigDecimal scoreMax,
            @Param("batchType") String batchType);

    @Query("SELECT a FROM AdmissionScore a WHERE a.districtName = :districtName AND a.year = :year AND a.score >= :scoreMin AND a.score <= :scoreMax AND (:batchType IS NULL OR a.batchType = :batchType) ORDER BY a.batchType, a.year DESC, a.score DESC")
    List<AdmissionScore> findByDistrictNameAndYearAndScoreRange(
            @Param("districtName") String districtName,
            @Param("year") Integer year,
            @Param("scoreMin") BigDecimal scoreMin,
            @Param("scoreMax") BigDecimal scoreMax,
            @Param("batchType") String batchType);
}
