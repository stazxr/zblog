package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import static com.github.stazxr.zblog.base.operations.Values.*;

@Service
@RequiredArgsConstructor
public class EditorialService {
    private final JdbcTemplate db;
    private final PolicyService settings;
    private static final String LIVE = " FROM article a JOIN article_version v ON v.article_id=a.id AND v.version=a.version " +
        " WHERE a.delete_flag=0 AND a.article_status=5 AND v.article_perm<>3 ";

    private void eligible(Set<Long> ids) {
        if (ids.isEmpty()) return;
        String placeholders = String.join(",",Collections.nCopies(ids.size(),"?"));
        List<Long> found=db.queryForList("SELECT a.id"+LIVE+" AND a.id IN ("+placeholders+")",Long.class,ids.toArray());
        require(found.size()==ids.size(),"包含未发布、已撤回或私密文章，请刷新后重新选择");
    }

    private long articleId(JsonNode item, Set<Long> ids) {
        long value=item.path("articleId").asLong();
        require(value>0 && ids.add(value),"文章编号无效或重复");
        return value;
    }

    public ObjectNode position() {
        ObjectNode value=settings.read("HOME");
        if (!value.has("items")) value.put("mode","mixed").put("limit",3).putArray("items");
        return value.put("position","HOME");
    }

    @Transactional
    public ObjectNode savePosition(ObjectNode input) {
        choice(input,"position","HOME");
        ObjectNode data=object().put("mode",choice(input,"mode","manual","mixed","auto")).put("limit",number(input,"limit",1,12));
        ArrayNode items=data.putArray("items");
        require(input.path("items").isArray() && input.get("items").size()<=200,"推荐名单最多 200 项");
        Set<Long> ids=new HashSet<>();
        for (JsonNode source:input.get("items")) {
            ObjectNode item=items.addObject().put("articleId",String.valueOf(articleId(source,ids)))
                .put("enabled",bool(source,"enabled")).put("title",text(source,"title",100,false))
                .put("summary",text(source,"summary",300,false)).put("cover",image(source,"cover"))
                .put("reason",text(source,"reason",50,false));
            for (String field:new String[]{"start","end"}) {
                JsonNode time=source.path(field);
                if (time.isNull() || time.isMissingNode()) item.putNull(field);
                else {
                    require(time.isIntegralNumber() && time.asLong()>0 && time.asLong()<253402300800000L,"时间格式错误");
                    item.put(field,time.asLong());
                }
            }
            require(item.path("end").isNull() || item.path("start").asLong()<item.path("end").asLong(),"推荐结束时间必须晚于开始时间");
        }
        eligible(ids);
        return settings.update("HOME",data,number(input,"version",0,Integer.MAX_VALUE-1));
    }

    public Map<Long,JsonNode> featured(boolean authenticated) {
        ObjectNode config=position();
        String mode=config.path("mode").asText();
        int limit=config.path("limit").asInt();
        Set<Long> blocked=new HashSet<>();
        Map<Long,JsonNode> result=new LinkedHashMap<>();
        String query="SELECT a.id"+LIVE+" AND v.article_perm IN "+(authenticated?"(1,2)":"(1)");
        long now=System.currentTimeMillis();
        if (!"auto".equals(mode)) {
            for (JsonNode item:config.path("items")) {
                long key=item.path("articleId").asLong();
                blocked.add(key);
                if (result.size()<limit && item.path("enabled").asBoolean() && item.path("start").asLong()<=now &&
                    item.path("end").asLong(Long.MAX_VALUE)>now && !db.queryForList(query+" AND a.id=?",Long.class,key).isEmpty())
                    result.put(key,item);
            }
        }
        if (!"manual".equals(mode) && result.size()<limit) {
            String score="COALESCE(a.view_count,0)+3*COALESCE(a.like_count,0)+5*COALESCE(a.comment_count,0)+4*COALESCE(a.favorite_count,0)";
            for (Long key:db.queryForList(query+" ORDER BY "+score+" DESC,a.view_count DESC,CAST(a.id AS CHAR) LIMIT ?",Long.class,limit+blocked.size())) {
                if (result.size()>=limit) break;
                if (!blocked.contains(key)) result.put(key,object());
            }
        }
        return result;
    }
}
