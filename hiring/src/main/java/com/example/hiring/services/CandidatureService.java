package com.example.hiring.services;

import com.example.hiring.entities.Candidature;
import com.example.hiring.entities.Post;
import com.example.hiring.entities.UserProgress;
import com.example.hiring.entities.Users;
import com.example.hiring.entities.quiz.UserAnswer;
import com.example.hiring.repositories.*;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CandidatureService {

    private final PostRepository postRepository;
    private final CandidatureRepository candidatureRepository;
    private final UserAnswerRepository userAnswerRepository;
    private final UserProgressService userProgressService;
    private final UserRepository userRepository;
    private final EmailServiceImpl emailService;
    private final UserProgressRepository userProgressRepository;
    private final JdbcTemplate jdbcTemplate;

    // ==================================================================
    // APPLY TO POST
    // ==================================================================
    public void postuler(String postId, Users user) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + postId));
        Candidature candidature = Candidature.builder().user(user).status("InProgress").build();
        post.getCondidates().add(candidature);
        postRepository.save(post);
    }

    // ==================================================================
    // AUTO-CREATE CANDIDATURE ON STAGE CHANGE
    // ==================================================================
    public void createOrUpdateCandidature(Users user, String postId, String stage) {
        System.out.println("[CANDIDATURE] Attempting to create/update for user: " + user.getEmail() + " | Stage: " + stage);

        if (postId == null || postId.isBlank()) {
            System.out.println("[CANDIDATURE FAIL] postId is NULL or blank");
            return;
        }

        Optional<Candidature> existing = candidatureRepository.findByUserIdAndPostId(user.getId(), postId);
        Candidature candidature;

        if (existing.isPresent()) {
            candidature = existing.get();
            System.out.println("[CANDIDATURE UPDATE] Found existing ID: " + candidature.getId());
        } else {
            candidature = new Candidature();
            candidature.setUser(user);
            candidature.setUserId(user.getId());
            candidature.setPostId(postId);
            candidature.setQuizScore(0);
            candidature.setTotalQuizScore(0);
            candidature.setStartTime(LocalDateTime.now());
            candidature.setEndTime(LocalDateTime.now());
            candidature.setDurationSeconds(0);
            candidature.setTargetAchievement(0);
            candidature.setDateOfTest(LocalDate.now());
            System.out.println("[CANDIDATURE CREATE] New for user: " + user.getEmail());
        }

        // === SET STATUS ===
        if ("QUIZ_ACCEPTED".equals(stage)) {
            candidature.setStatus("INVITED");
        } else if ("QUIZ_PASSED".equals(stage)) {
            candidature.setStatus("PASSED");
        } else if ("ENTRETIEN".equals(stage)) {
            candidature.setStatus("INTERVIEW_SCHEDULED");
        }

        // === SET ATS SCORE FROM MYSQL ===
        try {
            Double atsScore = jdbcTemplate.queryForObject(
                    "SELECT match_score FROM ats_matches WHERE user_id = ? AND post_id = ?",
                    Double.class,
                    user.getId(),
                    postId
            );
            candidature.setAtsScore(atsScore != null ? atsScore : 0.0);
            System.out.println("[ATS SCORE] From MySQL: " + candidature.getAtsScore() + "%");
        } catch (Exception e) {
            candidature.setAtsScore(0.0);
            System.out.println("[ATS SCORE] Not found in MySQL → 0.0");
        }

        try {
            Candidature saved = candidatureRepository.save(candidature);
            System.out.println("[CANDIDATURE SUCCESS] Saved ID: " + saved.getId() +
                    " | Status: " + saved.getStatus() +
                    " | ATS: " + saved.getAtsScore() +
                    " | Stage: " + stage);
        } catch (Exception e) {
            System.out.println("[CANDIDATURE FAIL] Save error: " + e.getMessage());
        }
    }

    // ==================================================================
    // QUIZ SUBMIT → ONLY UPDATE QUIZ DATA (NO CANDIDATURE)
    // ==================================================================
    public void processQuizResult(UserAnswer userAnswer, Users user) {
        String postId = userAnswer.getPostId();
        if (postId == null || postId.isBlank()) {
            System.out.println("[QUIZ FAIL] postId missing in UserAnswer");
            return;
        }

        int userScore = userAnswer.getScore();
        String[] parts = userAnswer.getScoreDescription().split(" / ");
        int totalScore = Integer.parseInt(parts[1]);

        Optional<Candidature> candOpt = candidatureRepository.findByUserIdAndPostId(user.getId(), postId);
        if (candOpt.isEmpty()) {
            System.out.println("[QUIZ FAIL] No candidature exists for user: " + user.getId() + " | postId: " + postId);
            return;
        }

        Candidature candidature = candOpt.get();
        candidature.setQuizScore(userScore);
        candidature.setTotalQuizScore(totalScore);
        candidature.setEndTime(userAnswer.getDateDePassage());

        // CALCULATE DURATION
        LocalDateTime startTime = candidature.getStartTime();
        LocalDateTime endTime = userAnswer.getDateDePassage();
        if (startTime != null && endTime != null) {
            long seconds = Duration.between(startTime, endTime).getSeconds();
            candidature.setDurationSeconds(seconds);
            System.out.println("[QUIZ DURATION] " + seconds + " seconds");
        }

        try {
            candidatureRepository.save(candidature);
            System.out.println("[QUIZ SUCCESS] Updated candidature ID: " + candidature.getId() +
                    " | Score: " + userScore + "/" + totalScore +
                    " | Duration: " + candidature.getDurationSeconds() + "s");
        } catch (Exception e) {
            System.out.println("[QUIZ FAIL] Save error: " + e.getMessage());
        }
    }

    // ==================================================================
    // ADMIN DASHBOARD – SINGLE POST
    // ==================================================================
    public List<Candidature> getPassedByPost(String postId) {
        System.out.println("\n=== ADMIN DASHBOARD – POST ID: " + postId + " ===");
        List<Users> appliedUsers = userRepository.findByPostId(postId);
        System.out.println("Users applied: " + appliedUsers.size());

        List<Candidature> allCandidatures = candidatureRepository.findByPostId(postId);
        System.out.println("Candidatures in DB: " + allCandidatures.size());

        List<Candidature> result = new ArrayList<>();
        Map<Integer, Candidature> candMap = new HashMap<>();
        allCandidatures.forEach(c -> candMap.put(c.getUserId(), c));

        // ALLOWED STAGES: QUIZ_ACCEPTED, QUIZ_PASSED, ENTRETIEN
        Set<String> allowedStages = Set.of("QUIZ_ACCEPTED", "QUIZ_PASSED", "ENTRETIEN");

        for (Users u : appliedUsers) {
            String stage = userProgressRepository.findByUserId(u.getId())
                    .map(UserProgress::getStage)
                    .orElse("NO_PROGRESS");

            boolean allowed = allowedStages.contains(stage);
            String reason = allowed ? "INCLUDED" : "EXCLUDED (stage: " + stage + ")";

            UserAnswer ua = userAnswerRepository.findByUserIdAndPostId(u.getId(), postId).orElse(null);
            String quizInfo = ua != null
                    ? ua.getScore() + "/" + extractTotal(ua) + " @ " + ua.getDateDePassage()
                    : "NO QUIZ";

            System.out.println(String.format(
                    "%-4d | %-30s | Quiz: %-25s | Stage: %-15s | %s",
                    u.getId(), u.getEmail(), quizInfo, stage, reason
            ));

            if (allowed && candMap.containsKey(u.getId())) {
                result.add(candMap.get(u.getId()));
            }
        }

        System.out.println("Final candidates shown: " + result.size() + "\n");
        return result;
    }

    private int extractTotal(UserAnswer ua) {
        try {
            return Integer.parseInt(ua.getScoreDescription().split(" / ")[1]);
        } catch (Exception e) {
            return 0;
        }
    }

    // ==================================================================
    // UPDATE CANDIDATURE STATUS (ACCEPT / REJECT)
    // ==================================================================
    public Candidature updateStatus(String id, String status, LocalDateTime interviewDateTime) throws MessagingException {
        Candidature c = candidatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidature not found"));

        Users user = c.getUser();
        if (user == null) {
            user = userRepository.findById(c.getUserId()).orElseThrow();
            c.setUser(user);
        }

        c.setStatus(status);
        if ("ACCEPTED".equals(status)) {
            c.setInterviewDateTime(interviewDateTime);
            emailService.sendInterviewEmail(user, c);
            userProgressService.updateProgress(user, "ENTRETIEN");
        } else if ("REJECTED".equals(status)) {
            emailService.sendRejectionEmail(user, c);
        }

        return candidatureRepository.save(c);
    }


    // ADMIN DASHBOARD – ALL POSTS WITH CANDIDATES
    public Map<String, List<Candidature>> getAllPassedByPosts() {
        System.out.println("\n=== ADMIN DASHBOARD – ALL POSTS ===");

        List<Post> allPosts = postRepository.findAll();
        System.out.println("Total posts found: " + allPosts.size());

        Map<String, List<Candidature>> result = new HashMap<>();

        for (Post post : allPosts) {
            String postId = post.getId();
            System.out.println("\n--- Processing Post: " + postId + " ---");

            List<Candidature> candidates = getPassedByPost(postId);

            if (!candidates.isEmpty()) {
                result.put(postId, candidates);
                System.out.println("Candidates for post " + postId + ": " + candidates.size());
            } else {
                System.out.println("No candidates for post " + postId);
            }
        }

        System.out.println("Posts with candidates: " + result.size() + "\n");
        return result;
    }
}