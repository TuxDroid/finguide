package org.lucente.finguide.domain.projections;

import java.time.Instant;
import java.util.List;

public interface ArticleSearchView {

    String getId();
    String getUrl();
    String getTitle();
    String getSummary();
    String getSource();
    String getLanguage();
    Instant getPublishedAt();
    String[] getTickers();
    Double getScore();

}
