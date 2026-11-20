package com.qst.crop.mapper;

import com.qst.crop.entity.ExpertProfile;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ExpertProfileMapper {

    /** 联查 tb_user，取真实姓名与头像 */
    List<ExpertProfile> selectAll();
}
