package com.github.stazxr.zblog.ops.service;

import com.github.stazxr.zblog.ops.domain.vo.OpsVo.Backups;

public interface BackupService {
    Backups list();
    boolean start();
    boolean verify(String id);
}
