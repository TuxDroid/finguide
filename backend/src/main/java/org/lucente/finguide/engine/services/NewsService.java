package org.lucente.finguide.engine.services;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.lucente.finguide.domain.entities.Article;
import org.lucente.finguide.domain.repositories.ArticleRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class NewsService {

    private final ArticleRepository repo;

    public NewsService(ArticleRepository repo) {
        this.repo = repo;
    }

    public Map<String, Object> search(
            String q,
            String lang,
            Instant from,
            Instant to,
            List<String> tickers,
            Instant afterPublished,
            String afterId,
            @Min(1) @Max(100) Integer limit
    ) {
        int lim = limit == null ? 30 : Math.max(1, Math.min(limit, 50));
        String[] tickersArr = (tickers == null || tickers.isEmpty())
                ? null
                : tickers.toArray(String[]::new);

        var items = repo.searchAdvanced(
                q == null ? "" : q.trim(),
                (lang == null || lang.isBlank()) ? null : lang.trim().toLowerCase(),
                from, to, tickersArr, afterPublished, afterId, lim
        );

        String nextAfterId = items.isEmpty() ? null : items.get(items.size() - 1).getId();
        Instant nextAfterPublished = items.isEmpty() ? null : items.get(items.size() - 1).getPublishedAt();

        return Map.of(
                "items", items,
                "nextAfterId", nextAfterId,
                "nextAfterPublished", nextAfterPublished
        );
    }

    public List<Article> latest(String lang, Integer limit) {
        int lim = limit == null ? 30 : Math.max(1, Math.min(limit, 50));
        return repo.latest((lang == null || lang.isBlank()) ? null : lang.trim().toLowerCase(), lim);
    }

}
