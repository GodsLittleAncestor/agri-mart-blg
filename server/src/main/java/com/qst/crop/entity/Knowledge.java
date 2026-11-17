package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识百科
 */
@Data
public class Knowledge {

    private Integer knowledgeId;

    private String title;

    private String content;

    private String picPath;

    /** 1 文章 2 图文 3 视频 */
    private Integer contentType;

    private String ownName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
