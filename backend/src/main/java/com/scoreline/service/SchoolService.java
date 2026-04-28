package com.scoreline.service;

import com.scoreline.dto.SchoolDTO;
import com.scoreline.dto.SchoolQueryRequest;
import com.scoreline.dto.SchoolQueryByRangeRequest;
import com.scoreline.entity.AdmissionScore;
import com.scoreline.repository.AdmissionScoreRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SchoolService {

    private final AdmissionScoreRepository admissionScoreRepository;
    private static final List<String> BATCH_ORDER = Arrays.asList("名额分配到区", "名额分配到校", "平行志愿");

    public SchoolService(AdmissionScoreRepository admissionScoreRepository) {
        this.admissionScoreRepository = admissionScoreRepository;
    }

    public List<AdmissionScore> getSchoolScoreHistory(String schoolName) {
        String pattern = schoolName.endsWith("*")
                ? schoolName.substring(0, schoolName.length() - 1) + "%"
                : schoolName + "%";
        List<AdmissionScore> scores = admissionScoreRepository.findBySchoolNameLike(pattern);
        return scores.stream()
                .sorted(Comparator
                        .comparing((AdmissionScore s) -> BATCH_ORDER.indexOf(s.getBatchType()))
                        .thenComparing(AdmissionScore::getYear, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    public List<SchoolDTO> querySchoolsByScore(SchoolQueryRequest request) {
        Integer startYear = request.getYear() != null ? request.getYear() - 3 : 2023;
        List<AdmissionScore> allScores = admissionScoreRepository.findByDistrictNameAndYearAfter(
                request.getDistrictName(), startYear);

        if (request.getJuniorHighName() != null && !request.getJuniorHighName().isEmpty()) {
            List<AdmissionScore> schoolQuotaScores = admissionScoreRepository
                    .findByDistrictNameAndBatchTypeAndJuniorHighNameAndYearAfter(
                            request.getDistrictName(), "名额分配到校", request.getJuniorHighName(), startYear);
            allScores.addAll(schoolQuotaScores);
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
        Integer startYear = request.getYear() != null ? request.getYear() - 3 : 2023;
        List<AdmissionScore> allScores = admissionScoreRepository.findByDistrictNameAndScoreRange(
                request.getDistrictName(), startYear,
                BigDecimal.valueOf(request.getScoreMin()),
                BigDecimal.valueOf(request.getScoreMax()));

        if (request.getJuniorHighName() != null && !request.getJuniorHighName().isEmpty()) {
            List<AdmissionScore> schoolQuotaScores = admissionScoreRepository
                    .findByDistrictNameAndBatchTypeAndJuniorHighNameAndYearAfter(
                            request.getDistrictName(), "名额分配到校", request.getJuniorHighName(), startYear);
            allScores.addAll(schoolQuotaScores);
        }

        return allScores.stream()
                .sorted(Comparator
                        .comparing((AdmissionScore s) -> BATCH_ORDER.indexOf(s.getBatchType()))
                        .thenComparing(AdmissionScore::getYear, Comparator.reverseOrder()))
                .map(this::toDTO)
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
}
