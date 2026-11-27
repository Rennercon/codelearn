package md.usm.codelearn.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import md.usm.codelearn.entity.Submission;
import md.usm.codelearn.entity.SubmissionStatus;

import java.time.LocalDateTime;
import java.util.List;

public class SubmissionDto {

    public record SubmitRequest(@NotBlank @Size(max = 20000) String code) {
    }

    public record TestResult(int number, boolean passed, String input,
                             String expected, String actual, String error) {
    }

    public record SubmitResponse(Long id, SubmissionStatus status, int passedTests,
                                 int totalTests, List<TestResult> results) {
    }

    public record SubmissionShort(Long id, SubmissionStatus status, int passedTests,
                                  int totalTests, String code, LocalDateTime createdAt) {
        public static SubmissionShort from(Submission s) {
            return new SubmissionShort(s.getId(), s.getStatus(), s.getPassedTests(),
                    s.getTotalTests(), s.getCode(), s.getCreatedAt());
        }
    }

    public record ProgressResponse(Long courseId, long totalTasks, int solvedTasks, List<Long> solvedTaskIds) {
    }

    public record StudentResult(Long userId, String name, String email, long solvedTasks, long totalTasks) {
    }
}
