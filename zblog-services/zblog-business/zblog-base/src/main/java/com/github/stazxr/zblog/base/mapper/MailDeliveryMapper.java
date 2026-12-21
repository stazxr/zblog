package com.github.stazxr.zblog.base.mapper;

import com.github.stazxr.zblog.base.domain.vo.MailCenterVo.Delivery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 邮件发送记录数据访问层
 *
 * @author SunTao
 * @since 2026-12-20
 */
@Mapper
public interface MailDeliveryMapper {
    void insertMailDelivery(@Param("recipient") String recipient, @Param("category") String category,
                            @Param("result") String result, @Param("detail") String detail,
                            @Param("payload") String payload, @Param("parent") Long parentId);

    List<Delivery> selectMailDeliveryList(@Param("offset") int offset);

    String selectRetryPayload(@Param("id") Long deliveryId);

    int claimRetryPayload(@Param("id") Long deliveryId);

    int clearExpiredPayload();
}
