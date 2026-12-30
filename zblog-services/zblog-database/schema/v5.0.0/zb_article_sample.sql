CREATE TABLE IF NOT EXISTS zb_article_sample (
    sample_day  DATE   NOT NULL,
    article_id  BIGINT NOT NULL,
    views_n     BIGINT NOT NULL,
    likes_n     BIGINT NOT NULL,
    comments_n  BIGINT NOT NULL,
    favorites_n BIGINT NOT NULL,
    PRIMARY KEY (sample_day, article_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
