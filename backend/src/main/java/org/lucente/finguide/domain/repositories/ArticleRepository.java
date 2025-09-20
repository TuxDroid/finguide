package org.lucente.finguide.domain.repositories;

import org.lucente.finguide.domain.entities.Article;
import org.lucente.finguide.domain.projections.ArticleSearchView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, String> {

    @Query(value = """
WITH filt AS (
  SELECT * FROM articles a
  WHERE ( CAST(:lang   AS text)        IS NULL OR a.language      = CAST(:lang   AS text) )
    AND ( CAST(:fromTS AS timestamptz) IS NULL OR a.published_at >= CAST(:fromTS AS timestamptz) )
    AND ( CAST(:toTS   AS timestamptz) IS NULL OR a.published_at <  CAST(:toTS   AS timestamptz) )
    AND ( CAST(:tickers AS text[])     IS NULL OR a.tickers &&       CAST(:tickers AS text[]) )
),
scored AS (
  SELECT a.*,
         websearch_to_tsquery(
           (CASE a.language WHEN 'it' THEN 'italian' ELSE 'english' END)::regconfig,
           unaccent(CAST(COALESCE(:q, '') AS text))
         ) AS q
  FROM filt a
)
SELECT a.id, a.url, a.title, a.summary, a.source, a.language, a.tickers, a.published_at,
       ts_rank_cd(a.tsv, s.q, 1)
       + (CASE WHEN COALESCE(CAST(:q AS text),'') <> '' AND a.title % CAST(:q AS text) THEN 0.05 ELSE 0 END)
       + (CASE WHEN a.published_at >= now() - interval '24 hours' THEN 0.1 ELSE 0 END) AS score
FROM scored s
JOIN articles a USING (id)
WHERE ( COALESCE(CAST(:q AS text), '') = '' OR s.q @@ a.tsv OR a.title ILIKE ('%' || CAST(:q AS text) || '%') )
  AND ( CAST(:afterPublished AS timestamptz) IS NULL
        OR (a.published_at, a.id) < (CAST(:afterPublished AS timestamptz), CAST(:afterId AS text)) )
ORDER BY score DESC, a.published_at DESC, a.id DESC
LIMIT CAST(:limit AS integer)
""", nativeQuery = true)
    List<ArticleSearchView> searchAdvanced(
            @Param("q") String q,
            @Param("lang") String lang,
            @Param("fromTS") Instant from,
            @Param("toTS") Instant to,
            @Param("tickers") String[] tickers,
            @Param("afterPublished") Instant afterPublished,
            @Param("afterId") String afterId,
            @Param("limit") int limit
    );

    @Query(value = """
      SELECT * FROM articles a
      WHERE (:lang IS NULL OR a.language = :lang)
      ORDER BY a.published_at DESC, a.id DESC
      LIMIT :limit
      """, nativeQuery = true)
    List<Article> latest(@Param("lang") String lang, @Param("limit") int limit);

}
