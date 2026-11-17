package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * 溯源节点
 */
@Data
public class TraceNode {

    private Integer nodeId;

    private Integer batchId;

    /** plant/field/pest/harvest/process/qc/storage/logistics */
    private String nodeType;

    private String title;

    private LocalDate startDate;

    private LocalDate endDate;

    private String content;

    private String images;

    private LocalDate sortDate;

    private LocalDateTime recordedAt;

    private LocalDateTime createTime;
}
