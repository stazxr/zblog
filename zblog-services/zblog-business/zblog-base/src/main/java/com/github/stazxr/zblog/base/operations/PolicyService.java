package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static com.github.stazxr.zblog.base.operations.Values.*;

@Service
@RequiredArgsConstructor
public class PolicyService {
    private final JdbcTemplate db;

    public ObjectNode read(String key) {
        List<ObjectNode> rows = db.query("SELECT body,revision FROM zb_setting WHERE setting_key=?",
            (rs,i) -> parse(rs.getString(1)).put("version",rs.getInt(2)),key);
        return rows.isEmpty() ? object().put("version",0) : rows.get(0);
    }

    public ObjectNode system() { return read("system"); }

    public ObjectNode detail() {
        ObjectNode data = system();
        if (data.path("version").asInt() != 0) return data;
        return data.put("registration",false).put("maxFailCount",99).put("lockMinutes",5)
            .put("passwordMinLength",6).put("passwordDays",90).put("fileMiB",10).put("requestMiB",20)
            .put("articleReview",true).put("commentReview",false).put("maintenance",false).put("notice","");
    }

    ObjectNode update(String key, ObjectNode data, int version) {
        db.update("INSERT INTO zb_setting(setting_key,body,revision,editor) VALUES (?,'{}',0,?) ON DUPLICATE KEY UPDATE setting_key=setting_key",key,SecurityUtils.getLoginId());
        int changed = db.update("UPDATE zb_setting SET body=?,revision=revision+1,editor=? WHERE setting_key=? AND revision=?",
            data.toString(),SecurityUtils.getLoginId(),key,version);
        require(changed==1,"配置已更新，请重新读取");
        return object().put("version",version+1);
    }

    @Transactional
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

    public void checkUpload(long size, long total) {
        ObjectNode data = system();
        if (data.path("version").asInt()==0) return;
        require(size <= data.get("fileMiB").asLong()*1048576L && total <= data.get("requestMiB").asLong()*1048576L,"上传大小超过系统限制");
    }
}
