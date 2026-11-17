package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 融资意向
 */
@Data
public class FinancingIntention {

    private Integer id;

    private String userName;

    private String realName;

    private String address;

    private Integer amount;

    private String application;

    private String item;

    private Integer repaymentPeriod;

    private Integer area;

    private String phone;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
