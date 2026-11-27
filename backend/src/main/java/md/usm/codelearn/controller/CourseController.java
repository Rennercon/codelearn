package md.usm.codelearn.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.CourseDto.*;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public List<CourseResponse> getAll() {
        return courseService.getAll();
    }

    @GetMapping("/{id}")
    public CourseDetails getById(@PathVariable Long id) {
        return courseService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('TEACHER')")
    public CourseResponse create(@Valid @RequestBody CourseRequest request,
                                 @AuthenticationPrincipal User user) {
        return courseService.create(request, user);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public CourseResponse update(@PathVariable Long id,
                                 @Valid @RequestBody CourseRequest request,
                                 @AuthenticationPrincipal User user) {
        return courseService.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('TEACHER')")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        courseService.delete(id, user);
    }
}
