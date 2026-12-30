CREATE TABLE `article_tag_relation` (
  `ARTICLE_ID` BIGINT NOT NULL COMMENT '文章编号',
  `TAG_ID` BIGINT NOT NULL COMMENT '标签编号',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除'
) ENGINE=INNODB ROW_FORMAT=DYNAMIC COMMENT='文章标签关联表';

CREATE INDEX idx_atr_article_del_tag ON article_tag_relation (`ARTICLE_ID`, `DELETED`, `TAG_ID`);

CREATE INDEX idx_atr_tag_del_article ON article_tag_relation (`TAG_ID`, `DELETED`, `ARTICLE_ID`);
