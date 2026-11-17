package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 开订提醒订阅
 */
@Data
public class SeasonSubscribe {

    private Integer subscribeId;

    private Integer slotId;

    private String userName;

    private String phone;

    private LocalDateTime notifyAt;

    private Integer notified;

    private LocalDateTime createTime;
}
