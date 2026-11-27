package md.usm.codelearn.service;

import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.SubmissionDto.*;
import md.usm.codelearn.entity.Course;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.repository.SubmissionRepository;
import md.usm.codelearn.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private final CourseService courseService;
    private final TaskRepository taskRepository;
    private final SubmissionRepository submissionRepository;

    @Transactional(readOnly = true)
    public ProgressResponse getMyProgress(Long courseId, User user) {
        courseService.find(courseId);
        long total = taskRepository.countByCourseId(courseId);
        List<Long> solved = submissionRepository.findSolvedTaskIds(user.getId(), courseId);
        return new ProgressResponse(courseId, total, solved.size(), solved);
    }

    @Transactional(readOnly = true)
    public List<StudentResult> getCourseResults(Long courseId, User teacher) {
        Course course = courseService.find(courseId);
        CourseService.checkOwner(course, teacher);
        long total = taskRepository.countByCourseId(courseId);

        return submissionRepository.findCourseResults(courseId).stream()
                .map(row -> new StudentResult((Long) row[0], (String) row[1], (String) row[2], (Long) row[3], total))
                .toList();
    }
}
