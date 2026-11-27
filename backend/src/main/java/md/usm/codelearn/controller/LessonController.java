package md.usm.codelearn.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.LessonDto.*;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.service.LessonService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @GetMapping("/lessons/{id}")
    public LessonResponse getById(@PathVariable Long id) {
        return lessonService.getById(id);
    }

    @PostMapping("/courses/{courseId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('TEACHER')")
    public LessonResponse create(@PathVariable Long courseId,
                                 @Valid @RequestBody LessonRequest request,
                                 @AuthenticationPrincipal User user) {
        return lessonService.create(courseId, request, user);
    }

    @PutMapping("/lessons/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public LessonResponse update(@PathVariable Long id,
                                 @Valid @RequestBody LessonRequest request,
                                 @AuthenticationPrincipal User user) {
        return lessonService.update(id, request, user);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('TEACHER')")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        lessonService.delete(id, user);
    }
}
