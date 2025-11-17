// src/main/java/com/example/hiring/statistics/service/StatisticsService.java
package com.example.hiring.services;

import com.example.hiring.entities.*;
import com.example.hiring.entities.dto.*;
import com.example.hiring.repositories.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final CandidatureRepository candidatureRepo;
    private final PostRepository postRepo;
    private final UserRepository usersRepo;
    private final CvDataRepository cvDataRepo;
    private final UserProgressRepository progressRepo;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 1. ALL CANDIDATES WITH FULL STATS
    public List<CandidateStatsDTO> getCandidateStats(StatsFilter filter) {
        List<Candidature> cands = candidatureRepo.findAllWithDetails(
                filter.postIds() == null,
                filter.fromDate() == null || filter.toDate() == null,
                filter.postIds() != null ? filter.postIds() : List.of(),
                filter.fromDate(),
                filter.toDate(),
                filter.statuses() != null ? filter.statuses() : List.of()
        );

        Set<String> postIds = cands.stream().map(Candidature::getPostId).collect(Collectors.toSet());
        Set<Integer> userIds = cands.stream().map(Candidature::getUserId).collect(Collectors.toSet());

        Map<String, Post> postMap = postRepo.findAllById(postIds).stream()
                .collect(Collectors.toMap(Post::getId, p -> p));

        Map<Integer, Users> userMap = usersRepo.findAllById(userIds).stream()
                .collect(Collectors.toMap(Users::getId, u -> u));

        Map<Integer, CvData> cvMap = cvDataRepo.findByUserIdIn(new ArrayList<>(userIds)).stream()
                .collect(Collectors.toMap(cv -> cv.getUser().getId(), cv -> cv));

        Map<Integer, UserProgress> progressMap = progressRepo.findByUserIdIn(new ArrayList<>(userIds)).stream()
                .collect(Collectors.toMap(up -> up.getUser().getId(), up -> up));

        return cands.stream().map(c -> {
            Users user = userMap.get(c.getUserId());
            Post post = postMap.get(c.getPostId());
            CvData cv = cvMap.get(c.getUserId());
            UserProgress progress = progressMap.get(c.getUserId());

            double quizPct = c.getTotalQuizScore() == 0 ? 0 :
                    (c.getQuizScore() * 100.0 / c.getTotalQuizScore());

            List<String> skills = cv != null && cv.getSkills() != null
                    ? parseJsonList(cv.getSkills())
                    : List.of();

            return new CandidateStatsDTO(
                    user.getId().toString(),
                    user.getFirstName() + " " + user.getLastName(),
                    user.getEmail(),
                    post != null ? post.getTitle() : "Unknown",
                    c.getStatus(),
                    c.getQuizScore(),
                    c.getTotalQuizScore(),
                    quizPct,
                    c.getAtsScore(),
                    c.getDurationSeconds(),
                    c.getTargetAchievement(),
                    progress != null ? progress.getStage() : "UNKNOWN",
                    progress != null ? progress.getPoints() : 0,
                    c.getStartTime(),
                    c.getInterviewDateTime(),
                    cv != null && cv.isIsValidated(),
                    skills
            );
        }).toList();
    }

    // 2. PER-JOB STATS
    public List<JobStatsDTO> getJobStats(StatsFilter filter) {
        List<Post> posts = postRepo.findAll();
        if (filter.postIds() != null && !filter.postIds().isEmpty()) {
            posts = posts.stream().filter(p -> filter.postIds().contains(p.getId())).toList();
        }

        return posts.stream().map(post -> {
            List<Candidature> cands = candidatureRepo.findByPostId(post.getId());
            long accepted = cands.stream().filter(c -> "ACCEPTED".equals(c.getStatus())).count();
            long rejected = cands.stream().filter(c -> "REJECTED".equals(c.getStatus())).count();

            double avgQuiz = cands.stream()
                    .filter(c -> c.getTotalQuizScore() > 0)
                    .mapToDouble(c -> c.getQuizScore() * 100.0 / c.getTotalQuizScore())
                    .average().orElse(0.0);

            double avgAts = cands.stream().mapToDouble(Candidature::getAtsScore).average().orElse(0.0);

            double avgTTH = cands.stream()
                    .filter(c -> c.getInterviewDateTime() != null && c.getStartTime() != null)
                    .mapToDouble(c -> Duration.between(c.getStartTime(), c.getInterviewDateTime()).toDays())
                    .average().orElse(0.0);

            return new JobStatsDTO(
                    post.getId(),
                    post.getTitle(),
                    post.getContractType(),
                    cands.size(),
                    (int) accepted,
                    (int) rejected,
                    cands.isEmpty() ? 0 : (double) accepted / cands.size() * 100,
                    avgQuiz,
                    avgAts,
                    avgTTH,
                    post.getNbrOpenPost()
            );
        }).toList();
    }

    // 3. FUNNEL
    public List<FunnelStatsDTO> getFunnelStats() {
        Map<String, Long> stageCount = progressRepo.findAll().stream()
                .collect(Collectors.groupingBy(up -> up.getStage(), Collectors.counting()));

        List<String> stages = List.of("REGISTERED", "CV_UPLOADED", "CV_VERIFIED",
                "QUIZ_ACCEPTED", "QUIZ_PASSED", "ENTRETIEN", "HIRED");

        long total = stageCount.getOrDefault("REGISTERED", 0L);
        List<FunnelStatsDTO> result = new ArrayList<>();
        long prev = 0;

        for (String stage : stages) {
            long count = stageCount.getOrDefault(stage, 0L);
            double fromPrev = prev == 0 ? 100 : count * 100.0 / prev;
            double fromTotal = total == 0 ? 0 : count * 100.0 / total;
            result.add(new FunnelStatsDTO(stage, (int) count, fromPrev, fromTotal));
            prev = count;
        }
        return result;
    }

    // 4. SCORE DISTRIBUTION
    public List<ScoreDistributionDTO> getScoreDistribution() {
        List<Candidature> cands = candidatureRepo.findAll();

        Map<String, Long> quizMap = new HashMap<>();
        Map<String, Long> atsMap = new HashMap<>();
        Map<String, Long> acceptedMap = new HashMap<>();

        for (Candidature c : cands) {
            double quizPct = c.getTotalQuizScore() == 0 ? 0 : c.getQuizScore() * 100.0 / c.getTotalQuizScore();
            String quizRange = bucket(quizPct);
            String atsRange = bucket(c.getAtsScore());

            quizMap.merge(quizRange, 1L, Long::sum);
            atsMap.merge(atsRange, 1L, Long::sum);

            if ("ACCEPTED".equals(c.getStatus())) {
                acceptedMap.merge(quizRange + "|" + atsRange, 1L, Long::sum);
            }
        }

        return List.of("0-20%", "20-40%", "40-60%", "60-80%", "80-100%").stream()
                .map(range -> new ScoreDistributionDTO(
                        range,
                        Math.toIntExact(quizMap.getOrDefault(range, 0L)),
                        Math.toIntExact(atsMap.getOrDefault(range, 0L)),
                        0 // filled in frontend heatmap
                ))
                .toList();
    }

    private String bucket(double value) {
        int b = (int) (value / 20);
        return (b * 20) + "-" + Math.min(100, (b + 1) * 20) + "%";
    }

    private List<String> parseJsonList(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}