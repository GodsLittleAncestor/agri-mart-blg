package com.qst.crop.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface StatsMapper {

    @Select("SELECT COUNT(*) FROM tb_user")
    int users();

    @Select("SELECT COUNT(*) FROM tb_order WHERE type = '1'")
    int products();

    @Select("SELECT COUNT(*) FROM tb_presale_order")
    int presales();

    @Select("SELECT COUNT(*) FROM tb_trace_batch WHERE status = 2")
    int publishedBatches();

    @Select("SELECT COUNT(*) FROM tb_farmer_profile WHERE cert_status = 1")
    int pendingFarmers();

    @Select("SELECT COUNT(*) FROM tb_season_slot WHERE status = 1")
    int pendingSlots();

    @Select("SELECT COUNT(*) FROM tb_trace_batch WHERE status = 1")
    int pendingBatches();

    @Select("SELECT COUNT(*) FROM tb_finance WHERE status = 0")
    int pendingLoans();

    @Select("SELECT COUNT(*) FROM tb_expert_cert WHERE status = 1")
    int pendingExpertCerts();

    @Select("SELECT DATE_FORMAT(create_time, '%m-%d') AS day, COUNT(*) AS value FROM tb_presale_order " +
            "GROUP BY DATE_FORMAT(create_time, '%m-%d') ORDER BY day DESC LIMIT 7")
    List<Map<String, Object>> presaleTrend();
}
