package com.kordyk.arrangementservice.domain.schedule.repository;

import com.kordyk.arrangementservice.domain.schedule.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleRepository extends JpaRepository<Schedule, UUID> {

    @NonNull
    Optional<Schedule> findById(@NonNull UUID scheduleId);

    @Query("select s from Schedule s where s.group.id in :groupIds")
    List<Schedule> findByGroupIds(List<UUID> groupIds);
}
