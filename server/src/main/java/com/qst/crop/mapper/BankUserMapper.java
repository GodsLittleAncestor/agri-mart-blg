package com.qst.crop.mapper;

import com.qst.crop.entity.BankUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BankUserMapper {

    @Select("SELECT * FROM tb_bank_user WHERE user_name = #{userName}")
    BankUser selectByUserName(@Param("userName") String userName);
}
