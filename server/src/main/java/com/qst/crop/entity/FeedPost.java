package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 农户作品
 */
@Data
public class FeedPost {

    private Integer postId;

    /** 作者 */
    private String farmerName;

    private String title;

    private String content;

    /** 1 图文 2 视频 */
    private Integer mediaType;

    private String cover;

    private String videoUrl;

    private String images;

    private Integer viewCount;

    private Integer likeCount;

    /** 0草稿 1已发布 2已下架 */
    private Integer status;

    private String auditRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
