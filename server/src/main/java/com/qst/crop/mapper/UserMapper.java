package com.qst.crop.mapper;

import com.qst.crop.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {

    User selectByUserName(@Param("userName") String userName);

    int insert(User user);

    int updatePassword(@Param("userName") String userName, @Param("password") String password);

    int updateProfile(User user);

    int updateFarmerLevel(@Param("userName") String userName, @Param("level") String level);

    List<User> selectList(@Param("keyword") String keyword, @Param("role") String role);

    int countAll();

    List<Map<String, Object>> countByRole();
}
