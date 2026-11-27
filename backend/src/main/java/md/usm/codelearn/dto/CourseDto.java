package md.usm.codelearn.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import md.usm.codelearn.entity.Course;
import md.usm.codelearn.entity.Lesson;

import java.util.List;

public class CourseDto {

    public record CourseRequest(
            @NotBlank @Size(max = 200) String title,
            String description) {
    }

    public record CourseResponse(Long id, String title, String description,
                                 Long teacherId, String teacherName, int lessonCount) {
        public static CourseResponse from(Course c) {
            return new CourseResponse(c.getId(), c.getTitle(), c.getDescription(),
                    c.getTeacher().getId(), c.getTeacher().getName(), c.getLessons().size());
        }
    }

    public record LessonShort(Long id, String title, int position) {
        public static LessonShort from(Lesson l) {
            return new LessonShort(l.getId(), l.getTitle(), l.getPosition());
        }
    }

    public record CourseDetails(Long id, String title, String description,
                                Long teacherId, String teacherName, List<LessonShort> lessons) {
        public static CourseDetails from(Course c) {
            return new CourseDetails(c.getId(), c.getTitle(), c.getDescription(),
                    c.getTeacher().getId(), c.getTeacher().getName(),
                    c.getLessons().stream().map(LessonShort::from).toList());
        }
    }
}
