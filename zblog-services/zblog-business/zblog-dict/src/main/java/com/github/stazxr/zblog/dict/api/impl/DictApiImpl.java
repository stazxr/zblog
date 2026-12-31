package com.github.stazxr.zblog.dict.api.impl;

import com.github.stazxr.zblog.dict.api.DictApi;
import com.github.stazxr.zblog.dict.mapper.DictMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/** 字典只读接口实现 */
@Service
public class DictApiImpl implements DictApi {
    private final DictMapper mapper;

    public DictApiImpl(DictMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public String value(String key) {
        return mapper.selectDictValueByDictKey(key);
    }

    @Override
    public List<String> values(String key) {
        return mapper.selectDictValuesByDictKey(key);
    }
}
