package com.qst.crop.mapper;

import com.qst.crop.entity.Bank;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BankMapper {

    List<Bank> selectAll();

    Bank selectById(@Param("bankId") Integer bankId);
}
