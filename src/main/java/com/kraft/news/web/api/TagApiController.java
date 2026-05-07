package com.kraft.news.web.api;

import com.kraft.news.domain.tag.Tag;
import com.kraft.news.domain.tag.TagRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/news/tags")
public class TagApiController {

    private final TagRepository tagRepository;

    public TagApiController(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public record TagResponse(Long id, String name) {
    }

    @GetMapping
    public List<TagResponse> list() {
        return tagRepository.findAll().stream()
                .map(t -> new TagResponse(t.getId(), t.getName()))
                .sorted((a, b) -> a.name().compareTo(b.name()))
                .toList();
    }
}
