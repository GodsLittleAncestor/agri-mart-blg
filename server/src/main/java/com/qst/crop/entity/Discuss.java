package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识评论
 */
@Data
public class Discuss {

    private Integer discussId;

    private Integer knowledgeId;

    private String ownName;

    private String content;

    private LocalDateTime createTime;
}
