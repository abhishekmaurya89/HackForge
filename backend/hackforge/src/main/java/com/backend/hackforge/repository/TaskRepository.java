package com.backend.hackforge.repository;



import com.backend.hackforge.entity.Comment;
import com.backend.hackforge.entity.Task;

import java.util.List;

public interface TaskRepository {
     Task save(Task task);

    List<Comment> findByTaskId(Long taskId);

    Task findById(Long id);
     List<Task> findByTeamId(Long teamId);
     Task update(Task task);
     void deleteById(Long id);
}
