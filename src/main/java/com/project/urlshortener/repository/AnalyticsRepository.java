package com.project.urlshortener.repository;

import com.project.urlshortener.entity.ClickAnalytics;
import com.project.urlshortener.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalyticsRepository extends JpaRepository<ClickAnalytics, Long> {

    List<ClickAnalytics> findByUrlOrderByTimestampDesc(Url url);

    long countByUrl(Url url);
}
