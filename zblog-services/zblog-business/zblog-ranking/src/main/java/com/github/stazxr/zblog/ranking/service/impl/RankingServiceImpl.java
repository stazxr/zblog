package com.github.stazxr.zblog.ranking.service.impl;

import com.github.stazxr.zblog.ranking.api.RankingApi;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.ranking.mapper.ZbArticleSampleMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import static com.github.stazxr.zblog.policy.api.PolicyValues.*;

/** 文章排行服务实现 */
@Service
public class RankingServiceImpl implements RankingApi {
    private final ZbArticleSampleMapper zbArticleSampleMapper;

    /** 注入业务依赖 */
    public RankingServiceImpl(ZbArticleSampleMapper zbArticleSampleMapper) {
        this.zbArticleSampleMapper = zbArticleSampleMapper;
    }

    private static final String[] METRICS={"viewCount","likeCount","commentCount","favoriteCount"};
    // 以站点 JVM 时区保存日末累计值，多实例通过主键合并
    @Scheduled(fixedDelay=300000,initialDelay=15000)
    @Override
    public void snapshot() {
        zbArticleSampleMapper.snapshot(LocalDate.now());
    }

    /** 保持动态排行和历史对比的原有响应字段 */
    private List<ObjectNode> current() {
        List<ObjectNode> rows = new ArrayList<>();
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        zbArticleSampleMapper.current().forEach(article -> {
            ObjectNode row = mapper.valueToTree(article);
            row.remove("cover");
            row.put("articleStatus", 5);
            if (article.getCover() != null) {
                row.putArray("coverImageList").add(article.getCover());
            }
            rows.add(row);
        });
        return rows;
    }

    static long heat(long[] x) {
        return x[0]+3*x[1]+5*x[2]+4*x[3];
    }

    @Override
    public List<ObjectNode> stats(String range,String start,String end) {
        LocalDate today=LocalDate.now(), last=today, first=today;
        switch(range) {
            case "all": return current();
            case "today": break;
            case "week": first=today.minusDays(6); break;
            case "month": first=today.minusDays(29); break;
            case "custom":
                require(start!=null && end!=null,"请选择起止日期");
                try { first=LocalDate.parse(start); last=LocalDate.parse(end); }
                catch(java.time.DateTimeException e) { throw new com.github.stazxr.zblog.foundation.validation.AssertException("日期格式错误"); }
                break;
            default: throw new com.github.stazxr.zblog.foundation.validation.AssertException("统计周期无效");
        }
        long span=ChronoUnit.DAYS.between(first,last)+1;
        require(span>0 && span<=366 && !last.isAfter(today),"仅支持截至今天的 1 至 366 天");
        int days=(int)span;
        List<ObjectNode> rows=current();
        if (rows.isEmpty()) return rows;
        LocalDate baseline=first.minusDays(days+1L);
        Map<String,Map<LocalDate,long[]>> history=new HashMap<>();
        Set<LocalDate> coverage=new HashSet<>();
        for (com.github.stazxr.zblog.ranking.domain.entity.ZbArticleSample sample : zbArticleSampleMapper.samples(baseline, last)) {
            coverage.add(sample.getSampleDay());
            long[] values = {sample.getViewsN(), sample.getLikesN(), sample.getCommentsN(), sample.getFavoritesN()};
            history.computeIfAbsent(sample.getArticleId().toString(), k -> new HashMap<>()).put(sample.getSampleDay(), values);
        }
        coverage.add(today);
        boolean previous=true;
        for(int i=0;i<=2*days;i++) {
            if (!coverage.contains(baseline.plusDays(i))) {
                if (i<days) previous=false;
                else require(false,"所选周期缺少日快照，请缩短周期或查看累计排行");
            }
        }
        Map<String,long[]> trends=new HashMap<>();
        List<ObjectNode> prior=new ArrayList<>();
        for (ObjectNode row:rows) {
            String id=row.path("id").asText();
            Map<LocalDate,long[]> values=history.computeIfAbsent(id,k->new HashMap<>());
            long[] current=new long[4];
            for(int i=0;i<4;i++) current[i]=row.path(METRICS[i]).asLong();
            values.put(today,current);
            long[] totals=new long[4], old=new long[4];
            for(int i=-days;i<days;i++) {
                LocalDate date=first.plusDays(i);
                long[] after=values.get(date),before=values.get(date.minusDays(1));
                if (after==null) continue;
                if (before==null && date.isAfter(LocalDate.parse(row.path("createdDay").asText()))) {
                    if (i<0) previous=false;
                    else require(false,"文章历史快照不完整，请查看累计排行");
                    continue;
                }
                long[] delta=new long[4];
                for(int j=0;j<4;j++) {
                    delta[j]=Math.max(0,after[j]-(before==null?0:before[j]));
                    if (i>=0) totals[j]+=delta[j]; else old[j]+=delta[j];
                }
                if (i>=0) {
                    for(String field:new String[]{"categoryName","parentCategoryName"})
                        trends.computeIfAbsent(field+row.path(field).asText(),k->new long[days])[i]+=heat(delta);
                }
            }
            ObjectNode lastRow=row.deepCopy();
            for(int i=0;i<4;i++) {
                row.put(METRICS[i],totals[i]);
                lastRow.put(METRICS[i],old[i]);
            }
            lastRow.put("score",heat(old));
            prior.add(lastRow);
        }
        for (String group:new String[]{"id","categoryName","parentCategoryName"}) {
            Map<String,ObjectNode> sums=new LinkedHashMap<>();
            for (ObjectNode item:prior) {
                ObjectNode sum=sums.computeIfAbsent(item.path(group).asText(),k->object());
                for (String metric:Arrays.asList("score","viewCount","likeCount","commentCount","favoriteCount"))
                    sum.put(metric,sum.path(metric).asLong()+item.path(metric).asLong());
                sum.put("count",sum.path("count").asInt()+1);
                sum.put("average",sum.get("score").asDouble()/sum.get("count").asInt());
                sum.put("share",sum.get("viewCount").asLong());
            }
            for(String metric:Arrays.asList("score","viewCount","likeCount","commentCount","favoriteCount","count","average","share")) {
                List<ObjectNode> sorted=new ArrayList<>(sums.values());
                sorted.sort(Comparator.comparingDouble((ObjectNode x)->x.path(metric).asDouble()).reversed());
                for(int n=0;n<sorted.size();n++) sorted.get(n).with("rank").put(metric,n+1);
            }
            for(ObjectNode item:rows) {
                String key=item.path(group).asText();
                boolean article=group.equals("id"), parent=group.equals("parentCategoryName");
                if(previous) item.set(article?"previousRanks":parent?"parentRanks":"categoryRanks",sums.get(key).get("rank"));
                if (!article) {
                    ArrayNode trend=item.putArray(parent?"parentTrend":"categoryTrend");
                    for(long value:trends.getOrDefault(group+key,new long[days])) trend.add(value);
                }
            }
        }
        return rows;
    }
}
