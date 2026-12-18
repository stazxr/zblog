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

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class AiConfigServiceImpl implements AiConfigService {
    private final AiConfigMapper mapper;
    private final Credentials defaults;
    private final byte[] master;
    private final SecureRandom random = new SecureRandom();

    public AiConfigServiceImpl(AiConfigMapper mapper, @Value("${DASHSCOPE_API_KEY:}") String key,
                               @Value("${DASHSCOPE_WORKSPACE_ID:}") String workspace,
                               @Value("${ZBLOG_AI_MASTER_KEY:}") String masterKey) {
        this.mapper = mapper;
        defaults = new Credentials(workspace.trim(), key.trim());
        master = Base64.getDecoder().decode(masterKey.trim());
        Assert.isTrue(master.length == 0 || master.length == 32, "AI 主密钥须为 32 字节的 Base64 编码");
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
            ByteBuffer buffer = ByteBuffer.wrap(Base64.getDecoder().decode(row.getSecret()));
            byte[] iv = new byte[12];
            buffer.get(iv);
            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);
            String value = new String(cipher(Cipher.DECRYPT_MODE, iv).doFinal(encrypted), StandardCharsets.UTF_8);
            int split = value.indexOf(':');
            return new Credentials(value.substring(0, split), value.substring(split + 1));
        } catch (GeneralSecurityException | RuntimeException ex) {
            throw new IllegalStateException("无法读取千问配置，请检查服务端主密钥");
        }
    }

    private Cipher cipher(int mode, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, new SecretKeySpec(master, "AES"), new GCMParameterSpec(128, iv));
        return cipher;
    }

    private String encrypt(String workspace, String key) {
        byte[] iv = new byte[12];
        random.nextBytes(iv);
        try {
            byte[] encrypted = cipher(Cipher.ENCRYPT_MODE, iv)
                    .doFinal((workspace + ":" + key).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(ByteBuffer.allocate(iv.length + encrypted.length)
                    .put(iv).put(encrypted).array());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("无法加密千问配置");
        }
    }

    @Override
    public AiConfigVo detail() {
        Setting row = mapper.find();
        Credentials credentials = resolve(row);
        return new AiConfigVo(MODEL, credentials.getWorkspace(), credentials.ready(), master.length == 32,
                row != null && row.getSecret() != null && !row.getSecret().isEmpty(), row == null ? 0 : row.getRevision());
    }

    @Override
    @Transactional
    public AiConfigVo save(AiConfigDto dto) {
        Assert.state(master.length == 32, "请先配置 ZBLOG_AI_MASTER_KEY");
        String secret = "";
        if (!dto.isReset()) {
            String workspace = dto.getWorkspace();
            String key = dto.getApiKey();
            Assert.isTrue(workspace != null && workspace.matches("[a-zA-Z0-9-]{1,63}"), "业务空间 ID 格式错误");
            Assert.isTrue(key != null && key.matches("[!-~]{12,512}"), "请填写有效的 API Key");
            secret = encrypt(workspace, key);
        }
        Long editor = SecurityUtils.getLoginId();
        mapper.init(editor);
        Assert.state(mapper.update(secret, dto.getVersion(), editor) == 1, "配置已变更，请刷新后重试");
        return detail();
    }
}
