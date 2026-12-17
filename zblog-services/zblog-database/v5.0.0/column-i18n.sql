-- 专栏业务提示，仅补充国际化消息，不变更专栏及关联表
INSERT INTO i18n_message (code, locale, message, type) VALUES
('COLUMN_NAME_EXISTS', 'zh-CN', '专栏名称已存在', 'common'),
('COLUMN_ARTICLE_REQUIRED', 'zh-CN', '启用专栏前请至少添加一篇文章', 'common'),
('COLUMN_ARTICLE_INVALID', 'zh-CN', '部分文章已不可用，请移除后重试', 'common'),
('COLUMN_ARTICLE_DUPLICATE', 'zh-CN', '同一专栏不能重复添加文章', 'common'),
('COLUMN_NAME_EXISTS', 'en-US', 'Column name already exists', 'common'),
('COLUMN_ARTICLE_REQUIRED', 'en-US', 'Add an article before enabling this column.', 'common'),
('COLUMN_ARTICLE_INVALID', 'en-US', 'Remove unavailable articles and try again.', 'common'),
('COLUMN_ARTICLE_DUPLICATE', 'en-US', 'Duplicate articles in this column.', 'common')
ON DUPLICATE KEY UPDATE message = VALUES(message);
