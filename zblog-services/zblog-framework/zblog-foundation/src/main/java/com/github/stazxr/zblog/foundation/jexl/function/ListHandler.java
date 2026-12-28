package com.github.stazxr.zblog.foundation.jexl.function;

import com.github.stazxr.zblog.foundation.jexl.ExpressionUtils;
import com.github.stazxr.zblog.util.collection.CollectionUtils;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Jexl 扩展: List
 *
 * @author SunTao
 * @since 2022-05-23
 */
public class ListHandler {
    private static final int MAX_EXTEND = 6;

    private final static ThreadLocal<Map<String, Object>> KEYS = new ThreadLocal<>();

    private final static ThreadLocal<List<Map<String, Object>>> ORIGIN_DATA = new ThreadLocal<>();

    private final static ThreadLocal<Map<String, List<Map<String, Object>>>> RANK_KEYS = new ThreadLocal<>();

    public ListHandler() {
    }

    public static void setKeys(Map<String, Object> data) {
        KEYS.set(data);
    }

    public static void removeKeys() {
        KEYS.remove();
    }

    public static void setOriginData(List<Map<String, Object>> data) {
        removeKeys();
        removeRankKeys();
        ORIGIN_DATA.set(data);
    }

    public static void removeOriginData() {
        ORIGIN_DATA.remove();
    }

    public static void setRankKeys(Map<String, List<Map<String, Object>>> data) {
        RANK_KEYS.set(data);
    }

    public static void removeRankKeys() {
        RANK_KEYS.remove();
    }

    /**
     * 求最大值
     *
     * @param fieldName 字段名称
     * @return BigDecimal
     */
    public static BigDecimal max(String fieldName) {
        Object result = getDataFromLocal("MAX", fieldName);
        if (result != null) {
            return new BigDecimal(result.toString());
        } else {
            List<Map<String, Object>> mapList = rows();
            BigDecimal value = mapList.stream().map(row -> getBigDecimal(fieldName, row))
                    .max(BigDecimal::compareTo).orElse(null);
            if (value != null) {
                setDataFromLocal("MAX", fieldName, value);
            }
            return value;
        }
    }

    /**
     * 求最小值
     *
     * @param fieldName 字段名称
     * @return BigDecimal
     */
    public static BigDecimal min(String fieldName) {
        Object result = getDataFromLocal("MIN", fieldName);
        if (result != null) {
            return new BigDecimal(result.toString());
        } else {
            List<Map<String, Object>> mapList = rows();
            BigDecimal value = mapList.stream().map(row -> getBigDecimal(fieldName, row))
                    .min(BigDecimal::compareTo).orElse(null);
            if (value != null) {
                setDataFromLocal("MIN", fieldName, value);
            }
            return value;
        }
    }

    /**
     * 计数,参与统计的数据数
     *
     * @param fieldName 字段名称
     * @return BigDecimal
     */
    public static BigDecimal count(String fieldName) {
        Object result = getDataFromLocal("COUNT", fieldName);
        if (null != result) {
            return new BigDecimal(result.toString());
        } else {
            BigDecimal countResult = BigDecimal.valueOf(rows().size());
            setDataFromLocal("COUNT", fieldName, countResult);
            return countResult;
        }
    }

    /**
     * 求和
     *
     * @param fieldName 字段名称
     * @return BigDecimal
     */
    public static BigDecimal sum(String fieldName) {
        Object result = getDataFromLocal("SUM", fieldName);
        if (result != null) {
            return new BigDecimal(result.toString());
        } else {
            List<Map<String, Object>> mapList = rows();
            BigDecimal sumResult = mapList.stream().map((data) -> getBigDecimal(fieldName, data)).reduce(BigDecimal.ZERO, BigDecimal::add);
            setDataFromLocal("SUM", fieldName, sumResult);
            return sumResult;
        }
    }

    /**
     * 求平均数
     *
     * @param fieldName 字段名称
     * @return BigDecimal
     */
    public static BigDecimal avg(String fieldName) {
        Object result = getDataFromLocal("AVG", fieldName);
        if (null != result) {
            return new BigDecimal(result.toString());
        } else {
            List<Map<String, Object>> mapList = rows();
            if (mapList.isEmpty()) {
                return null;
            }
            BigDecimal avgResult = sum(fieldName).divide(BigDecimal.valueOf(mapList.size()), MathContext.DECIMAL128);
            setDataFromLocal("AVG", fieldName, avgResult);
            return avgResult;
        }
    }

    /**
     * 按升序取第 number 个值，名次从 1 开始，非法或越界返回 null
     *
     * @param fieldName 字段名称
     * @param number    排名
     * @return BigDecimal
     */
    public static BigDecimal rank(String fieldName, String number) {
        int position;
        try {
            position = Integer.parseInt(number);
        } catch (NumberFormatException invalid) {
            return null;
        }
        List<Map<String, Object>> data = rows();
        if (position <= 0 || position > data.size()) {
            return null;
        }
        Map<String, List<Map<String, Object>>> rankings = RANK_KEYS.get();
        if (rankings == null) {
            rankings = new HashMap<>();
            RANK_KEYS.set(rankings);
        }
        List<Map<String, Object>> sorted = rankings.computeIfAbsent(fieldName, field -> data.stream()
                .sorted(Comparator.comparing(row -> getBigDecimal(field, row))).collect(Collectors.toList()));
        return getBigDecimal(fieldName, sorted.get(position - 1));
    }

    /** 非列表表达式没有数据行。 */
    private static List<Map<String, Object>> rows() {
        List<Map<String, Object>> data = ORIGIN_DATA.get();
        return data == null ? Collections.emptyList() : data;
    }

    private static Object getDataFromLocal(String funcName, String fieldName) {
        Map<String, Object> keysMap = KEYS.get();
        return keysMap == null ? null : keysMap.get(funcName + "_" + fieldName);
    }

    private static void setDataFromLocal(String funcName, String fieldName, Object result) {
        Map<String, Object> keysMap = KEYS.get();
        if (keysMap == null) {
            keysMap = new HashMap<>(CollectionUtils.mapSize(MAX_EXTEND));
        }

        keysMap.put(funcName + "_" + fieldName, result);
        KEYS.set(keysMap);
    }


    private static BigDecimal getBigDecimal(String fieldName, Map<String, Object> data) {
        String pattern = "^[a-zA-Z\\d_\\u4e00-\\u9fa5]+$";
        if (!Pattern.matches(pattern, fieldName)) {
            String expression = "(" + fieldName + ")";
            String value = ExpressionUtils.executeExpression(expression, data);
            return new BigDecimal(value);
        } else {
            if (data != null && data.get(fieldName) != null) {
                return new BigDecimal(data.get(fieldName).toString());
            } else {
                return BigDecimal.ZERO;
            }
        }
    }


    /** 每次执行拥有独立聚合数据，嵌套的行表达式结束后恢复外层缓存。 */
    public static final class Scope implements AutoCloseable {
        private final Map<String, Object> keys = KEYS.get();
        private final List<Map<String, Object>> data = ORIGIN_DATA.get();
        private final Map<String, List<Map<String, Object>>> ranks = RANK_KEYS.get();

        public Scope() {
            removeKeys();
            removeRankKeys();
            removeOriginData();
        }

        @Override
        public void close() {
            removeKeys();
            removeRankKeys();
            removeOriginData();
            if (data != null) {
                ORIGIN_DATA.set(data);
            }
            if (keys != null) {
                KEYS.set(keys);
            }
            if (ranks != null) {
                RANK_KEYS.set(ranks);
            }
        }
    }
}
