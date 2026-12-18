package com.github.stazxr.zblog.ai.mapper;

import org.apache.ibatis.annotations.Param;
import lombok.Data;

public interface AiConfigMapper {
    @Data
    class Setting {
        private String secret;
        private int revision;
    }

    Setting find();
    void init(@Param("editor") Long editor);
    int update(@Param("secret") String secret, @Param("version") int version, @Param("editor") Long editor);
}
