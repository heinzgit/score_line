package com.scoreline.repository;

import com.scoreline.entity.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SchoolRepository extends JpaRepository<School, Long> {

    List<School> findBySchoolType(String schoolType);

    List<School> findByDistrictName(String districtName);

    List<School> findBySchoolTypeAndDistrictName(String schoolType, String districtName);

    @Query("SELECT s FROM School s WHERE s.schoolName LIKE :namePattern")
    List<School> findBySchoolNameLike(@Param("namePattern") String namePattern);
}
