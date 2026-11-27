package md.usm.codelearn.service;

import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.TaskDto.*;
import md.usm.codelearn.entity.Lesson;
import md.usm.codelearn.entity.Task;
import md.usm.codelearn.entity.TestCase;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.repository.TaskRepository;
import md.usm.codelearn.repository.TestCaseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TestCaseRepository testCaseRepository;
    private final LessonService lessonService;

    @Transactional(readOnly = true)
    public TaskResponse getById(Long id) {
        return TaskResponse.from(find(id));
    }

    @Transactional
    public TaskResponse create(Long lessonId, TaskRequest request, User teacher) {
        Lesson lesson = lessonService.find(lessonId);
        CourseService.checkOwner(lesson.getCourse(), teacher);

        Task task = new Task();
        task.setLesson(lesson);
        fill(task, request);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request, User teacher) {
        Task task = find(id);
        CourseService.checkOwner(task.getLesson().getCourse(), teacher);
        fill(task, request);
        return TaskResponse.from(task);
    }

    @Transactional
    public void delete(Long id, User teacher) {
        Task task = find(id);
        CourseService.checkOwner(task.getLesson().getCourse(), teacher);
        task.getLesson().getTasks().remove(task);
    }

    // тесты видит только автор курса, студенту они не отдаются
    @Transactional(readOnly = true)
    public List<TestCaseResponse> getTests(Long taskId, User teacher) {
        Task task = find(taskId);
        CourseService.checkOwner(task.getLesson().getCourse(), teacher);
        return task.getTestCases().stream().map(TestCaseResponse::from).toList();
    }

    @Transactional
    public TestCaseResponse addTest(Long taskId, TestCaseRequest request, User teacher) {
        Task task = find(taskId);
        CourseService.checkOwner(task.getLesson().getCourse(), teacher);

        TestCase tc = new TestCase();
        tc.setTask(task);
        tc.setInput(request.input() == null ? "" : request.input());
        tc.setExpectedOutput(request.expectedOutput());
        return TestCaseResponse.from(testCaseRepository.save(tc));
    }

    @Transactional
    public void deleteTest(Long testId, User teacher) {
        TestCase tc = testCaseRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест не найден"));
        CourseService.checkOwner(tc.getTask().getLesson().getCourse(), teacher);
        tc.getTask().getTestCases().remove(tc);
    }

    public Task find(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задание не найдено"));
    }

    private void fill(Task task, TaskRequest request) {
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStarterCode(request.starterCode());
    }
}
