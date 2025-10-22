package com.kordyk.arrangementservice.domain.meet.service;

import com.kordyk.arrangementservice.domain.meet.entity.Meet;
import com.kordyk.arrangementservice.domain.meet.repository.MeetRepository;
import org.springframework.stereotype.Service;

@Service
public class MeetServiceImpl implements MeetService {
    private final MeetRepository meetRepository;

    public MeetServiceImpl(final MeetRepository meetRepository) {
        this.meetRepository = meetRepository;
    }

    @Override
    public Meet saveMeet(final Meet meet) {
        return meetRepository.save(meet);
    }
}
