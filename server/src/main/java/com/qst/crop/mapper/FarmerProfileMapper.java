package com.qst.crop.mapper;

import com.qst.crop.entity.FarmerProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FarmerProfileMapper {

    FarmerProfile selectByFarmerName(@Param("farmerName") String farmerName);

    int insert(FarmerProfile profile);

    int update(FarmerProfile profile);

    int updateCert(@Param("farmerName") String farmerName,
                   @Param("certStatus") Integer certStatus,
                   @Param("auditRemark") String auditRemark);

    List<FarmerProfile> selectList(@Param("certStatus") Integer certStatus,
                                   @Param("level") String level);
}
