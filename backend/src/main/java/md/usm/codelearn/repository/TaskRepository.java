package md.usm.codelearn.repository;

import md.usm.codelearn.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("select count(t) from Task t where t.lesson.course.id = :courseId")
    long countByCourseId(Long courseId);
}
