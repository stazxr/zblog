package com.github.stazxr.zblog.ai.mapper;

import com.github.stazxr.zblog.ai.domain.dto.AssistantPolicyDto.Safety;
import com.github.stazxr.zblog.ai.domain.vo.AssistantAdminVo.*;
import lombok.Data;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface AssistantAdminMapper {
    @Data
    class Row {
        private String body;
        private int revision;
    }

    Row read(@Param("key") String key);
    void init(@Param("key") String key, @Param("editor") Long editor);
    int write(@Param("key") String key, @Param("body") String body, @Param("version") int version, @Param("editor") Long editor);
    Overview overview();
    List<Session> sessions(@Param("offset") int offset);
    int delete(@Param("sid") String sid);
    String today();
    void initDay(@Param("day") String day);
    int reserve(@Param("day") String day, @Param("guest") int guest, @Param("policy") Safety policy);
}
