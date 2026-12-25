package com.backend.hackforge.service;

import com.backend.hackforge.dto.request.TaskRequest;
import com.backend.hackforge.dto.request.TaskStatusRequest;
import com.backend.hackforge.entity.*;
import com.backend.hackforge.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.springframework.http.HttpStatus.*;

@Service
@PreAuthorize("hasRole('PARTICIPANT')")
public class TaskService {

    private final TaskRepository taskRepository;
    private final TeamRepository teamRepository;
    private final CommentRepository commentRepository;

    public TaskService(TaskRepository taskRepository, TeamRepository teamRepository, CommentRepository commentRepository) {
        this.taskRepository = taskRepository;
        this.teamRepository = teamRepository;
        this.commentRepository = commentRepository;
    }
    public TaskResponse createTask(Long teamId, TaskRequest request, Long userId) {
        Team team = getTeam(teamId);
        checkLeader(team, userId);
        Task task = new Task();
        task.setTeam(team);
        task.setCreatedBy(team.getLeader());
        setTaskDetails(task, request);
        return toResponse(taskRepository.save(task));
    }
    @Transactional(readOnly = true)
    public List<TaskResponse> getTeamTasks(Long teamId, Long userId) {
        Team team = getTeam(teamId);
        checkMember(team, userId);
        return taskRepository.findByTeamId(teamId).stream().map(this::toResponse).toList();
    }
    public TaskResponse updateTask(Long taskId, TaskRequest request, Long userId) {
        Task task = getTask(taskId);
        checkLeader(task.getTeam(), userId);
        setTaskDetails(task, request);
        return toResponse(task);
    }
    public TaskResponse updateStatus(Long taskId, TaskStatusRequest request, Long userId) {
        Task task = getTask(taskId);
        checkMember(task.getTeam(), userId);
        if (!task.getAssignedTo().getId().equals(userId)) {
            throw new ResponseStatusException(FORBIDDEN, "Task is not assigned to you");
        }
        task.setStatus(request.status());
        return toResponse(task);
    }

    public void deleteTask(Long taskId, Long userId) {
        Task task = getTask(taskId);
        checkLeader(task.getTeam(), userId);
        commentRepository.findByTeamId(taskId).forEach(comment -> comment.setTask(null));
        taskRepository.deleteById(taskId);
    }
    private Team getTeam(Long teamId) {
        return Optional.ofNullable(teamRepository.findById(teamId)).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Team not found"));
    }

    private Task getTask(Long taskId) {
        return Optional.ofNullable(taskRepository.findById(taskId)).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Task not found"));
    }
    private void checkLeader(Team team, Long userId) {
        if (!team.getLeader().getId().equals(userId)) {
            throw new ResponseStatusException(FORBIDDEN, "Only team leader can perform this action");
        }
    }
    private void checkMember(Team team, Long userId) {
        boolean member = team.getMembers().stream().anyMatch(user -> user.getId().equals(userId));
        if (!member) {
            throw new ResponseStatusException(FORBIDDEN, "Not a team member");
        }
    }
    private void setTaskDetails(Task task, TaskRequest request) {
        Team team = task.getTeam();
        Hackathon hackathon = team.getHackathon();
        User assignee = team.getMembers().stream().filter(user -> user.getId().equals(request.assignedToId())).findFirst().orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Invalid assignee"));
        if (request.dueDate().isBefore(hackathon.getStartDate()) || request.dueDate().isAfter(hackathon.getEndDate())) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid task deadline");
        }
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setAssignedTo(assignee);
    }
    private TaskResponse toResponse(Task task) {
        return new TaskResponse(task.getId(), task.getTeam().getId(), task.getTitle(), task.getDescription(), task.getPriority(), task.getStatus(), task.getDueDate(), task.getAssignedTo().getId(), task.getCreatedBy().getId());
    }
}