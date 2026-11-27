package md.usm.codelearn.service;

import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.LessonDto.*;
import md.usm.codelearn.entity.Course;
import md.usm.codelearn.entity.Lesson;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.repository.LessonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseService courseService;

    @Transactional(readOnly = true)
    public LessonResponse getById(Long id) {
        return LessonResponse.from(find(id));
    }

    @Transactional
    public LessonResponse create(Long courseId, LessonRequest request, User teacher) {
        Course course = courseService.find(courseId);
        CourseService.checkOwner(course, teacher);

        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        fill(lesson, request);
        return LessonResponse.from(lessonRepository.save(lesson));
    }

    @Transactional
    public LessonResponse update(Long id, LessonRequest request, User teacher) {
        Lesson lesson = find(id);
        CourseService.checkOwner(lesson.getCourse(), teacher);
        fill(lesson, request);
        return LessonResponse.from(lesson);
    }

    @Transactional
    public void delete(Long id, User teacher) {
        Lesson lesson = find(id);
        CourseService.checkOwner(lesson.getCourse(), teacher);
        lesson.getCourse().getLessons().remove(lesson);
    }

    public Lesson find(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Урок не найден"));
    }

    private void fill(Lesson lesson, LessonRequest request) {
        lesson.setTitle(request.title());
        lesson.setContent(request.content());
        lesson.setPosition(request.position());
    }
}
