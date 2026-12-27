package com.backend.hackforge.rest;

import com.backend.hackforge.dto.request.CommentRequest;
import com.backend.hackforge.dto.response.CommentView;
import com.backend.hackforge.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/teams/{teamId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentView addComment(@PathVariable("teamId") Long teamId, @Valid @RequestBody CommentRequest request, @AuthenticationPrincipal Long userId){
        return commentService.addComment(teamId,request,userId);
    }

    @GetMapping("/teams/{teamId}/comments")
    public List<CommentView> getComments(@PathVariable("teamId") Long teamId,
                                         @RequestParam(value = "taskId", required = false) Long taskId,
                                         @AuthenticationPrincipal Long userId){
        return commentService.getComments(teamId, taskId, userId);
    }

    @GetMapping("/teams/{teamId}/comments/mentions")
    public List<CommentView> getMentions(@PathVariable("teamId") Long teamId, @AuthenticationPrincipal Long userId){
        return commentService.getMentions(teamId,userId);
    }

    @DeleteMapping("/comments/{commentId}")
    public void deleteComment(@PathVariable("commentId") Long commentId, @AuthenticationPrincipal Long userId){
        commentService.deleteComment(commentId,userId);
    }
}
