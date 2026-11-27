package md.usm.codelearn.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.TaskDto.*;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping("/tasks/{id}")
    public TaskResponse getById(@PathVariable Long id) {
        return taskService.getById(id);
    }

    @PostMapping("/lessons/{lessonId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('TEACHER')")
    public TaskResponse create(@PathVariable Long lessonId,
                               @Valid @RequestBody TaskRequest request,
                               @AuthenticationPrincipal User user) {
        return taskService.create(lessonId, request, user);
    }

    @PutMapping("/tasks/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public TaskResponse update(@PathVariable Long id,
                               @Valid @RequestBody TaskRequest request,
                               @AuthenticationPrincipal User user) {
        return taskService.update(id, request, user);
    }

    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('TEACHER')")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        taskService.delete(id, user);
    }

    @GetMapping("/tasks/{id}/tests")
    @PreAuthorize("hasRole('TEACHER')")
    public List<TestCaseResponse> getTests(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return taskService.getTests(id, user);
    }

    @PostMapping("/tasks/{id}/tests")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('TEACHER')")
    public TestCaseResponse addTest(@PathVariable Long id,
                                    @Valid @RequestBody TestCaseRequest request,
                                    @AuthenticationPrincipal User user) {
        return taskService.addTest(id, request, user);
    }

    @DeleteMapping("/tests/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('TEACHER')")
    public void deleteTest(@PathVariable Long id, @AuthenticationPrincipal User user) {
        taskService.deleteTest(id, user);
    }
}
