package com.github.stazxr.zblog.base.adapter;

import com.github.stazxr.zblog.policy.api.PolicyApi;

import com.github.stazxr.zblog.dict.api.DictApi;
import com.github.stazxr.zblog.file.spi.FileUploadPolicy;
import org.springframework.stereotype.Component;

import java.util.Collection;

/** 使用系统策略和文件类型字典校验上传请求 */
@Component
public class SystemFileUploadPolicy implements FileUploadPolicy {
    private final PolicyApi policies;
    private final DictApi dictApi;

    public SystemFileUploadPolicy(PolicyApi policies, DictApi dictApi) {
        this.policies = policies;
        this.dictApi = dictApi;
    }

    @Override
    public void checkUpload(long maxSize, long totalSize) {
        policies.checkUpload(maxSize, totalSize);
    }

    @Override
    public Collection<String> allowedTypes() {
        return dictApi.values("FILE_UPLOAD_WHITE_LIST");
    }
}
