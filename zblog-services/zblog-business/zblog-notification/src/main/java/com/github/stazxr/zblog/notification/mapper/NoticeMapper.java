package com.github.stazxr.zblog.notification.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface NoticeMapper {
    void insert(Map<String, Object> notice);

    int deliver(@Param("id") long id);

    int finish(@Param("id") long id, @Param("status") String status);

    int retry(@Param("id") long id);

    List<Map<String, Object>> inbox(@Param("uid") long uid, @Param("unread") boolean unread,
                                    @Param("offset") int offset);

    long unread(@Param("uid") long uid);

    int mark(@Param("uid") long uid, @Param("id") long id, @Param("through") boolean through,
             @Param("confirm") boolean confirm);

    List<Map<String, Object>> reports(@Param("offset") int offset);

    List<Map<String, Object>> recipients(@Param("id") long id, @Param("state") String state,
                                         @Param("offset") int offset);
}
