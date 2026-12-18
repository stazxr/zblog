package com.github.stazxr.zblog.ai.mapper;

import com.github.stazxr.zblog.ai.domain.vo.ConversationVo;
import com.github.stazxr.zblog.ai.domain.vo.UsageVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ConversationMapper {
    List<ConversationVo> sessions(@Param("uid") Long uid);
    List<ConversationVo> turns(@Param("uid") Long uid, @Param("sid") String sid);
    int delete(@Param("uid") Long uid, @Param("sid") String sid);
    List<ConversationVo> recent(@Param("uid") Long uid, @Param("sid") String sid);
    int append(@Param("uid") Long uid, @Param("turn") ConversationVo turn, @Param("fresh") boolean fresh);
    String memory(@Param("uid") Long uid);
    void forget(@Param("uid") Long uid);
    void remember(@Param("uid") Long uid, @Param("value") String value);
    void countUsage(UsageVo usage);
    List<UsageVo> usage();
}
