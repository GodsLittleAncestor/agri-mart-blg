package com.qst.crop.mapper;

import com.qst.crop.entity.Address;
import com.qst.crop.entity.Purchase;
import com.qst.crop.entity.PurchaseDetail;
import com.qst.crop.entity.ShoppingCart;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 地址、购物车、采购单（注解式，表结构简单）
 */
@Mapper
public interface TradeMapper {

    // ---------------- 地址 ----------------
    @Select("SELECT * FROM tb_address WHERE own_name = #{userName} ORDER BY is_default DESC, id DESC")
    List<Address> listAddress(@Param("userName") String userName);

    @Select("SELECT * FROM tb_address WHERE id = #{id}")
    Address getAddress(@Param("id") Integer id);

    @Insert("INSERT INTO tb_address(own_name, consignee, phone, address_detail, is_default) " +
            "VALUES(#{ownName}, #{consignee}, #{phone}, #{addressDetail}, #{isDefault})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertAddress(Address address);

    @Update("UPDATE tb_address SET consignee=#{consignee}, phone=#{phone}, address_detail=#{addressDetail}, " +
            "is_default=#{isDefault} WHERE id=#{id} AND own_name=#{ownName}")
    int updateAddress(Address address);

    @Delete("DELETE FROM tb_address WHERE id=#{id} AND own_name=#{ownName}")
    int deleteAddress(@Param("id") Integer id, @Param("ownName") String ownName);

    @Update("UPDATE tb_address SET is_default = 0 WHERE own_name = #{userName}")
    int clearDefault(@Param("userName") String userName);

    // ---------------- 购物车 ----------------
    @Select("SELECT c.*, o.title, o.price, o.picture FROM tb_shoppingcart c " +
            "LEFT JOIN tb_order o ON o.order_id = c.order_id WHERE c.own_name = #{userName} ORDER BY c.create_time DESC")
    List<Map<String, Object>> listCart(@Param("userName") String userName);

    @Select("SELECT * FROM tb_shoppingcart WHERE own_name=#{userName} AND order_id=#{orderId}")
    ShoppingCart findCart(@Param("userName") String userName, @Param("orderId") Integer orderId);

    @Insert("INSERT INTO tb_shoppingcart(order_id, count, own_name, create_time, update_time) " +
            "VALUES(#{orderId}, #{count}, #{ownName}, NOW(), NOW())")
    int insertCart(ShoppingCart cart);

    @Update("UPDATE tb_shoppingcart SET count = count + #{count}, update_time = NOW() WHERE shopping_id = #{shoppingId}")
    int addCartCount(@Param("shoppingId") Integer shoppingId, @Param("count") Integer count);

    @Update("UPDATE tb_shoppingcart SET count = #{count}, update_time = NOW() WHERE shopping_id = #{shoppingId} AND own_name = #{userName}")
    int updateCartCount(@Param("shoppingId") Integer shoppingId, @Param("count") Integer count, @Param("userName") String userName);

    @Delete("DELETE FROM tb_shoppingcart WHERE shopping_id = #{shoppingId} AND own_name = #{userName}")
    int deleteCart(@Param("shoppingId") Integer shoppingId, @Param("userName") String userName);

    @Delete("DELETE FROM tb_shoppingcart WHERE own_name = #{userName}")
    int clearCart(@Param("userName") String userName);

    // ---------------- 采购单 ----------------
    @Insert("INSERT INTO tb_purchase(own_name, purchase_type, total_price, address, purchase_status, create_time, update_time) " +
            "VALUES(#{ownName}, #{purchaseType}, #{totalPrice}, #{address}, #{purchaseStatus}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "purchaseId")
    int insertPurchase(Purchase purchase);

    @Insert("INSERT INTO tb_purchase_detail(purchase_id, order_id, unin_price, sum_price, count) " +
            "VALUES(#{purchaseId}, #{orderId}, #{uninPrice}, #{sumPrice}, #{count})")
    int insertDetail(PurchaseDetail detail);

    @Select("SELECT * FROM tb_purchase WHERE own_name = #{userName} ORDER BY create_time DESC")
    List<Purchase> listPurchase(@Param("userName") String userName);

    @Select("SELECT * FROM tb_purchase WHERE purchase_id = #{purchaseId}")
    Purchase getPurchase(@Param("purchaseId") Integer purchaseId);

    @Select("SELECT d.*, o.title, o.picture, o.own_name AS farmer_name FROM tb_purchase_detail d " +
            "LEFT JOIN tb_order o ON o.order_id = d.order_id WHERE d.purchase_id = #{purchaseId}")
    List<Map<String, Object>> listDetail(@Param("purchaseId") Integer purchaseId);

    @Update("UPDATE tb_purchase SET purchase_status = #{status}, update_time = NOW() WHERE purchase_id = #{purchaseId}")
    int updatePurchaseStatus(@Param("purchaseId") Integer purchaseId, @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM tb_purchase WHERE purchase_status = #{status}")
    int countPurchaseByStatus(@Param("status") Integer status);

    @Select("SELECT IFNULL(SUM(total_price), 0) FROM tb_purchase WHERE purchase_status = 2")
    java.math.BigDecimal totalSales();
}
