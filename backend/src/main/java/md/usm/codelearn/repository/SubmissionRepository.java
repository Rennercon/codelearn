package md.usm.codelearn.repository;

import md.usm.codelearn.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByUserIdAndTaskIdOrderByCreatedAtDesc(Long userId, Long taskId);

    // id заданий курса, которые пользователь решил хотя бы один раз
    @Query("""
            select distinct s.task.id from Submission s
            where s.user.id = :userId
              and s.task.lesson.course.id = :courseId
              and s.status = md.usm.codelearn.entity.SubmissionStatus.PASSED
            """)
    List<Long> findSolvedTaskIds(Long userId, Long courseId);

    // для преподавателя: сколько заданий решил каждый студент курса
    @Query("""
            select s.user.id, s.user.name, s.user.email,
                   count(distinct case when s.status = md.usm.codelearn.entity.SubmissionStatus.PASSED then s.task.id end)
            from Submission s
            where s.task.lesson.course.id = :courseId
            group by s.user.id, s.user.name, s.user.email
            order by s.user.name
            """)
    List<Object[]> findCourseResults(Long courseId);
}
