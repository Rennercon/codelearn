package md.usm.codelearn.service;

import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.SubmissionDto.*;
import md.usm.codelearn.entity.*;
import md.usm.codelearn.repository.SubmissionRepository;
import md.usm.codelearn.repository.TaskRepository;
import md.usm.codelearn.repository.TestCaseRepository;
import md.usm.codelearn.runner.CodeRunner;
import md.usm.codelearn.runner.RunResult;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final TaskRepository taskRepository;
    private final TestCaseRepository testCaseRepository;
    private final SubmissionRepository submissionRepository;
    private final CodeRunner codeRunner;

    // специально без @Transactional: проверка может идти несколько секунд,
    // и держать всё это время открытую транзакцию не нужно
    public SubmitResponse submit(Long taskId, String code, User user) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задание не найдено"));
        List<TestCase> tests = testCaseRepository.findByTaskIdOrderById(taskId);
        if (tests.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "У задания пока нет тестов");
        }

        List<TestResult> results = new ArrayList<>();
        int passed = 0;
        boolean wasTimeout = false;
        boolean wasError = false;
        String firstError = null;

        for (int i = 0; i < tests.size(); i++) {
            TestCase test = tests.get(i);
            RunResult run = codeRunner.run(code, test.getInput());

            boolean ok = !run.timeout() && run.exitCode() == 0
                    && normalize(run.output()).equals(normalize(test.getExpectedOutput()));
            if (ok) {
                passed++;
            }
            if (run.timeout()) {
                wasTimeout = true;
            } else if (run.exitCode() != 0) {
                wasError = true;
            }

            String error = run.timeout() || run.exitCode() != 0 ? run.error() : null;
            if (firstError == null && error != null) {
                firstError = error;
            }
            results.add(new TestResult(i + 1, ok, test.getInput(), test.getExpectedOutput(), run.output(), error));

            // если программа зависла, дальше гонять тесты смысла нет
            if (run.timeout()) {
                for (int j = i + 1; j < tests.size(); j++) {
                    TestCase skipped = tests.get(j);
                    results.add(new TestResult(j + 1, false, skipped.getInput(), skipped.getExpectedOutput(), "", "Не запускался"));
                }
                break;
            }
        }

        SubmissionStatus status;
        if (passed == tests.size()) {
            status = SubmissionStatus.PASSED;
        } else if (wasTimeout) {
            status = SubmissionStatus.TIMEOUT;
        } else if (wasError) {
            status = SubmissionStatus.ERROR;
        } else {
            status = SubmissionStatus.FAILED;
        }

        Submission submission = new Submission();
        submission.setUser(user);
        submission.setTask(task);
        submission.setCode(code);
        submission.setStatus(status);
        submission.setPassedTests(passed);
        submission.setTotalTests(tests.size());
        submission.setError(firstError);
        submissionRepository.save(submission);

        return new SubmitResponse(submission.getId(), status, passed, tests.size(), results);
    }

    public List<SubmissionShort> getMySubmissions(Long taskId, User user) {
        return submissionRepository.findByUserIdAndTaskIdOrderByCreatedAtDesc(user.getId(), taskId).stream()
                .map(SubmissionShort::from)
                .toList();
    }

    // сравниваем без учёта пробелов в конце строк и пустых строк в конце вывода
    static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String[] lines = text.replace("\r\n", "\n").split("\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(line.stripTrailing()).append("\n");
        }
        return sb.toString().strip();
    }
}
