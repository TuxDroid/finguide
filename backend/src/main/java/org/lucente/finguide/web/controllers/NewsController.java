package org.lucente.finguide.web.controllers;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.lucente.finguide.domain.entities.Article;
import org.lucente.finguide.engine.services.NewsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService service;

    public NewsController(NewsService service) {
        this.service = service;
    }

    @GetMapping
    public Map<String, Object> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String lang,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) List<String> tickers,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant afterPublished,
            @RequestParam(required = false) String afterId,
            @RequestParam(defaultValue = "30") @Min(1) @Max(100) Integer limit
    ) {
        return service.search(q, lang, from, to, tickers, afterPublished, afterId, limit);
    }

    @GetMapping("/latest")
    public List<Article> latest(
            @RequestParam(required = false) String lang,
            @RequestParam(defaultValue = "30") @Min(1) @Max(100) Integer limit
    ) {
        return service.latest(lang, limit);
    }

}
