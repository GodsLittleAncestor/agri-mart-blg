package com.qst.crop.mapper;

import com.qst.crop.entity.TraceBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TraceBatchMapper {

    TraceBatch selectByBatchNo(@Param("batchNo") String batchNo);

    TraceBatch selectByOrderId(@Param("orderId") Integer orderId);

    TraceBatch selectById(@Param("batchId") Integer batchId);

    List<TraceBatch> selectByFarmer(@Param("farmerName") String farmerName);

    List<TraceBatch> selectByStatus(@Param("status") Integer status);

    int insert(TraceBatch batch);

    int update(TraceBatch batch);

    int submit(@Param("batchId") Integer batchId);

    int audit(@Param("batchId") Integer batchId, @Param("status") Integer status,
              @Param("auditRemark") String auditRemark);

    int countAll();

    int countByStatus(@Param("status") Integer status);
}
