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

    @Query("SELECT a FROM AdmissionScore a WHERE a.schoolName LIKE :schoolNamePattern")
    List<AdmissionScore> findBySchoolNameLike(@Param("schoolNamePattern") String schoolNamePattern);

    @Query("SELECT a FROM AdmissionScore a WHERE a.districtName = :districtName AND a.batchType = :batchType AND a.juniorHighName = :juniorHighName AND a.year >= :startYear ORDER BY a.score DESC")
    List<AdmissionScore> findByDistrictNameAndBatchTypeAndJuniorHighNameAndYearAfter(
            @Param("districtName") String districtName,
            @Param("batchType") String batchType,
            @Param("juniorHighName") String juniorHighName,
            @Param("startYear") Integer startYear);

    @Query("SELECT a FROM AdmissionScore a WHERE a.districtName = :districtName AND a.year >= :startYear AND a.score >= :scoreMin AND a.score <= :scoreMax ORDER BY a.batchType, a.year DESC, a.score DESC")
    List<AdmissionScore> findByDistrictNameAndScoreRange(
            @Param("districtName") String districtName,
            @Param("startYear") Integer startYear,
            @Param("scoreMin") BigDecimal scoreMin,
            @Param("scoreMax") BigDecimal scoreMax);
}
