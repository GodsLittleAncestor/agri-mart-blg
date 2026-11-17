package com.qst.crop.mapper;

import com.qst.crop.entity.PresaleOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PresaleOrderMapper {

    int insert(PresaleOrder order);

    PresaleOrder selectById(@Param("presaleId") Integer presaleId);

    PresaleOrder selectByNo(@Param("presaleNo") String presaleNo);

    List<PresaleOrder> selectByUser(@Param("userName") String userName);

    List<PresaleOrder> selectBySlot(@Param("slotId") Integer slotId);

    int updatePayStatus(@Param("presaleId") Integer presaleId,
                        @Param("payStatus") Integer payStatus,
                        @Param("orderId") Integer orderId);

    int updateShipStatus(@Param("presaleId") Integer presaleId, @Param("shipStatus") Integer shipStatus);

    int closeExpired();

    int countByUser(@Param("userName") String userName);

    List<Map<String, Object>> countBySlot();
}
