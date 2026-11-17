package com.qst.crop.mapper;

import com.qst.crop.entity.Finance;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface FinanceMapper {

    @Insert("INSERT INTO tb_finance(bank_id, own_name, real_name, phone, id_num, status, remark, money, rate, " +
            "repayment, create_time, update_time, file_info) VALUES(#{bankId}, #{ownName}, #{realName}, #{phone}, " +
            "#{idNum}, 0, #{remark}, #{money}, #{rate}, #{repayment}, NOW(), NOW(), #{fileInfo})")
    @Options(useGeneratedKeys = true, keyProperty = "financeId")
    int insert(Finance finance);

    @Select("SELECT * FROM tb_finance WHERE finance_id = #{financeId}")
    Finance selectById(@Param("financeId") Integer financeId);

    @Select("SELECT f.*, b.bank_name, u.farmer_level AS level, b.rate AS bank_rate FROM tb_finance f " +
            "LEFT JOIN tb_bank b ON b.bank_id = f.bank_id " +
            "LEFT JOIN tb_user u ON u.user_name = f.own_name " +
            "WHERE f.own_name = #{ownName} ORDER BY f.create_time DESC")
    List<Map<String, Object>> selectByUser(@Param("ownName") String ownName);

    @Select("SELECT f.*, b.bank_name, u.farmer_level AS level, u.phone AS user_phone FROM tb_finance f " +
            "LEFT JOIN tb_bank b ON b.bank_id = f.bank_id " +
            "LEFT JOIN tb_user u ON u.user_name = f.own_name " +
            "WHERE (#{bankId} IS NULL OR f.bank_id = #{bankId}) AND (#{status} IS NULL OR f.status = #{status}) " +
            "ORDER BY f.create_time DESC")
    List<Map<String, Object>> selectForBank(@Param("bankId") Integer bankId, @Param("status") Integer status);

    @Update("UPDATE tb_finance SET status = #{status}, remark = #{remark}, update_time = NOW() WHERE finance_id = #{financeId}")
    int updateStatus(@Param("financeId") Integer financeId, @Param("status") Integer status, @Param("remark") String remark);

    @Select("SELECT COUNT(*) FROM tb_finance WHERE status = #{status}")
    int countByStatus(@Param("status") Integer status);

    @Select("SELECT IFNULL(SUM(money), 0) FROM tb_finance WHERE status = 3")
    java.math.BigDecimal totalLoan();
}
