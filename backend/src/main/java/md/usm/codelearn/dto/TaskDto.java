package md.usm.codelearn.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import md.usm.codelearn.entity.Task;
import md.usm.codelearn.entity.TestCase;

public class TaskDto {

    public record TaskRequest(
            @NotBlank @Size(max = 200) String title,
            String description,
            String starterCode) {
    }

    public record TaskResponse(Long id, Long lessonId, Long courseId, String title,
                               String description, String starterCode, int testCount) {
        public static TaskResponse from(Task t) {
            return new TaskResponse(t.getId(), t.getLesson().getId(), t.getLesson().getCourse().getId(),
                    t.getTitle(), t.getDescription(), t.getStarterCode(), t.getTestCases().size());
        }
    }

    public record TestCaseRequest(
            String input,
            @NotNull String expectedOutput) {
    }

    public record TestCaseResponse(Long id, String input, String expectedOutput) {
        public static TestCaseResponse from(TestCase tc) {
            return new TestCaseResponse(tc.getId(), tc.getInput(), tc.getExpectedOutput());
        }
    }
}
