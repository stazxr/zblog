package com.github.stazxr.zblog.policy.service.impl;

import com.github.stazxr.zblog.policy.service.PolicyService;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.policy.mapper.ZbSettingMapper;
import com.github.stazxr.zblog.log.mapper.LogChangeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.github.stazxr.zblog.policy.domain.entity.ZbSetting;
import static com.github.stazxr.zblog.policy.api.PolicyValues.*;

/** 配置策略服务实现 */
@Service
public class PolicyServiceImpl implements PolicyService {
    private final ZbSettingMapper zbSettingMapper;
    private final LogChangeMapper logChangeMapper;

    /** 注入业务依赖 */
    public PolicyServiceImpl(ZbSettingMapper zbSettingMapper, LogChangeMapper logChangeMapper) {
        this.zbSettingMapper = zbSettingMapper;
        this.logChangeMapper = logChangeMapper;
    }


    @Override
    public ObjectNode read(String key) {
        ZbSetting setting = zbSettingMapper.selectById(key);
        return setting == null ? object().put("version", 0) : parse(setting.getBody()).put("version", setting.getRevision());
    }

    @Override
    public ObjectNode system() {
        return read("system");
    }

    @Override
    public ObjectNode detail() {
        ObjectNode data = system();
        if (data.path("version").asInt() != 0) return data;
        return data.put("registration",false).put("maxFailCount",99).put("lockMinutes",5)
            .put("passwordMinLength",6).put("passwordDays",90).put("fileMiB",10).put("requestMiB",20)
            .put("articleReview",true).put("commentReview",false).put("maintenance",false).put("notice","");
    }

    @Override
    @Transactional
    public ObjectNode update(String key, ObjectNode data, int version) {
        ObjectNode previous = read(key);
        zbSettingMapper.ensureSetting(key, SecurityUtils.getLoginId());
        int changed = zbSettingMapper.saveVersion(
            data.toString(),SecurityUtils.getLoginId(),key,version);
        require(changed==1,"配置已更新，请重新读取");
        recordChanges(key, previous, data);
        return object().put("version",version+1);
    }

    /**
     * 仅记录受控策略中的布尔值与整数。文本、地址及密钥不保存原文。
     * @param key 配置模块
     * @param previous 更新前的快照
     * @param current 已通过校验的提交值
     */
    private void recordChanges(String key, ObjectNode previous, ObjectNode current) {
        if (!java.util.Arrays.asList("logs", "log_alert", "admin", "system").contains(key)) {
            return;
        }
        current.fields().forEachRemaining(entry -> {
            String field = entry.getKey();
            com.fasterxml.jackson.databind.JsonNode before = previous.path(field);
            com.fasterxml.jackson.databind.JsonNode after = entry.getValue();
            if (!before.equals(after)) {
                logChangeMapper.saveSettingChange(
                        org.slf4j.MDC.get("traceId"), key, SecurityUtils.getUserName(), field,
                        before.isMissingNode() ? "未配置" : display(before), display(after));
            }
        });
    }

    /** @return 可展示的配置值，文本只标记发生过变更 */
    private String display(com.fasterxml.jackson.databind.JsonNode node) {
        return node.isBoolean() || node.isIntegralNumber() ? node.asText() : "已隐藏";
    }

    @Transactional
    @Override
    public ObjectNode saveAdmin(ObjectNode input) {
        ObjectNode data = object().put("title",text(input,"title",30,true))
            .put("copyright",text(input,"copyright",80,false)).put("icp",text(input,"icp",50,false))
            .put("mode",choice(input,"mode","light","dark","system"))
            .put("size",choice(input,"size","Default","Medium","Small","Mini"))
            .put("accent",choice(input,"accent","#2366dc","#08796c","#6946c5","#bc355d","#ab570c"));
        for (String name : new String[]{"subtitle","watermarkText"}) data.put(name,text(input,name,30,false));
        for (String name : new String[]{"logo","favicon"}) data.put(name,image(input,name));
        for (String name : new String[]{"collapsed","restore","footer","watermark","statistics","trend","articles","todos","recent"})
            data.put(name,bool(input,name));
        return update("admin",data,number(input,"version",0,Integer.MAX_VALUE-1));
    }

    @Transactional
    @Override
    public ObjectNode saveSystem(ObjectNode input) {
        ObjectNode data = object();
        for (String name : new String[]{"registration","articleReview","commentReview","maintenance"}) data.put(name,bool(input,name));
        data.put("maxFailCount",number(input,"maxFailCount",0,99)).put("lockMinutes",number(input,"lockMinutes",1,1440))
            .put("passwordMinLength",number(input,"passwordMinLength",6,20)).put("passwordDays",number(input,"passwordDays",1,3650));
        int file = number(input,"fileMiB",1,2048);
        data.put("fileMiB",file).put("requestMiB",number(input,"requestMiB",file,4096))
            .put("notice",text(input,"notice",300,data.get("maintenance").asBoolean()));
        return update("system",data,number(input,"version",0,Integer.MAX_VALUE-1));
    }

    @Override
    public void checkUpload(long size, long total) {
        ObjectNode data = system();
        if (data.path("version").asInt()==0) return;
        require(size <= data.get("fileMiB").asLong()*1048576L && total <= data.get("requestMiB").asLong()*1048576L,"上传大小超过系统限制");
    }

    @Override
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public int lockAlertVersion() {
        return zbSettingMapper.lockAlertVersion();
    }
}
