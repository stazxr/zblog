package com.github.stazxr.zblog.audit.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.audit.domain.dto.SensitiveWordDto;
import com.github.stazxr.zblog.audit.domain.dto.query.SensitiveWordQueryDto;
import com.github.stazxr.zblog.audit.domain.entity.SensitiveWord;
import com.github.stazxr.zblog.audit.domain.vo.SensitiveWordVo;
import com.github.stazxr.zblog.audit.error.SensitiveWordErrorCode;
import com.github.stazxr.zblog.audit.mapper.SensitiveWordMapper;
import com.github.stazxr.zblog.audit.service.SensitiveWordService;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.util.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 敏感词管理业务实现层
 *
 * @author SunTao
 * @since 2026-07-23
 */
@Service
public class SensitiveWordServiceImpl extends BaseServiceImpl<SensitiveWordMapper, SensitiveWord> implements SensitiveWordService {

    /**
     * 分页查询敏感词列表
     *
     * @param queryDto 查询参数
     * @return IPage<SensitiveWordVo>
     */
    @Override
    public IPage<SensitiveWordVo> querySensitiveWordListByPage(SensitiveWordQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();
        if (StringUtils.isNotBlank(queryDto.getWord())) {
            queryDto.setWord(queryDto.getWord().trim());
        }

        // 分页查询
        Page<SensitiveWordVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return baseMapper.selectSensitiveWordList(page, queryDto);
    }

    /**
     * 新增敏感词
     *
     * @param sensitiveWordDto 敏感词信息
     */
    @Override
    public void addSensitiveWord(SensitiveWordDto sensitiveWordDto) {
        // 获取敏感词信息
        SensitiveWord sensitiveWord = dtoToEntity(sensitiveWordDto);
        // 新增时，不允许传入 SensitiveWordId
        ThrowUtils.when(sensitiveWord.getId() != null).system(BaseErrorCode.SCOREB001);
        // 敏感词信息检查
        checkSensitiveWord(sensitiveWord);
        sensitiveWord.setId(SequenceUtils.getId());
        // 新增敏感词
        ThrowUtils.when(baseMapper.insert(sensitiveWord) != 1).system(BaseErrorCode.SCOREA001);
    }

    /**
     * 编辑敏感词
     *
     * @param sensitiveWordDto 敏感词信息
     */
    @Override
    public void editSensitiveWord(SensitiveWordDto sensitiveWordDto) {
        // 获取敏感词信息
        SensitiveWord sensitiveWord = dtoToEntity(sensitiveWordDto);
        // 判断敏感词是否存在
        SensitiveWord dbSensitiveWord = baseMapper.selectById(sensitiveWord.getId());
        ThrowUtils.throwIfNull(dbSensitiveWord, BaseErrorCode.ECOREA001);
        // 敏感词信息检查
        checkSensitiveWord(sensitiveWord);
        // 编辑敏感词
        ThrowUtils.throwIf(sensitiveWord.getVersion() == null || baseMapper.updateById(sensitiveWord) != 1, BaseErrorCode.ECOREA005);
    }

    /**
     * 删除敏感词
     *
     * @param sensitiveWordId 敏感词id
     */
    @Override
    public void deleteSensitiveWord(Long sensitiveWordId) {
        baseMapper.deleteById(sensitiveWordId);
    }

    private void checkSensitiveWord(SensitiveWord sensitiveWord) {
        // 敏感词不能重复
        sensitiveWord.setWord(sensitiveWord.getWord().trim());
        ThrowUtils.throwIf(existsByField(SensitiveWord::getWord, sensitiveWord.getWord(), SensitiveWord::getId, sensitiveWord.getId()), SensitiveWordErrorCode.ESEWDA001);
    }

    private SensitiveWord dtoToEntity(SensitiveWordDto sensitiveWordDto) {
        SensitiveWord sensitiveWord = new SensitiveWord();
        sensitiveWord.setId(sensitiveWordDto.getId());
        sensitiveWord.setVersion(sensitiveWordDto.getVersion());
        sensitiveWord.setWord(sensitiveWordDto.getWord());
        sensitiveWord.setStatus(sensitiveWordDto.getStatus());
        sensitiveWord.setRemark(sensitiveWordDto.getRemark());
        return sensitiveWord;
    }
}
