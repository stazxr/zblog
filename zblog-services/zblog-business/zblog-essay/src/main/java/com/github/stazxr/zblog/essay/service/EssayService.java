package com.github.stazxr.zblog.essay.service;

import com.github.stazxr.zblog.core.base.BaseService;
import com.github.stazxr.zblog.essay.domain.dto.EssayDeleteDto;
import com.github.stazxr.zblog.essay.domain.dto.EssayDto;
import com.github.stazxr.zblog.essay.domain.vo.EssayVo;
import com.github.stazxr.zblog.essay.domain.entity.Essay;

import java.util.List;

/** 随笔管理业务层 */
public interface EssayService extends BaseService<Essay> {
    /** 查询随笔列表 */
    List<EssayVo> queryEssayList();

    /** 新增随笔 */
    EssayVo addEssay(EssayDto dto);

    /** 编辑随笔 */
    EssayVo editEssay(EssayDto dto);

    /** 删除随笔 */
    void deleteEssay(EssayDeleteDto dto);

    /** 公开随笔列表 */
    List<EssayVo> queryPublicEssayList();
}
