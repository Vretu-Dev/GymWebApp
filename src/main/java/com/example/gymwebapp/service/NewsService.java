package com.example.gymwebapp.service;

import com.example.gymwebapp.dto.NewsItemDto;
import com.example.gymwebapp.model.NewsItem;
import com.example.gymwebapp.repository.NewsItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsItemRepository newsItemRepository;

    public List<NewsItem> getAllNews() {
        return newsItemRepository.findAllByOrderByPublishedAtDesc();
    }

    public List<NewsItem> getLatestNews() {
        return newsItemRepository.findTop3ByOrderByPublishedAtDesc();
    }

    @Transactional
    public NewsItem addNews(NewsItemDto dto) {
        NewsItem item = NewsItem.builder()
                .title(dto.getTitle().trim())
                .category(dto.getCategory().trim())
                .content(dto.getContent().trim())
                .publishedAt(LocalDateTime.now())
                .build();
        return newsItemRepository.save(item);
    }

    @Transactional
    public void deleteNews(Long id) {
        NewsItem item = newsItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wpisu aktualności o podanym ID."));
        newsItemRepository.delete(item);
    }
}
