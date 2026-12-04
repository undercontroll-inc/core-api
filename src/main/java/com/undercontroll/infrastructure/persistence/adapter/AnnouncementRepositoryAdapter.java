package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.model.PaginatedResult;
import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.infrastructure.persistence.mapper.AnnouncementMapper;
import com.undercontroll.infrastructure.persistence.entity.AnnouncementJpaEntity;
import com.undercontroll.infrastructure.persistence.repository.AnnouncementJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AnnouncementRepositoryAdapter implements AnnouncementRepository {

    private final AnnouncementJpaRepository announcementRepository;
    private final AnnouncementMapper announcementMapper;

    @Override
    public Announcement save(Announcement announcement) {
        AnnouncementJpaEntity jpaEntity = announcementMapper.toEntityWithId(announcement);
        AnnouncementJpaEntity savedEntity = announcementRepository.save(jpaEntity);
        return announcementMapper.toDomain(savedEntity);
    }

    @Override
    public void deleteById(Integer id) {
        announcementRepository.deleteById(id);
    }

    @Override
    public Optional<Announcement> findById(Integer id) {
        return announcementRepository.findById(id).map(announcementMapper::toDomain);
    }

    @Override
    public List<Announcement> findAll() {
        return announcementRepository.findAll().stream()
                .map(announcementMapper::toDomain)
                .toList();
    }

    @Override
    public PaginatedResult<Announcement> findAllPaginated(int page, int size, AnnouncementType type) {
        Page<AnnouncementJpaEntity> pageResult = announcementRepository
                .findAllPaginated(PageRequest.of(page, size), type);
        List<Announcement> content = pageResult.getContent().stream()
                .map(announcementMapper::toDomain)
                .toList();
        return new PaginatedResult<>(content, pageResult.getTotalElements());
    }

    @Override
    public Optional<Announcement> findLastAnnouncement() {
        return announcementRepository.findLastAnnouncement()
                .map(announcementMapper::toDomain);
    }

}
