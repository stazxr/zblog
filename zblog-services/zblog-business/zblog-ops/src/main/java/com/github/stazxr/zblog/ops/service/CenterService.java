package com.github.stazxr.zblog.ops.service;

import com.github.stazxr.zblog.ops.domain.dto.CenterDto;
import com.github.stazxr.zblog.ops.domain.vo.CenterVo.*;
import java.util.List;

public interface CenterService {
    List<Entry> jobs(CenterDto query);
    Resources assets(CenterDto query);
    List<Seo> seo(CenterDto query);
    boolean retry(CenterDto query);
    boolean inspect(CenterDto query);
    boolean trash(CenterDto query);
    boolean restore(CenterDto query);
    boolean purge(CenterDto query);
    boolean meta(CenterDto query);
    List<Asset> library(CenterDto query);
    List<Entry> logs(CenterDto query);
    List<Entry> refs(CenterDto query);
}
