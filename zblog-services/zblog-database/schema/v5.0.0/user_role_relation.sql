CREATE TABLE `user_role_relation` (
  `USER_ID` BIGINT NOT NULL COMMENT '用户编号',
  `ROLE_ID` BIGINT NOT NULL COMMENT '角色编号',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  UNIQUE KEY `uk_urr_user_role` (`USER_ID`, `ROLE_ID`)
) ENGINE=INNODB ROW_FORMAT=DYNAMIC COMMENT='用户角色关联表';

CREATE INDEX idx_urr_user_del_role ON user_role_relation (`USER_ID`, `DELETED`, `ROLE_ID`);

CREATE INDEX idx_urr_role_del_user ON user_role_relation (`ROLE_ID`, `DELETED`, `USER_ID`);
