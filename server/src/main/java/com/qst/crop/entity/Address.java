package com.qst.crop.entity;

import lombok.Data;


/**
 * 收货地址
 */
@Data
public class Address {

    private Integer id;

    private String ownName;

    private String consignee;

    private String phone;

    private String addressDetail;

    private Integer isDefault;
}
