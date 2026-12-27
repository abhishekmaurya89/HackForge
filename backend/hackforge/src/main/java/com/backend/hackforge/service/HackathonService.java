package com.backend.hackforge.service;

import com.backend.hackforge.dto.request.CreateHackathonRequest;
import com.backend.hackforge.dto.response.*;
import com.backend.hackforge.entity.Evaluation;
import com.backend.hackforge.entity.Hackathon;
import com.backend.hackforge.entity.Submission;
import com.backend.hackforge.entity.User;
import com.backend.hackforge.enums.UserRole;
import com.backend.hackforge.repository.EvaluationRepository;
import com.backend.hackforge.repository.HackathonRepository;
import com.backend.hackforge.repository.SubmissionRepository;
import com.backend.hackforge.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class HackathonService {

    private final UserRepository userRepository;
    private final HackathonRepository hackathonRepository;
    private final SubmissionRepository submissionRepository;
    private final EvaluationRepository evaluationRepository;

    public HackathonService(UserRepository userRepository,
                            HackathonRepository hackathonRepository,
                            SubmissionRepository submissionRepository,
                            EvaluationRepository evaluationRepository) {
        this.userRepository = userRepository;
        this.hackathonRepository = hackathonRepository;
        this.submissionRepository = submissionRepository;
        this.evaluationRepository = evaluationRepository;
    }

    public List<HackathonResponse>getAllHackathons(){
        return hackathonRepository.findAll().stream().map(this::toHackathonResponse).toList();
    }

    public HackathonResponse getHackathonById(Long hackathonId){
        Hackathon hackathon=hackathonRepository.findById(hackathonId);
        if (hackathon==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Hackathon not found");
        }
        return toHackathonResponse(hackathon);
    }

    private HackathonResponse toHackathonResponse(Hackathon hackathon) {
        boolean registrationOpen=LocalDateTime.now().isBefore(hackathon.getRegistrationDeadline());
        return new HackathonResponse(
                hackathon.getId(),
                hackathon.getTitle(),
                hackathon.getTheme(),
                hackathon.getDescription(),
                hackathon.getProblemStatement(),
                hackathon.getExpectedOutcome(),
                hackathon.getMaxTeamSize(),
                hackathon.getRegistrationDeadline(),
                hackathon.getStartDate(),
                hackathon.getEndDate(),registrationOpen,
                hackathon.isResultPublished()
        );
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    public List<JudgeOption> judges(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Judge email is required");
        }

        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .filter(user -> user.getRole() == UserRole.JUDGE)
                .map(this::toJudgeOption)
                .stream()
                .toList();
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    public JudgeAssignmentView assignedJudges(Long hackathonId, Long organizerId) {
        Hackathon hackathon = requireOwner(hackathonRepository.findById(hackathonId), organizerId);
        List<JudgeOption> assigned = hackathon.getAssignedJudges().stream()
                .map(this::toJudgeOption)
                .sorted(Comparator.comparing(JudgeOption::id))
                .toList();
        return new JudgeAssignmentView(hackathon.getId(), hackathon.getTitle(), assigned,
                hackathon.isResultPublished());
    }

    @Transactional
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventView create(CreateHackathonRequest request, Long organizerId) {
        Hackathon hackathon = new Hackathon();
        hackathon.setOrganizer(getUser(organizerId));
        applyDetails(hackathon, request);
        hackathon.setAssignedJudges(resolveJudges(request.judgeIds()));
        return toEventView(hackathonRepository.save(hackathon));
    }

    @Transactional
    @PreAuthorize("hasRole('ORGANIZER')")
    public HackathonResponse updateDetails(Long hackathonId, CreateHackathonRequest request, Long organizerId) {
        Hackathon event = editableEvent(hackathonId, organizerId);
        if (request.maxTeamSize() < event.getMaxTeamSize()
                && hackathonRepository.hasLargerTeam(hackathonId, request.maxTeamSize())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "A registered team exceeds this limit");
        }
        boolean scheduleChanged = !event.getStartDate().equals(request.startDate())
                || !event.getEndDate().equals(request.endDate());
        if (scheduleChanged && hackathonRepository.conflictsWithSchedule(hackathonId, request.startDate(), request.endDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The new dates conflict with existing work");
        }
        // Assignments are managed separately and must survive edits from another tab.
        applyDetails(event, request);
        return toHackathonResponse(event);
    }

    private void applyDetails(Hackathon hackathon, CreateHackathonRequest request) {
        if (!request.registrationDeadline().isBefore(request.startDate())
                || !request.startDate().isBefore(request.endDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deadlines must be chronological");
        }

        hackathon.setTitle(request.title().trim());
        hackathon.setTheme(request.theme().trim());
        hackathon.setDescription(request.description());
        hackathon.setProblemStatement(request.problemStatement());
        hackathon.setExpectedOutcome(request.expectedOutcome());
        hackathon.setMaxTeamSize(request.maxTeamSize());
        hackathon.setRegistrationDeadline(request.registrationDeadline());
        hackathon.setStartDate(request.startDate());
        hackathon.setEndDate(request.endDate());
    }

    @PreAuthorize("hasRole('PARTICIPANT')")
    public List<HackathonResponse> getJoinedHackathons(Long id){
        return hackathonRepository.findByParticipantId(id)
                .stream().map(this::toHackathonResponse)
                .toList();
    }

    private Hackathon editableEvent(Long hackathonId, Long organizerId) {
        Hackathon hackathon = requireOwner(hackathonRepository.findByIdForUpdate(hackathonId), organizerId);
        if (hackathon.isResultPublished()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Result already published");
        }
        return hackathon;
    }

    @Transactional
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventView replaceJudges(Long hackathonId, Set<Long> judgeIds, Long organizerId) {
        Hackathon hackathon = editableEvent(hackathonId, organizerId);
        Set<User> selectedJudges = resolveJudges(judgeIds);
        Set<User> assignedJudges = hackathon.getAssignedJudges();
        assignedJudges.clear();
        assignedJudges.addAll(selectedJudges);

        return toEventView(hackathon);
    }

    @PreAuthorize("hasAnyRole('ORGANIZER', 'JUDGE')")
    public List<EventView> mine(Long userId) {
        User user = getUser(userId);

        if (user.getRole() == UserRole.JUDGE) {
            return hackathonRepository.findByJudgeId(userId).stream()
                    .map(event -> new EventView(event.getId(), event.getTitle(), List.of(userId)))
                    .toList();
        }

        return hackathonRepository.findByOrganizerId(userId).stream()
                .map(this::toEventView)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ORGANIZER', 'JUDGE')")
    public List<SubmissionView> submissions(Long hackathonId, Long userId) {
        Hackathon hackathon = hackathonRepository.findById(hackathonId);
        if (hackathon == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hackathon not found");
        }

        User user = getUser(userId);
        boolean isOwner = user.getRole() == UserRole.ORGANIZER
                && hackathon.getOrganizer().getId().equals(user.getId());

        if (!isOwner && !isAssignedJudge(hackathon, userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No access to this hackathon");
        }

        return submissionRepository.findByHackathonId(hackathonId).stream()
                .map(SubmissionView::from)
                .toList();
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    public List<EvaluationProgressView> evaluationProgress(Long hackathonId, Long organizerId) {
        Hackathon event = requireOwner(hackathonRepository.findById(hackathonId), organizerId);
        Map<Long, Set<Long>> reviewedBy = new HashMap<>();
        for (Evaluation review : evaluationRepository.findByHackathonId(hackathonId)) {
            reviewedBy.computeIfAbsent(review.getSubmission().getId(), id -> new HashSet<>())
                    .add(review.getJudge().getId());
        }
        return submissionRepository.findByHackathonId(hackathonId).stream().map(submission -> {
            Set<Long> completed = reviewedBy.getOrDefault(submission.getId(), Set.of());
            List<String> pending = event.getAssignedJudges().stream()
                    .filter(judge -> !completed.contains(judge.getId()))
                    .map(User::getName).sorted().toList();
            return new EvaluationProgressView(submission.getTeam().getId(), submission.getTeam().getName(),
                    event.getAssignedJudges().size() - pending.size(), pending);
        }).toList();
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    public LeaderboardView preview(Long hackathonId, Long organizerId) {
        return leaderboard(requireOwner(hackathonRepository.findById(hackathonId), organizerId));
    }

    public LeaderboardView publishedLeaderboard(Long hackathonId) {
        Hackathon event = hackathonRepository.findById(hackathonId);
        if (event == null || !event.isResultPublished()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Results are not published");
        }
        return leaderboard(event);
    }

    @Transactional
    @PreAuthorize("hasRole('ORGANIZER')")
    public void publishResults(Long hackathonId, Long organizerId) {
        Hackathon event = requireOwner(hackathonRepository.findByIdForUpdate(hackathonId), organizerId);
        if (event.isResultPublished()) return;
        List<TeamRanking> rankings = leaderboard(event).rankings();
        if (LocalDateTime.now().isBefore(event.getEndDate()) || rankings.isEmpty()
                || rankings.stream().anyMatch(team -> team.rank() == null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Evaluations are incomplete");
        }
        event.setResultPublished(true);
    }

    private LeaderboardView leaderboard(Hackathon event) {
        int judges = event.getAssignedJudges().size();
        List<TeamRanking> rankings = new ArrayList<>();
        Long previousScore = null;
        int rank = 0;
        for (TeamScore score : evaluationRepository.findTeamScores(event.getId())) {
            boolean complete = judges > 0 && score.evaluationCount() == judges;
            if (complete && !score.totalScore().equals(previousScore)) {
                rank = rankings.size() + 1;
                previousScore = score.totalScore();
            }
            rankings.add(new TeamRanking(complete ? rank : null, score.teamId(), score.teamName(),
                    complete ? score.totalScore().doubleValue() / judges : null, score.evaluationCount()));
        }
        return new LeaderboardView(event.getId(), event.getTitle(), event.isResultPublished(), judges, rankings);
    }

    public boolean canEvaluate(Authentication auth, String submissionId) {
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof Long judgeId)) {
            return false;
        }

        boolean isJudge = auth.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_JUDGE".equals(authority.getAuthority()));
        if (!isJudge) {
            return false;
        }
        long id;
        try {
            id = Long.parseLong(submissionId);
        } catch (NumberFormatException ex) {
            return false;
        }
        Submission submission = submissionRepository.findById(id);
        if (submission == null) {
            return false;
        }

        Hackathon hackathon = submission.getTeam().getHackathon();
        if (hackathon.isResultPublished() || LocalDateTime.now().isBefore(hackathon.getEndDate())) {
            return false;
        }

        return isAssignedJudge(hackathon, judgeId);
    }
    private boolean isAssignedJudge(Hackathon hackathon, Long userId) {
        return hackathon.getAssignedJudges().stream()
                .anyMatch(judge -> judge.getId().equals(userId) && judge.getRole() == UserRole.JUDGE);
    }

    private Hackathon requireOwner(Hackathon hackathon, Long organizerId) {
        if (hackathon == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hackathon not found");
        }
        if (!hackathon.getOrganizer().getId().equals(organizerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can manage this hackathon");
        }
        return hackathon;
    }

    private Set<User> resolveJudges(Set<Long> judgeIds) {
        if (judgeIds == null || judgeIds.isEmpty()) {
            return new HashSet<>();
        }
        List<User> judges = userRepository.findByIdsAndRole(judgeIds, UserRole.JUDGE);
        if (judges.size() != judgeIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid judge ID");
        }
        return new HashSet<>(judges);
    }
    private User getUser(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found");
        }
        return user;
    }

    private JudgeOption toJudgeOption(User judge) {
        return new JudgeOption(judge.getId(), judge.getName());
    }

    private EventView toEventView(Hackathon hackathon) {
        List<Long> judgeIds = hackathon.getAssignedJudges().stream()
                .map(User::getId)
                .sorted()
                .toList();

        return new EventView(hackathon.getId(), hackathon.getTitle(), judgeIds);
    }
}
