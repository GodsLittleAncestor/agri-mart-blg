package com.qst.crop.mapper;

import com.qst.crop.entity.TraceNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TraceNodeMapper {

    List<TraceNode> selectByBatchId(@Param("batchId") Integer batchId);

    int insert(TraceNode node);

    int update(TraceNode node);

    int deleteByNodeId(@Param("nodeId") Integer nodeId);

    List<String> selectTypes(@Param("batchId") Integer batchId);

    int countByBatch(@Param("batchId") Integer batchId);
}
