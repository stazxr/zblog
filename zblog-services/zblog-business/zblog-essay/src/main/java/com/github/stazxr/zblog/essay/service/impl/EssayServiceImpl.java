package com.github.stazxr.zblog.essay.service.impl;

import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.essay.converter.EssayConverter;
import com.github.stazxr.zblog.essay.domain.dto.EssayDeleteDto;
import com.github.stazxr.zblog.essay.domain.dto.EssayDto;
import com.github.stazxr.zblog.file.api.model.ContentImageDto;
import com.github.stazxr.zblog.essay.domain.entity.Essay;
import com.github.stazxr.zblog.essay.domain.entity.EssayImage;
import com.github.stazxr.zblog.essay.error.EssayErrorCode;
import com.github.stazxr.zblog.essay.domain.vo.EssayVo;
import com.github.stazxr.zblog.essay.mapper.EssayMapper;
import com.github.stazxr.zblog.essay.mapper.EssayImageMapper;
import com.github.stazxr.zblog.essay.service.EssayService;
import com.github.stazxr.zblog.file.api.ContentImageApi;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** 随笔管理业务实现层 */
@Service
public class EssayServiceImpl extends BaseServiceImpl<EssayMapper, Essay> implements EssayService {
    private final EssayConverter converter;
    private final EssayImageMapper essayImageMapper;
    private final ContentImageApi imageService;

    public EssayServiceImpl(EssayConverter converter,
            EssayImageMapper essayImageMapper,
            ContentImageApi imageService) {
        this.converter = converter;
        this.essayImageMapper = essayImageMapper;
        this.imageService = imageService;
    }

    @Override
    public List<EssayVo> queryEssayList() {
        return baseMapper.selectEssayList(SecurityUtils.getLoginId());
    }

    @Override
    public List<EssayVo> queryPublicEssayList() {
        return baseMapper.selectEssayList(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EssayVo addEssay(EssayDto dto) {
        Essay item = converter.dtoToEntity(dto);
        item.setId(SequenceUtils.getId());
        ThrowUtils.when(baseMapper.insertEssay(item) != 1).system(BaseErrorCode.SCOREA001);
        saveImages(item, dto.getImages());
        EssayVo result = new EssayVo();
        result.setId(item.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EssayVo editEssay(EssayDto dto) {
        Essay item = converter.dtoToEntity(dto);
        ThrowUtils.throwIf(baseMapper.updateEssay(item, SecurityUtils.getLoginId(), dto.getUpdated()) != 1,
                EssayErrorCode.EESSYA001);
        essayImageMapper.deleteImages(item.getId());
        imageService.unlink(item.getId(), ContentImageApi.ESSAY);
        saveImages(item, dto.getImages());
        EssayVo result = new EssayVo();
        result.setId(item.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEssay(EssayDeleteDto dto) {
        ThrowUtils.throwIf(baseMapper.deleteEssay(dto.getId(), SecurityUtils.getLoginId()) != 1, BaseErrorCode.ECOREA001);
        essayImageMapper.deleteImages(dto.getId());
        imageService.unlink(dto.getId(), ContentImageApi.ESSAY);
    }

    private void saveImages(Essay essay, List<ContentImageDto> images) {
        if (images.isEmpty()) {
            ThrowUtils.throwIf(essay.getContent().isEmpty(), EssayErrorCode.EESSYA002);
            return;
        }
        HashSet<Long> seen = new HashSet<>();
        List<EssayImage> items = new ArrayList<>();
        for (ContentImageDto image : images) {
            Long imageId = imageService.lockOwnedImage(image);
            ThrowUtils.throwIf(!seen.add(imageId), EssayErrorCode.EESSYA003);
            EssayImage item = new EssayImage();
            item.setId(SequenceUtils.getId());
            item.setEssayId(essay.getId());
            item.setImageId(imageId);
            imageService.bind(imageId, essay.getId(), ContentImageApi.ESSAY);
            item.setName(image.getName());
            item.setSort(items.size() + 1);
            items.add(item);
        }
        ThrowUtils.when(essayImageMapper.insertBatchItems(items) != items.size()).system(BaseErrorCode.SCOREA001);
    }
}
