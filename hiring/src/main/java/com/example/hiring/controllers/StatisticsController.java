package com.example.hiring.controllers;

import com.example.hiring.entities.Candidature;
import com.example.hiring.entities.dto.CandidateStatsDTO;
import com.example.hiring.entities.dto.*;
import com.example.hiring.entities.dto.StatsFilter;
import com.example.hiring.repositories.CandidatureRepository;
import com.example.hiring.services.CandidatureService;
import com.example.hiring.services.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statsService;
    private final CandidatureRepository candidatureRepo;

    @PostMapping("/candidates")
    public List<CandidateStatsDTO> getCandidates(@RequestBody StatsFilter filter) {
        return statsService.getCandidateStats(filter);
    }

    @PostMapping("/jobs")
    public List<JobStatsDTO> getJobStats(@RequestBody StatsFilter filter) {
        return statsService.getJobStats(filter);
    }

    @GetMapping("/funnel")
    public List<FunnelStatsDTO> getFunnel() {
        return statsService.getFunnelStats();
    }

    @GetMapping("/distribution")
    public List<ScoreDistributionDTO> getDistribution() {
        return statsService.getScoreDistribution();
    }

    @GetMapping("/kpis")
    public Map<String, Object> getKPIs() {
        List<Candidature> all = candidatureRepo.findAll();
        long accepted = all.stream().filter(c -> "ACCEPTED".equals(c.getStatus())).count();
        return Map.of(
                "total", all.size(),
                "accepted", accepted,
                "rejected", all.size() - accepted,
                "acceptanceRate", all.isEmpty() ? 0 : (double) accepted / all.size() * 100
        );
    }
}