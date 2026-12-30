CREATE TABLE `comment_emoji` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主键',
  `NAME` VARCHAR(50) NOT NULL COMMENT '表情名称',
  `CODE` VARCHAR(50) NOT NULL COMMENT '表情编码 [名称]',
  `URL` VARCHAR(1000) NOT NULL COMMENT '表情图片路径',
  `SORT` INT NOT NULL DEFAULT 99999 COMMENT '排序',
  PRIMARY KEY (`ID`),
  UNIQUE KEY `uk_comment_emoji_name` (`NAME`),
  UNIQUE KEY `uk_comment_emoji_code` (`CODE`),
  KEY `idx_comment_emoji_sort` (`SORT`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表情表';
