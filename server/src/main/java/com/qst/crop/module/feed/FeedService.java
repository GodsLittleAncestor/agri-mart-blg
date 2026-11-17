package com.qst.crop.module.feed;

import com.github.pagehelper.PageHelper;
import com.qst.crop.common.BusinessException;
import com.qst.crop.common.PageQuery;
import com.qst.crop.common.PageResult;
import com.qst.crop.entity.FeedPost;
import com.qst.crop.entity.FeedProduct;
import com.qst.crop.entity.Order;
import com.qst.crop.mapper.FeedMapper;
import com.qst.crop.mapper.FarmerProfileMapper;
import com.qst.crop.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 农户主页作品
 */
@Service
@RequiredArgsConstructor
public class FeedService {

    private final FeedMapper feedMapper;
    private final ProductMapper productMapper;
    private final FarmerProfileMapper farmerMapper;

    public PageResult<FeedPost> page(PageQuery query, String farmerName, String keyword) {
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        return PageResult.of(feedMapper.selectPage(farmerName, keyword));
    }

    /** 作品详情 + 挂货商品 + 作者 */
    public Map<String, Object> detail(Integer postId) {
        FeedPost post = feedMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("作品不存在");
        }
        feedMapper.incView(postId);
        List<Order> products = new ArrayList<>();
        for (FeedProduct fp : feedMapper.selectProducts(postId)) {
            Order order = productMapper.selectById(fp.getOrderId());
            if (order != null) {
                products.add(order);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("post", post);
        result.put("products", products);
        result.put("farmer", farmerMapper.selectByFarmerName(post.getFarmerName()));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer publish(FeedPost post, List<Integer> productIds, String farmerName) {
        if (post.getTitle() == null || post.getTitle().isBlank()) {
            throw new BusinessException("请填写作品标题");
        }
        post.setFarmerName(farmerName);
        if (post.getMediaType() == null) {
            post.setMediaType(1);
        }
        feedMapper.insert(post);
        if (productIds != null) {
            int sort = 1;
            for (Integer orderId : productIds.subList(0, Math.min(2, productIds.size()))) {
                feedMapper.insertProduct(post.getPostId(), orderId, sort++);
            }
        }
        return post.getPostId();
    }

    public void like(Integer postId) {
        feedMapper.incLike(postId);
    }

    public void offShelf(Integer postId, String farmerName) {
        if (feedMapper.offShelf(postId, farmerName) == 0) {
            throw new BusinessException("只能下架自己的作品");
        }
    }

    public List<FeedPost> myPosts(String farmerName) {
        return feedMapper.selectByFarmer(farmerName);
    }
}
