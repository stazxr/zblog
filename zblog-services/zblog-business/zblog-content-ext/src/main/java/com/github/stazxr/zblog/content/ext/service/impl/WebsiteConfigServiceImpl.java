package com.github.stazxr.zblog.content.ext.service.impl;

import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.base.domain.entity.User;
import com.github.stazxr.zblog.base.mapper.UserMapper;
import com.github.stazxr.zblog.content.ext.converter.WebsiteConfigConverter;
import com.github.stazxr.zblog.content.ext.domain.dto.CommentEmojiDto;
import com.github.stazxr.zblog.content.ext.domain.dto.WebsiteConfigDto;
import com.github.stazxr.zblog.content.ext.domain.entity.CommentEmoji;
import com.github.stazxr.zblog.content.ext.domain.entity.WebsiteConfig;
import com.github.stazxr.zblog.content.ext.domain.error.WebsiteConfigErrorCode;
import com.github.stazxr.zblog.content.ext.domain.vo.CommentEmojiVo;
import com.github.stazxr.zblog.content.ext.domain.vo.WebsiteConfigVo;
import com.github.stazxr.zblog.content.ext.mapper.CommentEmojiMapper;
import com.github.stazxr.zblog.content.ext.mapper.WebsiteConfigMapper;
import com.github.stazxr.zblog.content.ext.service.WebsiteConfigService;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 网站配置业务实现层
 *
 * @author SunTao
 * @since 2026-08-20
 */
@Service
@RequiredArgsConstructor
public class WebsiteConfigServiceImpl implements WebsiteConfigService {
    private final WebsiteConfigMapper websiteConfigMapper;

    private final UserMapper userMapper;

    private final CommentEmojiMapper commentEmojiMapper;

    private final WebsiteConfigConverter websiteConfigConverter;

    /**
     * 查询网站配置详情
     *
     * @return WebsiteConfigVo
     */
    @Override
    public WebsiteConfigVo queryWebsiteConfigDetail() {
        WebsiteConfig websiteConfig = websiteConfigMapper.selectById(1L);
        WebsiteConfigVo websiteConfigVo = websiteConfigConverter.entityToVo(websiteConfig);
        if (websiteConfigVo != null) {
            List<CommentEmojiVo> emojiVoList = commentEmojiMapper.selectCommentEmojis();
            websiteConfigVo.setCommentEmojis(emojiVoList);
        }
        return ThrowUtils.requireNonNull(websiteConfigVo, BaseErrorCode.ECOREA001);
    }

    /**
     * 编辑网站配置
     *
     * @param websiteConfigDto 网站配置信息
     * @return 保存后的版本号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer editWebsiteConfig(WebsiteConfigDto websiteConfigDto) {
        WebsiteConfig websiteConfig = websiteConfigConverter.dtoToEntity(websiteConfigDto);
        if (websiteConfig.getFooterNavbarSwitch() == null) {
            websiteConfig.setFooterNavbarSwitch(true);
        }
        if (websiteConfig.getFriendLinkApplySwitch() == null) {
            websiteConfig.setFriendLinkApplySwitch(true);
        }
        if (websiteConfig.getHttpsSwitch() == null) {
            websiteConfig.setHttpsSwitch(false);
        }
        if (websiteConfig.getCommentGuestSwitch() == null) {
            websiteConfig.setCommentGuestSwitch(false);
        }
        if (websiteConfig.getBarrageMessageLoadSize() == null) {
            websiteConfig.setBarrageMessageLoadSize(200); // 默认 200
        }

        if (StringUtils.isBlank(websiteConfig.getWebsiteAuthorId())) {
            websiteConfig.setWebsiteAuthorId(null);
            websiteConfig.setWebsiteAuthorName(null);
            websiteConfig.setWebsiteAuthorAvatar(null);
        } else {
            User websiteAuthor = userMapper.selectUserById(Long.valueOf(websiteConfig.getWebsiteAuthorId()));
            ThrowUtils.throwIfNull(websiteAuthor, WebsiteConfigErrorCode.EWEBCA001);
            websiteConfig.setWebsiteAuthorId(String.valueOf(websiteAuthor.getId()));
            websiteConfig.setWebsiteAuthorName(websiteAuthor.getNickname());
            websiteConfig.setWebsiteAuthorAvatar(websiteAuthor.getHeadImgUrl());
        }

        ThrowUtils.throwIf(websiteConfig.getVersion() == null || websiteConfigMapper.updateById(websiteConfig) != 1,
                BaseErrorCode.ECOREA005);

        // 更新表情包
        List<CommentEmojiDto> commentEmojis = websiteConfigDto.getCommentEmojis();
        if (!commentEmojis.isEmpty()) {
            commentEmojiMapper.deleteAll();
            List<CommentEmoji> commentEmojiList = getCommentEmojis(commentEmojis);
            commentEmojiMapper.insertBatch(commentEmojiList);
        }
        return websiteConfig.getVersion();
    }

    private static List<CommentEmoji> getCommentEmojis(List<CommentEmojiDto> commentEmojis) {
        List<CommentEmoji> commentEmojiList = new ArrayList<>();
        for (int i = 0; i < commentEmojis.size(); i++) {
            CommentEmojiDto commentEmoji = commentEmojis.get(i);
            CommentEmoji emoji = new CommentEmoji();
            emoji.setId(SequenceUtils.getId());
            emoji.setName(commentEmoji.getName());
            emoji.setCode("[" + commentEmoji.getName() + "]");
            emoji.setUrl(commentEmoji.getUrl());
            emoji.setSort(i + 1);
            commentEmojiList.add(emoji);
        }
        return commentEmojiList;
    }
}
