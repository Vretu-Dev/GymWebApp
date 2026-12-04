package com.example.gymwebapp.repository;

import com.example.gymwebapp.model.NewsItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NewsItemRepository extends JpaRepository<NewsItem, Long> {

    List<NewsItem> findAllByOrderByPublishedAtDesc();

    List<NewsItem> findTop3ByOrderByPublishedAtDesc();
}
