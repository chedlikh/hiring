package com.example.hiring.services;

import com.example.hiring.entities.AtsMatch;
import com.example.hiring.entities.CvData;
import com.example.hiring.entities.Post;
import com.example.hiring.entities.Users;
import com.example.hiring.repositories.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AtsService {

    private final CvDataRepository cvDataRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final AtsMatchRepository atsMatchRepository;
    private final ObjectMapper objectMapper;
    private final JavaMailSender mailSender;
    private final UserProgressService userProgressService;

    private static final double SKILL_WEIGHT = 0.5;
    private static final double EXPERIENCE_WEIGHT = 0.35;
    private static final double EDUCATION_WEIGHT = 0.15;
    private static final double MATCH_THRESHOLD = 30.0;

    private static final Set<String> stopWords = new HashSet<>(Arrays.asList(
            "de", "et", "la", "le", "les", "un", "une", "pour", "dans", "avec", "sur", "en", "à",
            "nous", "recrutons", "obligatoire", "candidat", "doit", "est", "responsabilités"
    ));

    public List<AtsMatch> findAll() {
        return atsMatchRepository.findAll();
    }

    public Optional<AtsMatch> findById(Integer id) {
        return atsMatchRepository.findById(id);
    }

    public List<AtsMatch> findByUserId(Integer userId) {
        return atsMatchRepository.findByUserId(userId);
    }

    public List<AtsMatchResult> compareCvToPost(Integer userId) {
        Users candidate = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        String postId = candidate.getPostId();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + postId));
        List<AtsMatchResult> results = new ArrayList<>();

        // Check if an AtsMatch already exists for this user and post
        Optional<AtsMatch> existingMatch = atsMatchRepository.findByUserIdAndPostId(userId, postId);
        if (existingMatch.isPresent()) {
            AtsMatch atsMatch = existingMatch.get();
            Map<String, Object> matchDetails;
            try {
                matchDetails = objectMapper.readValue(atsMatch.getMatchDetails(), new TypeReference<Map<String, Object>>(){});
            } catch (Exception e) {
                matchDetails = new HashMap<>();
                matchDetails.put("error", "Failed to parse match details");
            }
            results.add(new AtsMatchResult(
                    atsMatch.getUser().getId(),
                    atsMatch.getUser().getFirstName() + " " + atsMatch.getUser().getLastName(),
                    atsMatch.getMatchScore(),
                    matchDetails
            ));
        } else {
            CvData cvData = cvDataRepository.findByUser(candidate);
            if (cvData != null && cvData.isIsValidated()) {
                double matchScore = calculateMatchScore(cvData, post);
                Map<String, Object> matchDetails = getMatchDetails(cvData, post);

                AtsMatch atsMatch = new AtsMatch();
                atsMatch.setUser(candidate);
                atsMatch.setPostId(postId);
                atsMatch.setMatchScore(matchScore);
                try {
                    atsMatch.setMatchDetails(objectMapper.writeValueAsString(matchDetails));
                } catch (Exception e) {
                    atsMatch.setMatchDetails("{\"error\": \"Failed to serialize match details\"}");
                }
                atsMatchRepository.save(atsMatch);

                // Update progress and send email if match score exceeds threshold
                if (matchScore >= MATCH_THRESHOLD) {
                    userProgressService.updateProgress(candidate, "QUIZ_ACCEPTED");
                    try {
                        sendQuizInvitationEmail(candidate, post, matchScore);
                    } catch (MessagingException e) {
                        System.err.println("Failed to send quiz invitation email to " + candidate.getEmail() + ": " + e.getMessage());
                    }
                }

                results.add(new AtsMatchResult(
                        candidate.getId(),
                        candidate.getFirstName() + " " + candidate.getLastName(),
                        matchScore,
                        matchDetails
                ));
            }
        }
        results.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));
        return results;
    }

    public List<AtsMatchResult> compareCvsToPostByPostId(String postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + postId));
        List<Users> candidates = userRepository.findByPostId(postId);
        List<AtsMatchResult> results = new ArrayList<>();
        int newScoresCount = 0;
        int existingScoresCount = 0;

        for (Users candidate : candidates) {
            // Check if an AtsMatch already exists for this user and post
            Optional<AtsMatch> existingMatch = atsMatchRepository.findByUserIdAndPostId(candidate.getId(), postId);
            if (existingMatch.isPresent()) {
                existingScoresCount++;
                AtsMatch atsMatch = existingMatch.get();
                Map<String, Object> matchDetails;
                try {
                    matchDetails = objectMapper.readValue(atsMatch.getMatchDetails(), new TypeReference<Map<String, Object>>(){});
                } catch (Exception e) {
                    matchDetails = new HashMap<>();
                    matchDetails.put("error", "Failed to parse match details");
                }
                results.add(new AtsMatchResult(
                        atsMatch.getUser().getId(),
                        atsMatch.getUser().getFirstName() + " " + atsMatch.getUser().getLastName(),
                        atsMatch.getMatchScore(),
                        matchDetails
                ));
            } else {
                CvData cvData = cvDataRepository.findByUser(candidate);
                if (cvData != null && cvData.isIsValidated()) {
                    newScoresCount++;
                    double matchScore = calculateMatchScore(cvData, post);
                    Map<String, Object> matchDetails = getMatchDetails(cvData, post);

                    AtsMatch atsMatch = new AtsMatch();
                    atsMatch.setUser(candidate);
                    atsMatch.setPostId(postId);
                    atsMatch.setMatchScore(matchScore);
                    try {
                        atsMatch.setMatchDetails(objectMapper.writeValueAsString(matchDetails));
                    } catch (Exception e) {
                        atsMatch.setMatchDetails("{\"error\": \"Failed to serialize match details\"}");
                    }
                    atsMatchRepository.save(atsMatch);

                    // Update progress and send email if match score exceeds threshold
                    if (matchScore >= MATCH_THRESHOLD) {
                        userProgressService.updateProgress(candidate, "QUIZ_ACCEPTED");
                        try {
                            sendQuizInvitationEmail(candidate, post, matchScore);
                        } catch (MessagingException e) {
                            System.err.println("Failed to send quiz invitation email to " + candidate.getEmail() + ": " + e.getMessage());
                        }
                    }

                    results.add(new AtsMatchResult(
                            candidate.getId(),
                            candidate.getFirstName() + " " + candidate.getLastName(),
                            matchScore,
                            matchDetails
                    ));
                }
            }
        }

        // Log the statistics
        System.out.println("ATS Processing for Post ID: " + postId);
        System.out.println("Total users associated with the post: " + candidates.size());
        System.out.println("Users with new ATS scores: " + newScoresCount);
        System.out.println("Users with existing ATS scores: " + existingScoresCount);

        results.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));
        return results;
    }

    public List<AtsMatchResult> getAtsResultsByPostId(String postId) {
        List<AtsMatch> atsMatches = atsMatchRepository.findByPostId(postId);
        return atsMatches.stream()
                .map(atsMatch -> {
                    Map<String, Object> matchDetails;
                    try {
                        matchDetails = objectMapper.readValue(atsMatch.getMatchDetails(), new TypeReference<Map<String, Object>>(){});
                    } catch (Exception e) {
                        matchDetails = new HashMap<>();
                        matchDetails.put("error", "Failed to parse match details");
                    }
                    return new AtsMatchResult(
                            atsMatch.getUser().getId(),
                            atsMatch.getUser().getFirstName() + " " + atsMatch.getUser().getLastName(),
                            atsMatch.getMatchScore(),
                            matchDetails
                    );
                })
                .sorted((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()))
                .collect(Collectors.toList());
    }

    private void sendQuizInvitationEmail(Users candidate, Post post, double matchScore) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        String postName = post.getTitle() != null ? post.getTitle() : post.getTitle() != null ? post.getTitle() : "the position";
        helper.setTo(candidate.getEmail());
        helper.setFrom("no-reply@company.com");
        helper.setSubject("Invitation to Quiz for " + postName);
        helper.setText(
                "<html>" +
                        "<body>" +
                        "<p>Dear " + candidate.getFirstName() + " " + candidate.getLastName() + ",</p>" +
                        "<p>We are pleased to inform you that your application for the position of <strong>" + postName + "</strong> has been evaluated with a match score of " + String.format("%.2f", matchScore) + "%. Based on this assessment, you have been selected to proceed to the next stage of our hiring process.</p>" +
                        "<p>You are invited to take an online quiz to further evaluate your qualifications. Please follow the instructions provided by our HR team to access the quiz. [Insert quiz link or instructions here, e.g., contact HR at hr@company.com for details.]</p>" +
                        "<p>We appreciate your interest in joining our team and look forward to your participation in the quiz.</p>" +
                        "<p>Best regards,<br>" +
                        "The Hiring Team<br>" +
                        "Company Name</p>" +
                        "</body>" +
                        "</html>",
                true
        );

        mailSender.send(message);
        System.out.println("Quiz invitation email sent to: " + candidate.getEmail());
    }

    private double calculateMatchScore(CvData cvData, Post post) {
        double skillScore = calculateSkillMatch(cvData, post);
        double experienceScore = calculateExperienceMatch(cvData, post);
        double educationScore = calculateEducationMatch(cvData, post);
        double total = (skillScore * SKILL_WEIGHT) + (experienceScore * EXPERIENCE_WEIGHT) + (educationScore * EDUCATION_WEIGHT);
        System.out.println("Skill Score: " + skillScore + "%, Experience Score: " + experienceScore + "%, Education Score: " + educationScore + "%, Total: " + total + "%");
        return total;
    }

    private double calculateSkillMatch(CvData cvData, Post post) {
        try {
            String cvSkillsText = String.join(" ", objectMapper.readValue(cvData.getSkills(), new TypeReference<List<String>>(){}));
            String postText = (post.getDescription() != null ? post.getDescription() : "") + " " +
                    (post.getResponsabilites() != null ? String.join(" ", post.getResponsabilites()) : "");
            Set<String> cvKeywords = extractKeywords(cvSkillsText);
            Set<String> postKeywords = extractKeywords(postText);
            if (postKeywords.isEmpty()) return 0.0;
            long matchedKeywords = cvKeywords.stream().filter(postKeywords::contains).count();
            double score = postKeywords.isEmpty() ? 0 : Math.min(((double) matchedKeywords / Math.min(postKeywords.size(), 12)) * 100, 100);
            System.out.println("Skill Match: " + matchedKeywords + "/" + Math.min(postKeywords.size(), 12) + " = " + score + "%");
            return score;
        } catch (Exception e) {
            return 0.0;
        }
    }

    private double calculateExperienceMatch(CvData cvData, Post post) {
        try {
            List<Map<String, String>> cvExperiences = objectMapper.readValue(cvData.getExperiences(), new TypeReference<List<Map<String, String>>>(){});
            String postText = (post.getDescription() != null ? post.getDescription() : "") + " " +
                    (post.getResponsabilites() != null ? String.join(" ", post.getResponsabilites()) : "");
            Set<String> postKeywords = extractKeywords(postText);
            if (postKeywords.isEmpty() || cvExperiences.isEmpty()) return 0.0;
            double totalScore = 0.0;
            for (Map<String, String> experience : cvExperiences) {
                String expText = experience.getOrDefault("description", "");
                Set<String> expKeywords = extractKeywords(expText);
                long matchedKeywords = expKeywords.stream().filter(postKeywords::contains).count();
                double score = postKeywords.isEmpty() ? 0 : Math.min(((double) matchedKeywords / Math.min(postKeywords.size(), 12)) * 100, 100);
                totalScore += score;
                System.out.println("Exp Match: " + matchedKeywords + "/" + Math.min(postKeywords.size(), 12) + " = " + score + "%");
            }
            double avgScore = totalScore / cvExperiences.size();
            System.out.println("Avg Exp Score: " + avgScore + "%");
            return avgScore;
        } catch (Exception e) {
            return 0.0;
        }
    }

    private double calculateEducationMatch(CvData cvData, Post post) {
        try {
            List<Map<String, String>> cvEducation = objectMapper.readValue(cvData.getEducation(), new TypeReference<List<Map<String, String>>>(){});
            String postText = post.getDescription() != null ? post.getDescription() : "";
            Set<String> postKeywords = extractKeywords(postText).stream()
                    .filter(k -> Arrays.asList("licence", "master", "informatique", "genie", "ingenierie", "logiciel").contains(k))
                    .collect(Collectors.toSet());
            if (postKeywords.isEmpty() || cvEducation.isEmpty()) return 0.0;
            long matchedDegrees = cvEducation.stream()
                    .map(edu -> edu.getOrDefault("degree", ""))
                    .map(this::extractKeywords)
                    .flatMap(Set::stream)
                    .filter(postKeywords::contains)
                    .count();
            double score = postKeywords.isEmpty() ? 0 : ((double) matchedDegrees / postKeywords.size()) * 100;
            System.out.println("Edu Match: " + matchedDegrees + "/" + postKeywords.size() + " = " + score + "%");
            return score;
        } catch (Exception e) {
            return 0.0;
        }
    }

    private Set<String> extractKeywords(String text) {
        Set<String> keywords = new HashSet<>();
        if (text == null || text.trim().isEmpty()) return keywords;
        String[] words = text.toLowerCase().split("[\\s,]+");
        for (int i = 0; i < words.length; i++) {
            if (words[i].length() > 2 && !stopWords.contains(words[i])) {
                keywords.add(words[i]);
                // Check for 2-word phrases
                if (i < words.length - 1 && !stopWords.contains(words[i + 1]) && words[i + 1].length() > 2) {
                    String phrase = words[i] + " " + words[i + 1];
                    keywords.add(phrase);
                    i++; // Skip the next word to avoid overlap
                }
            }
        }
        return keywords;
    }

    private Map<String, Object> getMatchDetails(CvData cvData, Post post) {
        Map<String, Object> details = new HashMap<>();
        try {
            details.put("skills", objectMapper.readValue(cvData.getSkills(), new TypeReference<List<String>>(){}));
            details.put("matchedSkills", new ArrayList<>(extractKeywords(
                    (post.getDescription() != null ? post.getDescription() : "") + " " +
                            (post.getResponsabilites() != null ? String.join(" ", post.getResponsabilites()) : "")
            )));
            details.put("experiences", objectMapper.readValue(cvData.getExperiences(), new TypeReference<List<Map<String, String>>>(){}));
            details.put("education", objectMapper.readValue(cvData.getEducation(), new TypeReference<List<Map<String, String>>>(){}));
        } catch (Exception e) {
            details.put("error", "Error parsing CV data: " + e.getMessage());
        }
        return details;
    }
    public static class AtsMatchResult {
        private Integer userId;
        private String candidateName;
        private double matchScore;
        private Map<String, Object> matchDetails;

        public AtsMatchResult(Integer userId, String candidateName, double matchScore, Map<String, Object> matchDetails) {
            this.userId = userId;
            this.candidateName = candidateName;
            this.matchScore = matchScore;
            this.matchDetails = matchDetails;
        }

        // Getters and Setters
        public Integer getUserId() { return userId; }
        public void setUserId(Integer userId) { this.userId = userId; }
        public String getCandidateName() { return candidateName; }
        public void setCandidateName(String candidateName) { this.candidateName = candidateName; }
        public double getMatchScore() { return matchScore; }
        public void setMatchScore(double matchScore) { this.matchScore = matchScore; }
        public Map<String, Object> getMatchDetails() { return matchDetails; }
        public void setMatchDetails(Map<String, Object> matchDetails) { this.matchDetails = matchDetails; }
    }

    public void processCvValidation(Users user, CvData cvData) {
        if (cvData != null && !cvData.isIsValidated()) {
            userProgressService.updateProgress(user, "CV_UPLOADED");
        } else if (cvData != null && cvData.isIsValidated()) {
            userProgressService.updateProgress(user, "CV_VERIFIED");
        }
    }
}