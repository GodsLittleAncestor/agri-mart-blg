package com.qst.crop.module.trade;

import com.qst.crop.common.BusinessException;
import com.qst.crop.entity.*;
import com.qst.crop.mapper.ProductMapper;
import com.qst.crop.mapper.TradeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 收货地址、购物车、下单结算
 */
@Service
@RequiredArgsConstructor
public class TradeService {

    private final TradeMapper tradeMapper;
    private final ProductMapper productMapper;

    public List<Address> addresses(String userName) {
        return tradeMapper.listAddress(userName);
    }

    public void saveAddress(Address address, String userName) {
        if (address.getConsignee() == null || address.getConsignee().isBlank()) {
            throw new BusinessException("请填写收货人");
        }
        if (address.getPhone() == null || !address.getPhone().matches("^1\\d{10}$")) {
            throw new BusinessException("请填写正确的手机号");
        }
        if (address.getAddressDetail() == null || address.getAddressDetail().isBlank()) {
            throw new BusinessException("请填写详细地址");
        }
        address.setOwnName(userName);
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }
        if (address.getIsDefault() == 1) {
            tradeMapper.clearDefault(userName);
        }
        if (address.getId() == null) {
            tradeMapper.insertAddress(address);
        } else {
            tradeMapper.updateAddress(address);
        }
    }

    public void deleteAddress(Integer id, String userName) {
        tradeMapper.deleteAddress(id, userName);
    }

    public List<Map<String, Object>> cart(String userName) {
        return tradeMapper.listCart(userName);
    }

    public void addCart(Integer orderId, Integer count, String userName) {
        if (count == null || count < 1 || count > 999) {
            throw new BusinessException("购买数量需在 1-999 之间");
        }
        ProductMapper mapper = productMapper;
        if (mapper.selectById(orderId) == null) {
            throw new BusinessException("商品不存在");
        }
        ShoppingCart exist = tradeMapper.findCart(userName, orderId);
        if (exist != null) {
            tradeMapper.addCartCount(exist.getShoppingId(), count);
        } else {
            ShoppingCart cart = new ShoppingCart();
            cart.setOrderId(orderId);
            cart.setCount(count);
            cart.setOwnName(userName);
            tradeMapper.insertCart(cart);
        }
    }

    public void updateCart(Integer shoppingId, Integer count, String userName) {
        if (count == null || count < 1 || count > 999) {
            throw new BusinessException("购买数量需在 1-999 之间");
        }
        tradeMapper.updateCartCount(shoppingId, count, userName);
    }

    public void deleteCart(Integer shoppingId, String userName) {
        tradeMapper.deleteCart(shoppingId, userName);
    }

    /** 结算：把购物车里的商品生成一张采购单 */
    @Transactional(rollbackFor = Exception.class)
    public Integer checkout(String userName, String address) {
        if (address == null || address.isBlank()) {
            throw new BusinessException("请选择收货地址");
        }
        List<Map<String, Object>> cart = tradeMapper.listCart(userName);
        if (cart.isEmpty()) {
            throw new BusinessException("购物车是空的");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> item : cart) {
            BigDecimal price = new BigDecimal(String.valueOf(item.get("price")));
            int count = Integer.parseInt(String.valueOf(item.get("count")));
            total = total.add(price.multiply(BigDecimal.valueOf(count)));
        }
        Purchase purchase = new Purchase();
        purchase.setOwnName(userName);
        purchase.setPurchaseType(1);
        purchase.setTotalPrice(total);
        purchase.setAddress(address);
        purchase.setPurchaseStatus(1);
        tradeMapper.insertPurchase(purchase);
        for (Map<String, Object> item : cart) {
            PurchaseDetail detail = new PurchaseDetail();
            detail.setPurchaseId(purchase.getPurchaseId());
            detail.setOrderId(Integer.parseInt(String.valueOf(item.get("order_id"))));
            detail.setUninPrice(new BigDecimal(String.valueOf(item.get("price"))));
            int count = Integer.parseInt(String.valueOf(item.get("count")));
            detail.setCount(count);
            detail.setSumPrice(detail.getUninPrice().multiply(BigDecimal.valueOf(count)));
            tradeMapper.insertDetail(detail);
        }
        tradeMapper.clearCart(userName);
        return purchase.getPurchaseId();
    }

    public List<Purchase> purchases(String userName) {
        return tradeMapper.listPurchase(userName);
    }

    public Map<String, Object> purchaseDetail(Integer purchaseId, String userName) {
        Purchase purchase = tradeMapper.getPurchase(purchaseId);
        if (purchase == null || !purchase.getOwnName().equals(userName)) {
            throw new BusinessException("订单不存在");
        }
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("purchase", purchase);
        result.put("details", tradeMapper.listDetail(purchaseId));
        return result;
    }

    /** 模拟支付 */
    public void pay(Integer purchaseId, String userName) {
        Purchase purchase = tradeMapper.getPurchase(purchaseId);
        if (purchase == null || !purchase.getOwnName().equals(userName)) {
            throw new BusinessException("订单不存在");
        }
        tradeMapper.updatePurchaseStatus(purchaseId, 2);
    }
}
