package md.usm.codelearn.repository;

import md.usm.codelearn.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {

    List<TestCase> findByTaskIdOrderById(Long taskId);
}
