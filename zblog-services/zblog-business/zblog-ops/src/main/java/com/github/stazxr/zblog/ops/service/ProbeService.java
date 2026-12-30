package com.github.stazxr.zblog.ops.service;

import com.github.stazxr.zblog.ops.domain.vo.OpsVo.Check;
import java.util.List;

public interface ProbeService {
    List<Check> check();
}
