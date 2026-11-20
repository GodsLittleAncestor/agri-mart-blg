package com.qst.crop.mapper;

import com.qst.crop.entity.Finance;
import com.qst.crop.entity.FinanceLog;
import com.qst.crop.entity.FinanceRepayment;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface FinanceMapper {

    @Insert("INSERT INTO tb_finance(bank_id, own_name, real_name, phone, id_num, status, remark, money, rate, " +
            "repayment, purpose, repay_method, level_snapshot, sign_status, create_time, update_time, file_info, material_imgs, " +
            "combination_name1, combination_phone1, combination_idnum1, combination_name2, combination_phone2, combination_idnum2) " +
            "VALUES(#{bankId}, #{ownName}, #{realName}, #{phone}, #{idNum}, 0, #{remark}, #{money}, #{rate}, " +
            "#{repayment}, #{purpose}, #{repayMethod}, #{levelSnapshot}, 0, NOW(), NOW(), #{fileInfo}, #{materialImgs}, " +
            "#{combinationName1}, #{combinationPhone1}, #{combinationIdnum1}, #{combinationName2}, #{combinationPhone2}, #{combinationIdnum2})")
    @Options(useGeneratedKeys = true, keyProperty = "financeId")
    int insert(Finance finance);

    @Select("SELECT * FROM tb_finance WHERE finance_id = #{financeId}")
    Finance selectById(@Param("financeId") Integer financeId);

    /* 等级来源统一改为 tb_farmer_profile（权威档案） */
    @Select("SELECT f.*, b.bank_name, b.product_name, p.level, p.level_score, p.cert_status, p.origin AS farmer_origin, " +
            "p.land_area, p.annual_output, p.insurance, p.crop_category, p.years " +
            "FROM tb_finance f " +
            "LEFT JOIN tb_bank b ON b.bank_id = f.bank_id " +
            "LEFT JOIN tb_farmer_profile p ON p.farmer_name = f.own_name " +
            "WHERE f.own_name = #{ownName} ORDER BY f.create_time DESC")
    List<Map<String, Object>> selectByUser(@Param("ownName") String ownName);

    @Select("SELECT f.*, b.bank_name, b.product_name, p.level, p.level_score, p.cert_status, p.origin AS farmer_origin, " +
            "p.land_area, p.annual_output, p.insurance, p.crop_category, p.years, p.assets, p.debt, " +
            "(SELECT COUNT(*) FROM tb_finance_repayment r WHERE r.finance_id = f.finance_id) AS total_terms, " +
            "(SELECT COUNT(*) FROM tb_finance_repayment r WHERE r.finance_id = f.finance_id AND r.status = 1) AS paid_terms, " +
            "(SELECT COUNT(*) FROM tb_finance_repayment r WHERE r.finance_id = f.finance_id AND r.status = 0 AND r.due_date < CURDATE()) AS overdue_terms " +
            "FROM tb_finance f " +
            "LEFT JOIN tb_bank b ON b.bank_id = f.bank_id " +
            "LEFT JOIN tb_farmer_profile p ON p.farmer_name = f.own_name " +
            "WHERE (#{bankId} IS NULL OR f.bank_id = #{bankId}) AND (#{status} IS NULL OR f.status = #{status}) " +
            "ORDER BY f.create_time DESC")
    List<Map<String, Object>> selectForBank(@Param("bankId") Integer bankId, @Param("status") Integer status);

    /* 农户在途贷款合计（待受理/审批中/待签约/还款中） */
    @Select("SELECT IFNULL(SUM(money), 0) FROM tb_finance WHERE own_name = #{ownName} AND status IN (0, 1, 2, 3)")
    BigDecimal sumActiveByUser(@Param("ownName") String ownName);

    @Update("UPDATE tb_finance SET status = #{status}, remark = #{remark}, update_time = NOW() WHERE finance_id = #{financeId}")
    int updateStatus(@Param("financeId") Integer financeId, @Param("status") Integer status, @Param("remark") String remark);

    @Update("UPDATE tb_finance SET sign_status = 1, sign_time = NOW(), contract_no = #{contractNo}, update_time = NOW() " +
            "WHERE finance_id = #{financeId}")
    int updateSign(@Param("financeId") Integer financeId, @Param("contractNo") String contractNo);

    @Update("UPDATE tb_finance SET loan_time = NOW(), status = 3, update_time = NOW() WHERE finance_id = #{financeId}")
    int updateLoan(@Param("financeId") Integer financeId);

    /* ===== 流程日志 ===== */
    @Insert("INSERT INTO tb_finance_log(finance_id, action, operator, role, remark, create_time) " +
            "VALUES(#{financeId}, #{action}, #{operator}, #{role}, #{remark}, NOW())")
    int insertLog(FinanceLog log);

    @Select("SELECT * FROM tb_finance_log WHERE finance_id = #{financeId} ORDER BY log_id ASC")
    List<FinanceLog> listLogs(@Param("financeId") Integer financeId);

    /* ===== 还款计划 ===== */
    @Insert("INSERT INTO tb_finance_repayment(finance_id, term_no, due_date, principal, interest, total, status) " +
            "VALUES(#{financeId}, #{termNo}, #{dueDate}, #{principal}, #{interest}, #{total}, 0)")
    int insertRepayment(FinanceRepayment r);

    @Select("SELECT * FROM tb_finance_repayment WHERE finance_id = #{financeId} ORDER BY term_no ASC")
    List<FinanceRepayment> listPlan(@Param("financeId") Integer financeId);

    @Update("UPDATE tb_finance_repayment SET status = 1, pay_time = NOW() WHERE id = #{id}")
    int markRepaid(@Param("id") Integer id);

    /* 提前结清：当期正常还，未来期利息豁免（interest=0，total=principal） */
    @Update("UPDATE tb_finance_repayment SET status = 1, pay_time = NOW(), interest = 0, total = principal WHERE id = #{id}")
    int markSettledWaiveInterest(@Param("id") Integer id);

    @Select("SELECT COUNT(*) FROM tb_finance_repayment WHERE finance_id = #{financeId} AND status = 0")
    int countUnpaid(@Param("financeId") Integer financeId);

    /* ===== 管理员统计（只读） ===== */
    @Select("SELECT COUNT(*) FROM tb_finance WHERE status = #{status}")
    int countByStatus(@Param("status") Integer status);

    @Select("SELECT IFNULL(SUM(money), 0) FROM tb_finance WHERE status IN (3, 5)")
    BigDecimal totalLoan();

    @Select("SELECT b.bank_name AS name, COUNT(f.finance_id) AS value, IFNULL(SUM(f.money), 0) AS total " +
            "FROM tb_bank b LEFT JOIN tb_finance f ON f.bank_id = b.bank_id AND f.status IN (3, 5) " +
            "GROUP BY b.bank_id, b.bank_name ORDER BY value DESC")
    List<Map<String, Object>> bankDistribution();

    @Select("SELECT status AS name, COUNT(*) AS value FROM tb_finance GROUP BY status ORDER BY status")
    List<Map<String, Object>> statusDistribution();
}
