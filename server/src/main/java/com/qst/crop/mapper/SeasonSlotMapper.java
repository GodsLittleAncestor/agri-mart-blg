package com.qst.crop.mapper;

import com.qst.crop.entity.SeasonSlot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SeasonSlotMapper {

    List<SeasonSlot> selectOnSale();

    List<SeasonSlot> selectAllVisible();

    List<SeasonSlot> selectByFarmer(@Param("farmerName") String farmerName);

    SeasonSlot selectById(@Param("slotId") Integer slotId);

    SeasonSlot selectByNo(@Param("slotNo") String slotNo);

    int insert(SeasonSlot slot);

    int update(SeasonSlot slot);

    /** 原子扣减份额，返回 0 表示份额不足或不在开订期 */
    int takeStock(@Param("slotId") Integer slotId, @Param("count") Integer count);

    int releaseStock(@Param("slotId") Integer slotId, @Param("count") Integer count);

    int updateStatus(@Param("slotId") Integer slotId, @Param("status") Integer status,
                     @Param("auditRemark") String auditRemark);

    /** 按时间自动推进状态：开订 / 截止 / 上市 */
    int autoAdvanceStatus();

    List<SeasonSlot> selectPendingAudit();
}
