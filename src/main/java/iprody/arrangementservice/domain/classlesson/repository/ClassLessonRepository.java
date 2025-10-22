package iprody.arrangementservice.domain.classlesson.repository;

import iprody.arrangementservice.domain.classlesson.entity.ClassLesson;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassLessonRepository extends
    JpaRepository<ClassLesson, Long> {

}
