package md.usm.codelearn.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.SubmissionDto.*;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.service.ProgressService;
import md.usm.codelearn.service.SubmissionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;
    private final ProgressService progressService;

    @PostMapping("/tasks/{taskId}/submissions")
    public SubmitResponse submit(@PathVariable Long taskId,
                                 @Valid @RequestBody SubmitRequest request,
                                 @AuthenticationPrincipal User user) {
        return submissionService.submit(taskId, request.code(), user);
    }

    @GetMapping("/tasks/{taskId}/submissions")
    public List<SubmissionShort> mySubmissions(@PathVariable Long taskId, @AuthenticationPrincipal User user) {
        return submissionService.getMySubmissions(taskId, user);
    }

    @GetMapping("/courses/{courseId}/progress")
    public ProgressResponse myProgress(@PathVariable Long courseId, @AuthenticationPrincipal User user) {
        return progressService.getMyProgress(courseId, user);
    }

    @GetMapping("/courses/{courseId}/results")
    @PreAuthorize("hasRole('TEACHER')")
    public List<StudentResult> courseResults(@PathVariable Long courseId, @AuthenticationPrincipal User user) {
        return progressService.getCourseResults(courseId, user);
    }
}
