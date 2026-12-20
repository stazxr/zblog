package com.github.stazxr.zblog.ai.service.impl;

import com.github.stazxr.zblog.ai.domain.dto.AiConfigDto;
import com.github.stazxr.zblog.ai.domain.vo.AiConfigVo;
import com.github.stazxr.zblog.ai.mapper.AiConfigMapper;
import com.github.stazxr.zblog.ai.mapper.AiConfigMapper.Setting;
import com.github.stazxr.zblog.ai.service.AiConfigService;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import com.github.stazxr.zblog.foundation.encryption.secret.SecretService;

@Service
public class AiConfigServiceImpl implements AiConfigService {
    private final AiConfigMapper mapper;
    private final Credentials defaults;
    private final SecretService secrets;

    public AiConfigServiceImpl(AiConfigMapper mapper, @Value("${DASHSCOPE_API_KEY:}") String key,
                               @Value("${DASHSCOPE_WORKSPACE_ID:}") String workspace,
                               SecretService secrets) {
        this.mapper = mapper;
        defaults = new Credentials(workspace.trim(), key.trim());
        this.secrets = secrets;
    }

    @Override
    public Credentials current() {
        return resolve(mapper.find());
    }

    private Credentials resolve(Setting row) {
        if (row == null || row.getSecret() == null || row.getSecret().isEmpty()) {
            return defaults;
        }
        try {
            String value = secrets.decrypt("ai", row.getSecret());
            int split = value.indexOf(':');
            return new Credentials(value.substring(0, split), value.substring(split + 1));
        } catch (RuntimeException ex) {
            throw new IllegalStateException("无法读取千问配置，请检查服务端主密钥");
        }
    }

    @Override
    public AiConfigVo detail() {
        Setting row = mapper.find();
        Credentials credentials = resolve(row);
        return new AiConfigVo(MODEL, credentials.getWorkspace(), credentials.ready(), true,
                row != null && row.getSecret() != null && !row.getSecret().isEmpty(), row == null ? 0 : row.getRevision());
    }

    @Override
    @Transactional
    public AiConfigVo save(AiConfigDto dto) {
        String secret = "";
        if (!dto.isReset()) {
            String workspace = dto.getWorkspace();
            String key = dto.getApiKey();
            Assert.isTrue(workspace != null && workspace.matches("[a-zA-Z0-9-]{1,63}"), "业务空间 ID 格式错误");
            Assert.isTrue(key != null && key.matches("[!-~]{12,512}"), "请填写有效的 API Key");
            secret = secrets.encrypt("ai", workspace + ":" + key);
        }
        Long editor = SecurityUtils.getLoginId();
        mapper.init(editor);
        Assert.state(mapper.update(secret, dto.getVersion(), editor) == 1, "配置已变更，请刷新后重试");
        return detail();
    }
}
