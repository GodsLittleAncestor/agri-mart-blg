package com.qst.crop.module.market;

import com.qst.crop.common.BusinessException;
import com.qst.crop.mapper.MarketMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 行情与智能：月度走势 + 未来 3 个月趋势外推
 * 方法可解释：近 3 个月均价 + 斜率修正，不用黑盒模型。
 */
@Service
@RequiredArgsConstructor
public class MarketService {

    private final MarketMapper marketMapper;

    public List<Map<String, Object>> crops() {
        return marketMapper.hotCrops();
    }

    public Map<String, Object> trend(String crop, Integer months, String granularity) {
        boolean monthly = !"day".equalsIgnoreCase(granularity);
        List<Map<String, Object>> rows = monthly
                ? marketMapper.monthly(crop, months == null || months <= 0 ? 12 : Math.min(months, 36))
                : marketMapper.daily(crop, months == null || months <= 0 ? 30 : Math.min(months, 180));
        if (rows.isEmpty()) {
            throw new BusinessException("没有找到该品种的行情数据");
        }
        Collections.reverse(rows);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("crop", crop);
        result.put("granularity", monthly ? "month" : "day");
        result.put("points", rows);

        Map<String, Object> last = rows.get(rows.size() - 1);
        result.put("lastPrice", last.get("price"));
        result.put("lastDay", last.get("day"));
        result.put("low", last.get("low"));
        result.put("high", last.get("high"));
        if (rows.size() > 1) {
            BigDecimal prev = decimal(rows.get(rows.size() - 2).get("price"));
            BigDecimal cur = decimal(last.get("price"));
            if (prev.compareTo(BigDecimal.ZERO) > 0) {
                result.put("changePercent", cur.subtract(prev)
                        .multiply(new BigDecimal("100")).divide(prev, 2, RoundingMode.HALF_UP));
            }
        }
        return result;
    }

    /** 未来 3 个月：近 3 月均价 + 近两段均价的差作为月均变化 */
    public Map<String, Object> forecast(String crop) {
        List<Map<String, Object>> rows = marketMapper.monthly(crop, 8);
        if (rows.size() < 4) {
            throw new BusinessException("历史数据不足 4 个月，暂不做预测");
        }
        Collections.reverse(rows);
        List<BigDecimal> prices = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            prices.add(decimal(row.get("price")));
            labels.add(String.valueOf(row.get("day")));
        }
        int n = prices.size();
        BigDecimal ma3 = average(prices.subList(n - 3, n));
        BigDecimal prev3 = average(prices.subList(Math.max(n - 6, 0), n - 3));
        BigDecimal slope = ma3.subtract(prev3).divide(new BigDecimal("3"), 4, RoundingMode.HALF_UP);

        List<Map<String, Object>> points = new ArrayList<>();
        BigDecimal current = ma3;
        String lastMonth = labels.get(n - 1);
        for (int i = 1; i <= 3; i++) {
            current = current.add(slope);
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("day", nextMonth(lastMonth, i));
            p.put("price", current.setScale(2, RoundingMode.HALF_UP));
            points.add(p);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("crop", crop);
        result.put("ma3", ma3.setScale(2, RoundingMode.HALF_UP));
        result.put("slope", slope.setScale(4, RoundingMode.HALF_UP));
        result.put("method", "近 3 个月均价 " + ma3.setScale(2, RoundingMode.HALF_UP)
                + " 元，月均变化 " + slope.setScale(4, RoundingMode.HALF_UP) + " 元，按趋势外推 3 个月");
        result.put("points", points);
        result.put("notice", "预测基于历史均价的统计外推，仅供参考，不构成价格承诺。");
        return result;
    }

    public Map<String, Object> overview() {
        List<Map<String, Object>> hot = marketMapper.hotCrops();
        List<Map<String, Object>> cards = new ArrayList<>();
        for (int i = 0; i < Math.min(6, hot.size()); i++) {
            String name = String.valueOf(hot.get(i).get("name"));
            List<Map<String, Object>> rows = marketMapper.monthly(name, 2);
            Map<String, Object> card = new LinkedHashMap<>();
            card.put("crop", name);
            card.put("rows", hot.get(i).get("cnt"));
            if (!rows.isEmpty()) {
                card.put("price", rows.get(0).get("price"));
                card.put("day", rows.get(0).get("day"));
            }
            if (rows.size() > 1) {
                BigDecimal cur = decimal(rows.get(0).get("price"));
                BigDecimal prev = decimal(rows.get(1).get("price"));
                if (prev.compareTo(BigDecimal.ZERO) > 0) {
                    card.put("changePercent", cur.subtract(prev)
                            .multiply(new BigDecimal("100")).divide(prev, 2, RoundingMode.HALF_UP));
                }
            }
            cards.add(card);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", marketMapper.countAll());
        result.put("cards", cards);
        return result;
    }

    private String nextMonth(String month, int offset) {
        try {
            String[] parts = month.split("-");
            int year = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);
            m += offset;
            while (m > 12) {
                m -= 12;
                year++;
            }
            return String.format("%d-%02d", year, m);
        } catch (Exception e) {
            return month + "+" + offset;
        }
    }

    private BigDecimal decimal(Object o) {
        return o == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(o));
    }

    private BigDecimal average(List<BigDecimal> list) {
        if (list.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal b : list) {
            sum = sum.add(b);
        }
        return sum.divide(new BigDecimal(list.size()), 4, RoundingMode.HALF_UP);
    }
}
