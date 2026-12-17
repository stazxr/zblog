-- 已有专栏一次性升级，旧数据按主键回填，保留文章关联
ALTER TABLE `column` ADD COLUMN SLUG VARCHAR(100) NULL COMMENT '路径标识' AFTER NAME;
UPDATE `column` SET SLUG = CONCAT('column-', ID) WHERE SLUG IS NULL;
ALTER TABLE `column` MODIFY SLUG VARCHAR(100) NOT NULL COMMENT '路径标识',
    ADD UNIQUE KEY uk_column_slug (SLUG);

INSERT INTO i18n_message (code, locale, message, type) VALUES
('COLUMN_SLUG_EXISTS', 'zh-CN', '专栏路径标识已存在', 'common'),
('COLUMN_SLUG_EXISTS', 'en-US', 'Column slug already exists', 'common')
ON DUPLICATE KEY UPDATE message = VALUES(message);
