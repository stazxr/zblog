CREATE TABLE `sys_props`  (
  `KEY` varchar(150) NOT NULL COMMENT 'props key',
  `VALUE` varchar(2000) DEFAULT NULL COMMENT 'props value',
  `GROUP` varchar(30) NOT NULL COMMENT 'props 所属组',
  `REMARK` varchar(300) DEFAULT NULL COMMENT '备注',
  INDEX `idx_props_key`(`KEY`) USING BTREE,
  PRIMARY KEY (`GROUP`, `KEY`)
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = '系统配置表' ROW_FORMAT = DYNAMIC;
