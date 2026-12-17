-- ZBlog 5.0 Admin V3 增量，先备份后执行。不要重跑全量 release.sql。
CREATE TABLE IF NOT EXISTS zb_setting
(
    setting_key varchar(32) PRIMARY KEY,
    body        JSON   NOT NULL,
    revision    INT    NOT NULL,
    editor      BIGINT NOT NULL,
    updated     TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

-- 随笔与相册请执行同目录 essay-album.sql

CREATE TABLE IF NOT EXISTS zb_article_sample
(
    sample_day  DATE   NOT NULL,
    article_id  BIGINT NOT NULL,
    views_n     BIGINT NOT NULL,
    likes_n     BIGINT NOT NULL,
    comments_n  BIGINT NOT NULL,
    favorites_n BIGINT NOT NULL,
    PRIMARY KEY (sample_day, article_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;


START TRANSACTION;
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4105514175193681928,
       4105514175193681932,
       '后台配置',
       2,
       'WEBCQ002',
       4,
       'AdminConfig',
       'admin/website/adminConfig/index',
       'admin-config',
       'icon-admin-config',
       4100,
       1,
       0,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'WEBCQ002');
SET @zb_parent0 = (SELECT id
                   FROM permission
                   WHERE perm_code = 'WEBCQ002'
                     AND deleted = 0
                   LIMIT 1);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4105514175193681929,
       @zb_parent0,
       '保存后台配置',
       3,
       'WEBCU002',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       1,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'WEBCU002');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4105514175193681930,
       4105514175193681932,
       '系统配置',
       2,
       'WEBCQ003',
       4,
       'SystemConfig',
       'admin/website/systemConfig/index',
       'system-config',
       'icon-system-config',
       4200,
       1,
       0,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'WEBCQ003');
SET @zb_parent2 = (SELECT id
                   FROM permission
                   WHERE perm_code = 'WEBCQ003'
                     AND deleted = 0
                   LIMIT 1);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4105514175193681931,
       @zb_parent2,
       '保存系统配置',
       3,
       'WEBCU003',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       3,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'WEBCU003');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000004,
       4105514175181099008,
       '推荐管理',
       2,
       'RECOQ001',
       4,
       'RecommendationManagement',
       'admin/website/recommendation/index',
       'recommendation',
       'icon-article',
       4500,
       1,
       0,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'RECOQ001');
SET @zb_parent4 = (SELECT id
                   FROM permission
                   WHERE perm_code = 'RECOQ001'
                     AND deleted = 0
                   LIMIT 1);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000005,
       @zb_parent4,
       '保存推荐',
       3,
       'RECOU001',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       5,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'RECOU001');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4900012000000000999,
       @zb_parent4,
       '推荐选文',
       3,
       'RECOQ002',
       4,
       NULL,
       NULL,
       NULL,
       NULL,
       5,
       NULL,
       1,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'RECOQ002');
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4105514175189487651,
       4105514175189487649,
       '内容分析',
       1,
       NULL,
       4,
       NULL,
       NULL,
       'content-analytics',
       'icon-analytics-content',
       82,
       NULL,
       0,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE router_path = 'content-analytics' AND pid = 4105514175189487649);
SET @zb_parent6 = (SELECT id
                   FROM permission
                   WHERE router_path = 'content-analytics'
                     AND pid = 4105514175189487649
                     AND deleted = 0
                   LIMIT 1);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4105514175189487658,
       @zb_parent6,
       '热门文章',
       2,
       'HARTQ001',
       4,
       'HotArticle',
       'admin/analytics/hotArticle/index',
       'hot-article',
       'icon-hot-article',
       820,
       1,
       0,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'HARTQ001');
SET @zb_parent7 = (SELECT id
                   FROM permission
                   WHERE perm_code = 'HARTQ001'
                     AND deleted = 0
                   LIMIT 1);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_TYPE, PERM_CODE, PERM_LEVEL, COMPONENT_NAME, COMPONENT_PATH,
                        ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME)
SELECT 4105514175189487659,
       @zb_parent6,
       '热门分类',
       2,
       'HCATQ001',
       4,
       'HotCategory',
       'admin/analytics/hotCategory/index',
       'hot-category',
       'icon-hotCategory',
       821,
       1,
       0,
       1,
       0,
       1,
       1,
       NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM permission WHERE perm_code = 'HCATQ001');
SET @zb_parent8 = (SELECT id
                   FROM permission
                   WHERE perm_code = 'HCATQ001'
                     AND deleted = 0
                   LIMIT 1);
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
COMMIT;
