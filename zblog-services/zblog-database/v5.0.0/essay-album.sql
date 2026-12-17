/*Table structure for table `essay` */
CREATE TABLE IF NOT EXISTS `essay` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '随笔id',
  `CONTENT` TEXT NOT NULL COMMENT '随笔正文',
  `MOOD` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '心情',
  `LOCATION` VARCHAR(80) NOT NULL DEFAULT '' COMMENT '位置',
  `VISIBILITY` TINYINT NOT NULL DEFAULT 0 COMMENT '可见性 0草稿 1公开 2私密',
  `PINNED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `COMMENTABLE` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许评论',
  `LIKE_COUNT` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '点赞数',
  `COMMENT_COUNT` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '评论数',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` VARCHAR(20) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` VARCHAR(20) DEFAULT NULL COMMENT '更新时间',
  `MODIFIED` BIGINT NOT NULL COMMENT '最后修改时间戳（毫秒）',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `idx_essay_user` (`CREATE_USER`, `MODIFIED`),
  KEY `idx_essay_visibility` (`VISIBILITY`, `PINNED`, `MODIFIED`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='随笔表';

/*Table structure for table `essay_image` */
CREATE TABLE IF NOT EXISTS `essay_image` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '随笔配图id',
  `ESSAY_ID` BIGINT UNSIGNED NOT NULL COMMENT '随笔id',
  `IMAGE_ID` BIGINT UNSIGNED NOT NULL COMMENT '图片id',
  `NAME` VARCHAR(255) NOT NULL COMMENT '图片名称',
  `SORT` INT(11) NOT NULL DEFAULT 99999 COMMENT '排序字段',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_essay_image` (`ESSAY_ID`, `IMAGE_ID`),
  KEY `idx_essay_image_id` (`IMAGE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='随笔配图表';

/*Table structure for table `album` */
CREATE TABLE IF NOT EXISTS `album` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '相册id',
  `NAME` VARCHAR(60) NOT NULL COMMENT '相册名称',
  `DESCRIPTION` VARCHAR(300) NOT NULL DEFAULT '' COMMENT '相册简介',
  `VISIBILITY` TINYINT NOT NULL DEFAULT 2 COMMENT '可见性 1公开 2私密',
  `COVER_ID` BIGINT UNSIGNED DEFAULT NULL COMMENT '封面照片id',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` VARCHAR(20) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` VARCHAR(20) DEFAULT NULL COMMENT '更新时间',
  `MODIFIED` BIGINT NOT NULL COMMENT '最后修改时间戳（毫秒）',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_album_name` (`CREATE_USER`, `NAME`),
  KEY `idx_album_visibility` (`VISIBILITY`, `MODIFIED`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='相册表';

/*Table structure for table `album_photo` */
CREATE TABLE IF NOT EXISTS `album_photo` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '相册照片id',
  `ALBUM_ID` BIGINT UNSIGNED NOT NULL COMMENT '相册id',
  `IMAGE_ID` BIGINT UNSIGNED NOT NULL COMMENT '图片id',
  `NAME` VARCHAR(255) NOT NULL COMMENT '图片名称',
  `SORT` INT(11) NOT NULL DEFAULT 99999 COMMENT '排序字段',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否在回收站',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` VARCHAR(20) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `idx_album_photo` (`ALBUM_ID`, `DELETED`, `SORT`),
  KEY `idx_album_image` (`IMAGE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='相册照片表';

/*Table structure for table `content_image` */
CREATE TABLE IF NOT EXISTS `content_image` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '内容图片id',
  `MIME` VARCHAR(32) NOT NULL COMMENT '图片类型',
  `CONTENT` MEDIUMBLOB NOT NULL COMMENT '图片内容',
  `CREATE_USER` BIGINT NOT NULL COMMENT '上传用户',
  `CREATE_TIME` VARCHAR(20) NOT NULL COMMENT '上传时间',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `idx_content_image_user` (`CREATE_USER`, `CREATE_TIME`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='内容图片表';

INSERT INTO i18n_message (code, locale, message, type) VALUES
('ESSAY_CONFLICT', 'zh-CN', '随笔不存在或已修改，请刷新后重试', 'common'),
('ESSAY_CONFLICT', 'en-US', 'Essay unavailable or changed', 'common'),
('ESSAY_EMPTY', 'zh-CN', '请添加随笔内容或图片', 'common'),
('ESSAY_EMPTY', 'en-US', 'Add text or an image', 'common'),
('ESSAY_IMAGE_DUPLICATE', 'zh-CN', '请勿重复选择同一张配图', 'common'),
('ESSAY_IMAGE_DUPLICATE', 'en-US', 'Duplicate essay image', 'common'),
('ALBUM_CONFLICT', 'zh-CN', '相册不存在或已修改，请刷新后重试', 'common'),
('ALBUM_CONFLICT', 'en-US', 'Album unavailable or changed', 'common'),
('ALBUM_NAME_EXISTS', 'zh-CN', '相册名称已存在', 'common'),
('ALBUM_NAME_EXISTS', 'en-US', 'Album name already exists', 'common'),
('ALBUM_NOT_EMPTY', 'zh-CN', '请先移出照片并清空回收站', 'common'),
('ALBUM_NOT_EMPTY', 'en-US', 'Remove photos and empty the trash first', 'common'),
('ALBUM_ACTION_INVALID', 'zh-CN', '照片操作或参数无效', 'common'),
('ALBUM_ACTION_INVALID', 'en-US', 'Invalid photo operation', 'common'),
('ALBUM_PHOTO_CHANGED', 'zh-CN', '照片状态已改变，请刷新后重试', 'common'),
('ALBUM_PHOTO_CHANGED', 'en-US', 'Photo changed or unavailable', 'common'),
('CONTENT_IMAGE_INVALID', 'zh-CN', '图片格式、名称或大小不符合要求', 'common'),
('CONTENT_IMAGE_INVALID', 'en-US', 'Invalid image format, name or size', 'common'),
('CONTENT_IMAGE_UNAVAILABLE', 'zh-CN', '图片不存在或不可访问', 'common'),
('CONTENT_IMAGE_UNAVAILABLE', 'en-US', 'Image unavailable', 'common')
ON DUPLICATE KEY UPDATE message = VALUES(message);

-- 仅补充随笔、相册菜单与按钮，角色授权由管理员处理。
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000009,
       4064546681645961223,
       '随笔管理',
       2,
       'ESSYQ001',
       4,
       'EssayManagement',
       'admin/content/essay/index',
       'essay',
       'icon-talk',
       550,
       1,
       0,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ESSYQ001');
SET @zb_parent9 = (SELECT id
                   FROM permission
                   WHERE perm_code = 'ESSYQ001'
                     AND deleted = 0
                   LIMIT 1);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000010,
       @zb_parent9,
       '新增随笔',
       3,
       'ESSYA001',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       10,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ESSYA001');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000998,
       @zb_parent9,
       '随笔与相册图片上传',
       3,
       'JRNLA001',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       10,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'JRNLA001');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000011,
       @zb_parent9,
       '修改随笔',
       3,
       'ESSYU001',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       11,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ESSYU001');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000012,
       @zb_parent9,
       '删除随笔',
       3,
       'ESSYD001',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       12,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ESSYD001');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000013,
       4064546681645961223,
       '相册管理',
       2,
       'ALBUQ001',
       4,
       'AlbumManagement',
       'admin/content/album/index',
       'album',
       'icon-album',
       560,
       1,
       0,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ALBUQ001');
SET @zb_parent13 = (SELECT id
                    FROM permission
                    WHERE perm_code = 'ALBUQ001'
                      AND deleted = 0
                    LIMIT 1);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000014,
       @zb_parent13,
       '新增相册',
       3,
       'ALBUA001',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       14,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ALBUA001');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000015,
       @zb_parent13,
       '修改相册',
       3,
       'ALBUU001',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       15,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ALBUU001');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000016,
       @zb_parent13,
       '删除相册',
       3,
       'ALBUD001',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       16,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ALBUD001');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000017,
       @zb_parent13,
       '管理照片',
       3,
       'ALBUU002',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       17,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ALBUU002');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000018,
       @zb_parent13,
       '删除照片',
       3,
       'ALBUD002',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       18,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'ALBUD002');
