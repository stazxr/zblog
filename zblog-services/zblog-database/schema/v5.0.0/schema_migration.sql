CREATE TABLE schema_migration (
  version VARCHAR(32) NOT NULL PRIMARY KEY COMMENT '数据库版本',
  filename VARCHAR(200) NOT NULL COMMENT '发布或增量脚本',
  checksum CHAR(64) NOT NULL COMMENT '增量脚本 SHA-256',
  started_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  applied_at DATETIME DEFAULT NULL COMMENT '为空表示尚未成功，需人工核查'
) ENGINE=InnoDB COMMENT='数据库升级记录';
