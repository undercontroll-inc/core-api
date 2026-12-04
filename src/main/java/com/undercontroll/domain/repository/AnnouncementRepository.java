package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.model.PaginatedResult;
import java.util.List;
import java.util.Optional;

public interface AnnouncementRepository {

    Announcement save(Announcement announcement);

    void deleteById(Integer id);

    Optional<Announcement> findById(Integer id);

    List<Announcement> findAll();

    PaginatedResult<Announcement> findAllPaginated(int page, int size, AnnouncementType type);

    Optional<Announcement> findLastAnnouncement();

}
