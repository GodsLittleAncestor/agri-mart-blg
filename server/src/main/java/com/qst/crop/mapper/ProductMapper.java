package com.qst.crop.mapper;

import com.qst.crop.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProductMapper {

    List<Order> selectProducts(@Param("keyword") String keyword,
                               @Param("farmerName") String farmerName,
                               @Param("sort") String sort);

    Order selectById(@Param("orderId") Integer orderId);

    int insert(Order order);

    int update(Order order);

    int offShelf(@Param("orderId") Integer orderId, @Param("ownName") String ownName);

    List<Order> selectByFarmer(@Param("farmerName") String farmerName);

    int countProducts();

    List<Map<String, Object>> countByFarmer();
}
