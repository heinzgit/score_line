package com.scoreline.service;

import com.scoreline.dto.*;
import com.scoreline.entity.AdmissionScore;
import com.scoreline.entity.School;
import com.scoreline.repository.AdmissionScoreRepository;
import com.scoreline.repository.SchoolRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SchoolService {

    private final AdmissionScoreRepository admissionScoreRepository;
    private final SchoolRepository schoolRepository;

    private static final List<String> BATCH_ORDER = Arrays.asList("名额分配到区", "名额分配到校", "平行志愿");

    public SchoolService(AdmissionScoreRepository admissionScoreRepository, SchoolRepository schoolRepository) {
        this.admissionScoreRepository = admissionScoreRepository;
        this.schoolRepository = schoolRepository;
    }

    public List<AdmissionScore> getSchoolScoreHistory(String name, String districtName, Integer year, String batchType) {
        String pattern = name.contains("*") ? name : "%" + name + "%";
        return admissionScoreRepository.findBySchoolNameLikeWithOptionalFilters(pattern, districtName, year, batchType);
    }

    public List<SchoolDTO> querySchoolsByScore(SchoolQueryRequest request) {
        if (request.getDistrictName() == null || request.getScore() == null) {
            return Collections.emptyList();
        }

        List<AdmissionScore> allScores = new ArrayList<>();

        if (request.getYear() != null) {
            allScores = admissionScoreRepository.findByDistrictNameAndYear(
                    request.getDistrictName(), request.getYear());
            if (request.getJuniorHighName() != null && !request.getJuniorHighName().isEmpty()) {
                List<AdmissionScore> schoolQuotaScores = admissionScoreRepository
                        .findByDistrictNameAndBatchTypeAndJuniorHighNameAndYear(
                                request.getDistrictName(), "名额分配到校", request.getJuniorHighName(), request.getYear());
                allScores.addAll(schoolQuotaScores);
            }
        } else {
            allScores = admissionScoreRepository.findByDistrictNameAndYearAfter(request.getDistrictName(), 2023);
            if (request.getJuniorHighName() != null && !request.getJuniorHighName().isEmpty()) {
                List<AdmissionScore> schoolQuotaScores = admissionScoreRepository
                        .findByDistrictNameAndBatchTypeAndJuniorHighNameAndYearAfter(
                                request.getDistrictName(), "名额分配到校", request.getJuniorHighName(), 2023);
                allScores.addAll(schoolQuotaScores);
            }
        }

        final BigDecimal studentScore = request.getScore();
        Map<String, List<SchoolDTO>> results = new LinkedHashMap<>();

        for (AdmissionScore score : allScores) {
            if (studentScore != null && score.getScore() != null && score.getScore().compareTo(studentScore) <= 0) {
                String batchType = score.getBatchType();
                results.computeIfAbsent(batchType, k -> new ArrayList<>()).add(toDTO(score));
            }
        }

        return results.entrySet().stream()
                .sorted(Comparator.comparingInt(e -> BATCH_ORDER.indexOf(e.getKey())))
                .flatMap(e -> e.getValue().stream())
                .collect(Collectors.toList());
    }

    public List<SchoolDTO> querySchoolsByScoreRange(SchoolQueryByRangeRequest request) {
        BigDecimal scoreMin = BigDecimal.valueOf(request.getScoreMin());
        BigDecimal scoreMax = BigDecimal.valueOf(request.getScoreMax());
        String batchType = request.getBatchType();

        List<AdmissionScore> allScores;
        if (request.getYear() != null) {
            allScores = admissionScoreRepository.findByDistrictNameAndYearAndScoreRange(
                    request.getDistrictName(), request.getYear(), scoreMin, scoreMax, batchType);
            if (request.getJuniorHighName() != null && !request.getJuniorHighName().isEmpty()) {
                List<AdmissionScore> schoolQuotaScores = admissionScoreRepository
                        .findByDistrictNameAndBatchTypeAndJuniorHighNameAndYear(
                                request.getDistrictName(), "名额分配到校", request.getJuniorHighName(), request.getYear());
                schoolQuotaScores = schoolQuotaScores.stream()
                        .filter(s -> s.getScore() != null
                                && s.getScore().compareTo(scoreMin) >= 0
                                && s.getScore().compareTo(scoreMax) <= 0)
                        .collect(Collectors.toList());
                allScores.addAll(schoolQuotaScores);
            }
        } else {
            Integer startYear = 2023;
            allScores = admissionScoreRepository.findByDistrictNameAndScoreRange(
                    request.getDistrictName(), startYear, scoreMin, scoreMax, batchType);
            if (request.getJuniorHighName() != null && !request.getJuniorHighName().isEmpty()) {
                List<AdmissionScore> schoolQuotaScores = admissionScoreRepository
                        .findByDistrictNameAndBatchTypeAndJuniorHighNameAndYearAfter(
                                request.getDistrictName(), "名额分配到校", request.getJuniorHighName(), startYear);
                schoolQuotaScores = schoolQuotaScores.stream()
                        .filter(s -> s.getScore() != null
                                && s.getScore().compareTo(scoreMin) >= 0
                                && s.getScore().compareTo(scoreMax) <= 0)
                        .collect(Collectors.toList());
                allScores.addAll(schoolQuotaScores);
            }
        }

        return allScores.stream()
                .sorted(Comparator
                        .comparing((AdmissionScore s) -> BATCH_ORDER.indexOf(s.getBatchType()))
                        .thenComparing(AdmissionScore::getYear, Comparator.reverseOrder()))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<SchoolInfoDTO> querySchools(SchoolListQueryRequest request) {
        List<School> schools;

        if (request.getSchoolType() != null && request.getDistrictName() != null) {
            schools = schoolRepository.findBySchoolTypeAndDistrictName(
                    request.getSchoolType(), request.getDistrictName());
        } else if (request.getSchoolType() != null) {
            schools = schoolRepository.findBySchoolType(request.getSchoolType());
        } else if (request.getDistrictName() != null) {
            schools = schoolRepository.findByDistrictName(request.getDistrictName());
        } else {
            schools = schoolRepository.findAll();
        }

        return schools.stream()
                .filter(s -> request.getSchoolCategory() == null ||
                        request.getSchoolCategory().equals(s.getSchoolCategory()))
                .filter(s -> request.getCollegeExitLevel() == null ||
                        request.getCollegeExitLevel().equals(s.getCollegeExitLevel()))
                .map(this::toSchoolInfoDTO)
                .collect(Collectors.toList());
    }

    private SchoolDTO toDTO(AdmissionScore score) {
        SchoolDTO dto = new SchoolDTO();
        dto.setSchoolName(score.getSchoolName());
        dto.setDistrictName(score.getDistrictName());
        dto.setBatchType(score.getBatchType());
        dto.setYear(score.getYear());
        dto.setScore(score.getScore());
        dto.setJuniorHighName(score.getJuniorHighName());
        return dto;
    }

    private SchoolInfoDTO toSchoolInfoDTO(School school) {
        SchoolInfoDTO dto = new SchoolInfoDTO();
        dto.setId(school.getId());
        dto.setSchoolName(school.getSchoolName());
        dto.setSchoolType(school.getSchoolType());
        dto.setSchoolCategory(school.getSchoolCategory());
        dto.setCollegeExitLevel(school.getCollegeExitLevel());
        dto.setDistrictName(school.getDistrictName());
        return dto;
    }

    public SchoolCompareDTO compareSchools(SchoolCompareRequest request) {
        // 查询学校1的分数（按各自的批次筛选）
        List<AdmissionScore> scores1 = getSchoolScoreHistory(
                request.getSchoolName1(), request.getDistrictName(), request.getYear(), request.getBatchType1());
        // 查询学校2的分数（按各自的批次筛选）
        List<AdmissionScore> scores2 = request.getSchoolName2() != null && !request.getSchoolName2().isEmpty()
                ? getSchoolScoreHistory(request.getSchoolName2(), request.getDistrictName(), request.getYear(), request.getBatchType2())
                : Collections.emptyList();

        List<SchoolCompareDTO.CompareRow> comparison = new ArrayList<>();

        // 按年份聚合两所学校的分数
        Set<Integer> years = new TreeSet<>();
        for (AdmissionScore s : scores1) if (s.getYear() != null) years.add(s.getYear());
        for (AdmissionScore s : scores2) if (s.getYear() != null) years.add(s.getYear());

        for (Integer year : years) {
            SchoolCompareDTO.CompareRow row = new SchoolCompareDTO.CompareRow();
            row.setYear(year);

            // 学校1在该年的分数
            for (AdmissionScore s : scores1) {
                if (year.equals(s.getYear())) {
                    row.setScore1(s.getScore() != null ? s.getScore().doubleValue() : null);
                    break;
                }
            }

            // 学校2在该年的分数
            if (!scores2.isEmpty()) {
                for (AdmissionScore s : scores2) {
                    if (year.equals(s.getYear())) {
                        row.setScore2(s.getScore() != null ? s.getScore().doubleValue() : null);
                        break;
                    }
                }
            }

            // 计算分差
            if (row.getScore1() != null && row.getScore2() != null) {
                row.setDiff(row.getScore1() - row.getScore2());
            }

            comparison.add(row);
        }

        SchoolCompareDTO result = new SchoolCompareDTO();
        result.setSchoolName1(request.getSchoolName1());
        result.setBatchType1(request.getBatchType1());
        result.setSchoolName2(request.getSchoolName2());
        result.setBatchType2(request.getBatchType2());
        result.setComparison(comparison);
        return result;
    }
}