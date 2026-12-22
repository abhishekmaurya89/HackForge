package com.backend.hackforge.service;

import com.backend.hackforge.dto.request.CreateHackathonRequest;
import com.backend.hackforge.entity.Hackathon;
import com.backend.hackforge.entity.Submission;
import com.backend.hackforge.entity.User;
import com.backend.hackforge.repository.HackathonRepository;
import com.backend.hackforge.repository.SubmissionRepository;
import com.backend.hackforge.repository.UserRepository;
import com.hackforge.backend.enums.MilestoneType;
import com.hackforge.backend.enums.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class HackathonService {
    private final UserRepository users;
    private final HackathonRepository events;
    private final SubmissionRepository submissions;

    public HackathonService(UserRepository users, HackathonRepository events, SubmissionRepository submissions) {
        this.users = users;
        this.events = events;
        this.submissions = submissions;
    }

    public  record JudgeOption(Long id, String name){}
    public record EventView(Long id, String title, List<Long> judgeIds){}
    public record SubmissionView(Long id, String team, com.hackforge.backend.enums.MilestoneType milestoneType,String description, String techStack,String githubUrl, String demoUrl){}

    @PreAuthorize("hasRole('ORGANIZER')")
    public List<JudgeOption>judges(String email){
        List<User> matches=email==null||email.isBlank()?users.findByRole(UserRole.JUDGE):users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .filter(u->u.getRole()==UserRole.JUDGE).stream().toList();
        return matches.stream().map(u->new JudgeOption(u.getId(),u.getName())).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventView create(CreateHackathonRequest request,String caller){
        if (!request.registrationDeadline().isBefore(request.startDate())
                || !request.startDate().isBefore(request.endDate())
                || !request.milestoneOneDeadLine().isBefore(request.milestoneTwoDeadLine())
                || !request.milestoneTwoDeadLine().isBefore(request.endDate())
        ){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Deadlines must be chronological");
        }

        Hackathon event=new Hackathon();
        event.setOrganizer(account(caller));
        event.setTheme(request.theme().trim());
        event.setTitle(request.title().trim());
        event.setDescription(request.description());
        event.setMaxTeamSize(request.maxTeamSize());
        event.setRegistrationDeadline(request.registrationDeadline());
        event.setMilestoneOneDeadline(request.milestoneOneDeadLine());
        event.setMilestoneTwoDeadline(request.milestoneTwoDeadLine());
        event.setStartDate(request.startDate());
        event.setEndDate(request.endDate());
        event.setAssignedJudges(resolveJudges(request.judgeIds()));
        return view(events.save(event));
    }

    private User account(String caller) {
        return users.findByEmail(caller.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    private Set<User> resolveJudges(Set<Long> ids) {
        Set<User> result=new HashSet<>();
        if (ids==null)return result;
        for (Long id:ids){
            User judge=users.findById(id);
            if (judge==null||judge.getRole()!=UserRole.JUDGE){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid judge ID");
            }
            result.add(judge);
        }

        return result;
    }

    @Transactional
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventView replaceJudges(Long id, Set<Long> ids, String caller){
        Hackathon event=events.findByIdForUpdate(id);
        if (event==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Hackathon not found");
        if (!event.getOrganizer().getEmail().equalsIgnoreCase(caller)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"only owner can assign judges");
        }
        if (event.isResultPublished()){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Result already published");
        }
        Set<User> selected = resolveJudges(ids);
        event.getAssignedJudges().clear();
        event.getAssignedJudges().addAll(selected);
        return view(event);
    }

    @PreAuthorize("hasAnyRole('ORGANIZER,JUDGE')")
    public List<EventView> mine(String caller){
        User user=account(caller);
        if(user.getRole()==UserRole.JUDGE){
            return events.findByJudgeId(user.getId()).stream()
                    .map(h->new EventView(h.getId(),h.getTitle(),List.of(user.getId())))
                    .toList();
        }
        return events.findByOrganizerId(user.getId()).stream().map(this::view).toList();
    }

    @PreAuthorize("hasAnyRole('ORGANIZER,JUDGE')")
    public List<SubmissionView>submissions(Long id,String caller){
        Hackathon event=events.findById(id);
        if (event==null)throw  new ResponseStatusException(HttpStatus.NOT_FOUND,"Hackathon not found");
        User user=account(caller);
        boolean owner =user.getRole()==UserRole.ORGANIZER&&event.getOrganizer().getId().equals(user.getId());
        if (!owner&&!assigned(event,user)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"No access to this hackathon");
        }
        return submissions.findByHackathonId(id).stream()
                .filter(s->owner||s.getMilestoneType()== MilestoneType.FINAL)
                .map(s->new SubmissionView(s.getId(),s.getTeam().getName(),s.getMilestoneType(),s.getDescription(),s.getTechStack(),s.getGithubUrl(),s.getDemoUrl()))
                .toList();
    }

    public boolean canEvaluate(Authentication auth,String submissionId){
        if (auth == null || auth.getAuthorities().stream()
                .noneMatch(a -> "ROLE_JUDGE".equals(a.getAuthority()))) {
            return false;
        }
        long id;
        try {
            id= Long.parseLong(submissionId);
        }
        catch (NumberFormatException e){
            return false;
        }
        Submission submission=submissions.findById(id);
        if (submission==null||submission.getMilestoneType()!=MilestoneType.FINAL)return false;

        Hackathon event=submission.getTeam().getHackathon();
        return !event.isResultPublished()&&!LocalDateTime.now().isBefore(event.getEndDate())&&assigned(event,account(auth.getName()));
    }

    private boolean assigned(Hackathon event, User user) {
        return user.getRole()==UserRole.JUDGE && event.getAssignedJudges().stream()
                .anyMatch(j->j.getId().equals(user.getId()));
    }

    private EventView view(Hackathon event) {
        return new EventView(event.getId(),event.getTitle(),event.getAssignedJudges().stream().map(User::getId).sorted().toList());
    }


}
