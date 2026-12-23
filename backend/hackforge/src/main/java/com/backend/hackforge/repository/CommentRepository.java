package com.backend.hackforge.repository;



import com.backend.hackforge.entity.Comment;

import java.util.List;

public interface CommentRepository {
     Comment save(Comment comment);
     Comment findById(Long id);
     List<Comment>findByTeamId(Long teamId);
     List<Comment>findMentions(Long teamId,Long userId);
     void deleteById(Long id);
}