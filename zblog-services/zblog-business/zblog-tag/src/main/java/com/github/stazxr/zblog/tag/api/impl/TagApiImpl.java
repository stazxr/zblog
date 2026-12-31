package com.github.stazxr.zblog.tag.api.impl;

import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.tag.api.TagApi;
import com.github.stazxr.zblog.tag.domain.entity.Tag;
import com.github.stazxr.zblog.tag.mapper.TagMapper;
import com.github.stazxr.zblog.util.html.SlugUtils;
import com.github.stazxr.zblog.util.math.MathUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** 解析文章编辑器提交的已有标签和自定义标签 */
@Service
public class TagApiImpl implements TagApi {
    private final TagMapper tagMapper;

    public TagApiImpl(TagMapper tagMapper) {
        this.tagMapper = tagMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Set<Long> resolveTagIds(List<String> tags) {
        Set<Long> ids = new LinkedHashSet<>();
        for (String value : new LinkedHashSet<>(tags)) {
            if (MathUtils.isPositiveInteger(value)) {
                Long id = Long.valueOf(value);
                if (tagMapper.selectById(id) != null) {
                    ids.add(id);
                    continue;
                }
            }
            Tag existing = tagMapper.selectByTagName(value);
            ids.add(existing == null ? createTag(value) : existing.getId());
        }
        return ids;
    }

    /**
     * 创建标签，路径标识冲突时追加序号
     *
     * @param name 标签名称
     * @return 新标签编号
     */
    private Long createTag(String name) {
        String base = SlugUtils.toSlug(name);
        String slug = base;
        int suffix = 1;
        while (tagMapper.selectByTagSlug(slug) != null) {
            slug = base + "-" + suffix++;
        }

        Tag tag = new Tag();
        tag.setId(SequenceUtils.getId());
        tag.setName(name);
        tag.setSlug(slug);
        tag.setSeoSearch(false);
        tag.setEnabled(true);
        tagMapper.insert(tag);
        return tag.getId();
    }
}
