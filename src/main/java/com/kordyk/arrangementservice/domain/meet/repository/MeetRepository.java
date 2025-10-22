package com.kordyk.arrangementservice.domain.meet.repository;

import com.kordyk.arrangementservice.domain.meet.entity.Meet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MeetRepository extends JpaRepository<Meet, UUID> {
}
