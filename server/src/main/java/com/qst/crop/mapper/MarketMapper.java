package com.qst.crop.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 农产品历史行情（tb_price，约 16 万条，2021-2023）
 */
@Mapper
public interface MarketMapper {

    @Select("SELECT prodName AS name, COUNT(*) AS cnt, COUNT(DISTINCT ROUND(avgPrice,2)) AS variety " +
            "FROM tb_price WHERE prodName IS NOT NULL AND prodName != '' " +
            "GROUP BY prodName HAVING cnt >= 50 ORDER BY variety DESC, cnt DESC LIMIT 40")
    List<Map<String, Object>> hotCrops();

    /** 按月聚合，月份格式 yyyy-MM */
    @Select("SELECT DATE_FORMAT(pubDate, '%Y-%m') AS day, ROUND(AVG(avgPrice), 2) AS price, " +
            "ROUND(MIN(lowPrice), 2) AS low, ROUND(MAX(highPrice), 2) AS high, COUNT(*) AS cnt " +
            "FROM tb_price WHERE prodName = #{crop} AND pubDate IS NOT NULL " +
            "GROUP BY DATE_FORMAT(pubDate, '%Y-%m') ORDER BY day DESC LIMIT #{months}")
    List<Map<String, Object>> monthly(@Param("crop") String crop, @Param("months") Integer months);

    /** 按日聚合（近 N 天） */
    @Select("SELECT DATE_FORMAT(pubDate, '%Y-%m-%d') AS day, ROUND(AVG(avgPrice), 2) AS price, " +
            "ROUND(MIN(lowPrice), 2) AS low, ROUND(MAX(highPrice), 2) AS high, COUNT(*) AS cnt " +
            "FROM tb_price WHERE prodName = #{crop} AND pubDate IS NOT NULL " +
            "GROUP BY DATE_FORMAT(pubDate, '%Y-%m-%d') ORDER BY day DESC LIMIT #{days}")
    List<Map<String, Object>> daily(@Param("crop") String crop, @Param("days") Integer days);

    @Select("SELECT prodName AS name, prodCat AS cat, unitInfo AS unit, place AS place, " +
            "ROUND(AVG(avgPrice), 2) AS price, MAX(pubDate) AS lastDate " +
            "FROM tb_price WHERE prodName = #{crop} GROUP BY prodName, prodCat, unitInfo, place " +
            "ORDER BY lastDate DESC LIMIT 5")
    List<Map<String, Object>> latest(@Param("crop") String crop);

    @Select("SELECT COUNT(*) FROM tb_price")
    int countAll();
}
