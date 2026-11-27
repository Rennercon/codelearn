package md.usm.codelearn.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import md.usm.codelearn.entity.Lesson;
import md.usm.codelearn.entity.Task;

import java.util.List;

public class LessonDto {

    public record LessonRequest(
            @NotBlank @Size(max = 200) String title,
            String content,
            int position) {
    }

    public record TaskShort(Long id, String title) {
        public static TaskShort from(Task t) {
            return new TaskShort(t.getId(), t.getTitle());
        }
    }

    public record LessonResponse(Long id, Long courseId, String title, String content,
                                 int position, List<TaskShort> tasks) {
        public static LessonResponse from(Lesson l) {
            return new LessonResponse(l.getId(), l.getCourse().getId(), l.getTitle(), l.getContent(),
                    l.getPosition(), l.getTasks().stream().map(TaskShort::from).toList());
        }
    }
}
