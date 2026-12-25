package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.base.mapper.ZbArticleSampleMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import static com.github.stazxr.zblog.base.operations.Values.*;

/** 文章推荐服务实现。 */
@Service
public class EditorialServiceImpl implements EditorialService {
    private final ZbArticleSampleMapper zbArticleSampleMapper;
    private final PolicyService settings;

    /** 注入业务依赖。 */
    public EditorialServiceImpl(ZbArticleSampleMapper zbArticleSampleMapper, PolicyService settings) {
        this.zbArticleSampleMapper = zbArticleSampleMapper;
        this.settings = settings;
    }


    private void eligible(Set<Long> ids) {
        if (ids.isEmpty()) return;
        List<Long> found = zbArticleSampleMapper.selectEligible(ids);
        require(found.size()==ids.size(),"包含未发布、已撤回或私密文章，请刷新后重新选择");
    }

    private long articleId(JsonNode item, Set<Long> ids) {
        long value=item.path("articleId").asLong();
        require(value>0 && ids.add(value),"文章编号无效或重复");
        return value;
    }

    @Override
    public ObjectNode position() {
        ObjectNode value=settings.read("HOME");
        if (!value.has("items")) value.put("mode","mixed").put("limit",3).putArray("items");
        return value.put("position","HOME");
    }

    @Transactional
    @Override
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

    @Override
    public Map<Long,JsonNode> featured(boolean authenticated) {
        ObjectNode config=position();
        String mode=config.path("mode").asText();
        int limit=config.path("limit").asInt();
        Set<Long> blocked=new HashSet<>();
        Map<Long,JsonNode> result=new LinkedHashMap<>();
        long now=System.currentTimeMillis();
        if (!"auto".equals(mode)) {
            for (JsonNode item:config.path("items")) {
                long key=item.path("articleId").asLong();
                blocked.add(key);
                if (result.size()<limit && item.path("enabled").asBoolean() && item.path("start").asLong()<=now &&
                    item.path("end").asLong(Long.MAX_VALUE)>now && zbArticleSampleMapper.countVisible(authenticated, key) > 0)
                    result.put(key,item);
            }
        }
        if (!"manual".equals(mode) && result.size()<limit) {
            for (Long key:zbArticleSampleMapper.selectFeatured(authenticated, limit + blocked.size())) {
                if (result.size()>=limit) break;
                if (!blocked.contains(key)) result.put(key,object());
            }
        }
        return result;
    }
}
