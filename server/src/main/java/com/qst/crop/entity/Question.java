package com.qst.crop.entity;

import lombok.Data;


/**
 * 专家问答
 */
@Data
public class Question {

    private Integer id;

    private String expertName;

    private String questioner;

    private String phone;

    private String plantName;

    private String title;

    private String question;

    private String answer;

    /** 0待答 1已答 */
    private Integer status;
}
