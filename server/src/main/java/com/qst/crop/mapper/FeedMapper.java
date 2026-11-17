package com.qst.crop.mapper;

import com.qst.crop.entity.FeedPost;
import com.qst.crop.entity.FeedProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FeedMapper {

    List<FeedPost> selectPage(@Param("farmerName") String farmerName, @Param("keyword") String keyword);

    FeedPost selectById(@Param("postId") Integer postId);

    int insert(FeedPost post);

    int update(FeedPost post);

    int offShelf(@Param("postId") Integer postId, @Param("farmerName") String farmerName);

    int incView(@Param("postId") Integer postId);

    int incLike(@Param("postId") Integer postId);

    int deleteProducts(@Param("postId") Integer postId);

    int insertProduct(@Param("postId") Integer postId, @Param("orderId") Integer orderId,
                      @Param("sortNo") Integer sortNo);

    List<FeedProduct> selectProducts(@Param("postId") Integer postId);

    List<FeedPost> selectByFarmer(@Param("farmerName") String farmerName);

    int countByFarmer(@Param("farmerName") String farmerName);
}
