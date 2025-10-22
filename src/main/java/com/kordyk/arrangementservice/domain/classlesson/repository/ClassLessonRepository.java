package com.kordyk.arrangementservice.domain.classlesson.repository;

import com.kordyk.arrangementservice.domain.classlesson.entity.ClassLesson;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassLessonRepository extends
    JpaRepository<ClassLesson, Long> {

}
