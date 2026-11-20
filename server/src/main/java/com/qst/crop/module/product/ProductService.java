package com.qst.crop.module.product;

import com.github.pagehelper.PageHelper;
import com.qst.crop.common.BusinessException;
import com.qst.crop.common.PageQuery;
import com.qst.crop.common.PageResult;
import com.qst.crop.entity.Order;
import com.qst.crop.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;

    public PageResult<Order> page(PageQuery query, String keyword, String farmerName, String sort) {
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<Order> list = productMapper.selectProducts(keyword, farmerName, sort);
        return PageResult.of(list);
    }

    public Order detail(Integer orderId) {
        Order order = productMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("商品不存在或已下架");
        }
        return order;
    }

    public Integer publish(Order order, String farmerName) {
        if (order.getTitle() == null || order.getTitle().isBlank()) {
            throw new BusinessException("请填写商品标题");
        }
        if (order.getPrice() == null) {
            throw new BusinessException("请填写价格");
        }
        if (order.getContent() == null || order.getContent().isBlank()) {
            throw new BusinessException("请填写商品描述");
        }
        order.setOwnName(farmerName);
        order.setType("1");
        productMapper.insert(order);
        return order.getOrderId();
    }

    public void update(Order order, String farmerName) {
        Order exist = detail(order.getOrderId());
        if (!exist.getOwnName().equals(farmerName)) {
            throw new BusinessException("只能修改自己发布的商品");
        }
        productMapper.update(order);
    }

    public void offShelf(Integer orderId, String farmerName) {
        int rows = productMapper.offShelf(orderId, farmerName);
        if (rows == 0) {
            throw new BusinessException("只能下架自己发布的商品");
        }
    }

    public List<Order> myProducts(String farmerName) {
        return productMapper.selectByFarmer(farmerName);
    }
}
