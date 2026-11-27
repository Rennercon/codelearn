package md.usm.codelearn.service;

import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.CourseDto.*;
import md.usm.codelearn.entity.Course;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    @Transactional(readOnly = true)
    public List<CourseResponse> getAll() {
        return courseRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(CourseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseDetails getById(Long id) {
        return CourseDetails.from(find(id));
    }

    @Transactional
    public CourseResponse create(CourseRequest request, User teacher) {
        Course course = new Course();
        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setTeacher(teacher);
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request, User teacher) {
        Course course = find(id);
        checkOwner(course, teacher);
        course.setTitle(request.title());
        course.setDescription(request.description());
        return CourseResponse.from(course);
    }

    @Transactional
    public void delete(Long id, User teacher) {
        Course course = find(id);
        checkOwner(course, teacher);
        courseRepository.delete(course);
    }

    public Course find(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Курс не найден"));
    }

    // редактировать курс может только преподаватель, который его создал
    public static void checkOwner(Course course, User user) {
        if (!course.getTeacher().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Это не ваш курс");
        }
    }
}
