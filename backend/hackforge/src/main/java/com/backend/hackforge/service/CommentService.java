package com.backend.hackforge.service;

import com.backend.hackforge.dto.request.CommentRequest;
import com.backend.hackforge.dto.response.CommentView;
import com.backend.hackforge.dto.response.MentionedUser;
import com.backend.hackforge.entity.Comment;
import com.backend.hackforge.entity.Task;
import com.backend.hackforge.entity.Team;
import com.backend.hackforge.entity.User;
import com.backend.hackforge.repository.CommentRepository;
import com.backend.hackforge.repository.TaskRepository;
import com.backend.hackforge.repository.TeamRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final TeamRepository teamRepository;
    private final TaskRepository taskRepository;

    public CommentService(CommentRepository commentRepository, TeamRepository teamRepository,
                          TaskRepository taskRepository) {
        this.commentRepository = commentRepository;
        this.teamRepository = teamRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public CommentView addComment(Long teamId, CommentRequest request,Long userId){
        Team team=teamRepository.findById(teamId);
        User author=getTeamMember(team,userId);
        Set<User>mentions=resolveMentions(team,request.mentionedUserIds());
        Comment comment=new Comment();
        comment.setContent(request.content().trim());
        comment.setAuthor(author);
        comment.setTeam(team);
        if (request.taskId() != null) {
            comment.setTask(requireTeamTask(teamId, request.taskId()));
        }
        comment.setMentionedUsers(mentions);
        comment.setCreatedAt(LocalDateTime.now());
        commentRepository.save(comment);
        return toCommentView(comment);
    }

    private Task requireTeamTask(Long teamId, Long taskId) {
        Task task = taskRepository.findById(taskId);
        if (task == null || !task.getTeam().getId().equals(teamId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found for this team");
        }
        return task;
    }

    public List<CommentView> getComments(Long teamId, Long taskId, Long userId){
        Team team=teamRepository.findById(teamId);
        getTeamMember(team,userId);
        List<Comment> comments = taskId == null
                ? commentRepository.findByTeamId(teamId)
                : taskRepository.findByTaskId(requireTeamTask(teamId, taskId).getId());
        return comments.stream()
                .map(this::toCommentView)
                .toList();
    }

    public List<CommentView>getMentions(Long teamId, Long userId){
        Team team=teamRepository.findById(teamId);
        getTeamMember(team,userId);
        return commentRepository.findMentions(teamId,userId).stream()
                .map(this::toCommentView)
                .toList();
    }

    @Transactional
    public void deleteComment(Long commentId, Long userId){
        Comment comment=commentRepository.findById(commentId);
        if (comment==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Comment not found");
        }
        getTeamMember(comment.getTeam(),userId);
        if (!comment.getAuthor().getId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"you can delete your own comments");
        }
        commentRepository.deleteById(commentId);
    }

    private CommentView toCommentView(Comment comment) {
        List<MentionedUser>mentions=comment.getMentionedUsers().stream()
                .map(user->new MentionedUser(
                        user.getId(),
                        user.getName()
                )).toList();
        return new CommentView(comment.getId(),comment.getContent(),comment.getAuthor().getId(),comment.getAuthor().getName(),comment.getCreatedAt(),mentions);
    }

    private Set<User> resolveMentions(Team team, Set<Long> mentionedUserIds) {
        Set<User>mentionedUsers=new HashSet<>();
        if (mentionedUserIds==null||mentionedUserIds.isEmpty()){
            return mentionedUsers;
        }
        for (User member:team.getMembers()){
            if (mentionedUserIds.contains(member.getId())){
                mentionedUsers.add(member);
            }
        }
        if (mentionedUserIds.size()!=mentionedUsers.size()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"You can only mention your teammates");
        }
        return mentionedUsers;
    }

    private User getTeamMember(Team team, Long userId) {
        if (team==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Team not found");
        }
        return team.getMembers().stream().filter(member->member.getId().equals(userId))
                .findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"You are not a member of this team")
);
    }
}
