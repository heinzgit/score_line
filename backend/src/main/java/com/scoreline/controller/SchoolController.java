package com.scoreline.controller;

import com.scoreline.dto.*;
import com.scoreline.entity.AdmissionScore;
import com.scoreline.service.SchoolService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schools")
public class SchoolController {

    private final SchoolService schoolService;

    public SchoolController(SchoolService schoolService) {
        this.schoolService = schoolService;
    }

    @GetMapping("/{name}/scores")
    public Result<List<AdmissionScore>> getSchoolScores(
            @PathVariable String name,
            @RequestParam(required = false) String districtName,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String batchType) {
        return Result.success(schoolService.getSchoolScoreHistory(name, districtName, year, batchType));
    }

    @PostMapping("/query")
    public Result<List<SchoolDTO>> queryByScore(@RequestBody SchoolQueryRequest request) {
        return Result.success(schoolService.querySchoolsByScore(request));
    }

    @PostMapping("/query/range")
    public Result<List<SchoolDTO>> queryByScoreRange(@RequestBody SchoolQueryByRangeRequest request) {
        return Result.success(schoolService.querySchoolsByScoreRange(request));
    }

    @PostMapping("/compare")
    public Result<SchoolCompareDTO> compareSchools(@RequestBody SchoolCompareRequest request) {
        return Result.success(schoolService.compareSchools(request));
    }
}
