package com.qst.crop.module.trace;

import com.qst.crop.common.BusinessException;
import com.qst.crop.common.StatusCode;
import com.qst.crop.entity.FarmerProfile;
import com.qst.crop.entity.Order;
import com.qst.crop.entity.TraceBatch;
import com.qst.crop.entity.TraceNode;
import com.qst.crop.mapper.FarmerProfileMapper;
import com.qst.crop.mapper.ProductMapper;
import com.qst.crop.mapper.TraceBatchMapper;
import com.qst.crop.mapper.TraceNodeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RequiredArgsConstructor
@Service
public class TraceService {

    private final TraceBatchMapper batchMapper;
    private final TraceNodeMapper nodeMapper;
    private final ProductMapper productMapper;
    private final FarmerProfileMapper farmerMapper;
    private final com.qst.crop.mapper.UserMapper userMapper;

    /** 六个必填节点 */
    public static final List<String> REQUIRED_TYPES =
            List.of("plant", "field", "harvest", "process", "qc", "logistics");

    public static final Map<String, String> TYPE_NAMES = new LinkedHashMap<>() {{
        put("plant", "种植/育苗");
        put("field", "田间管理");
        put("pest", "病虫害防治");
        put("harvest", "采收");
        put("process", "加工/分拣");
        put("qc", "质检");
        put("storage", "仓储");
        put("logistics", "物流");
    }};

    /** 公开：按批次号查看完整溯源 */
    public Map<String, Object> view(String batchNo) {
        TraceBatch batch = batchMapper.selectByBatchNo(batchNo);
        if (batch == null) {
            throw new BusinessException("批次不存在");
        }
        if (batch.getStatus() == null || batch.getStatus() != 2) {
            throw new BusinessException("该批次暂未通过审核，无法查看");
        }
        List<TraceNode> nodes = nodeMapper.selectByBatchId(batch.getBatchId());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("batch", batch);
        result.put("nodes", fillNodeNames(nodes));
        result.put("farmer", farmerMapper.selectByFarmerName(batch.getFarmerName()));
        result.put("farmerUser", userMapper.selectByUserName(batch.getFarmerName()));
        result.put("product", batch.getOrderId() == null ? null : productMapper.selectById(batch.getOrderId()));
        result.put("timeline", buildTimeline(nodes));
        return result;
    }

    /** 公开：商品详情页的溯源摘要（前 3 个节点） */
    public Map<String, Object> summary(Integer orderId) {
        TraceBatch batch = batchMapper.selectByOrderId(orderId);
        if (batch == null || batch.getStatus() == null || batch.getStatus() != 2) {
            return null;
        }
        List<TraceNode> nodes = nodeMapper.selectByBatchId(batch.getBatchId());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("batch", batch);
        result.put("nodes", fillNodeNames(nodes.subList(0, Math.min(3, nodes.size()))));
        result.put("farmer", farmerMapper.selectByFarmerName(batch.getFarmerName()));
        result.put("farmerUser", userMapper.selectByUserName(batch.getFarmerName()));
        result.put("nodeTotal", nodes.size());
        return result;
    }

    /** 农户：建批次 */
    public Integer createBatch(TraceBatch batch, String farmerName) {
        if (batch.getOrderId() == null) {
            throw new BusinessException("请选择要溯源的已发布商品");
        }
        if (batchMapper.selectByOrderId(batch.getOrderId()) != null) {
            throw new BusinessException("该商品已经建过批次，一个销售单只能建一个批次");
        }
        batch.setFarmerName(farmerName);
        batch.setBatchNo("TR-" + LocalDate.now().getYear() + "-"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss")));
        batchMapper.insert(batch);
        return batch.getBatchId();
    }

    public void updateBatch(TraceBatch batch, String farmerName) {
        TraceBatch exist = requireOwn(batch.getBatchId(), farmerName);
        if (exist.getStatus() != null && exist.getStatus() == 1) {
            throw new BusinessException("待审核状态不能修改，请等待审核结果");
        }
        batchMapper.update(batch);
    }

    /** 农户：新增节点（草稿或驳回状态可加） */
    public Integer addNode(TraceNode node, String farmerName) {
        TraceBatch batch = requireOwn(node.getBatchId(), farmerName);
        if (batch.getStatus() != null && batch.getStatus() == 1) {
            throw new BusinessException("待审核状态不能修改节点");
        }
        if (!TYPE_NAMES.containsKey(node.getNodeType())) {
            throw new BusinessException("节点类型不正确");
        }
        if (node.getStartDate() == null) {
            throw new BusinessException("请填写节点开始日期");
        }
        nodeMapper.insert(node);
        return node.getNodeId();
    }

    public void deleteNode(Integer nodeId, String farmerName) {
        // 简化：先按 nodeId 查批次再校验归属
        TraceNode node = nodeMapper.selectByBatchId(0).stream().findFirst().orElse(null);
        throw new BusinessException("请通过批次删除节点接口操作");
    }

    /** 农户：提交审核（校验必填节点与时间合理性） */
    @Transactional(rollbackFor = Exception.class)
    public void submit(Integer batchId, String farmerName) {
        TraceBatch batch = requireOwn(batchId, farmerName);
        if (batch.getStatus() != null && batch.getStatus() == 1) {
            throw new BusinessException("已经在审核中");
        }
        List<TraceNode> nodes = nodeMapper.selectByBatchId(batchId);
        if (nodes.isEmpty()) {
            throw new BusinessException("请先录入生产节点");
        }
        Set<String> types = new HashSet<>();
        for (TraceNode n : nodes) {
            types.add(n.getNodeType());
        }
        List<String> missing = new ArrayList<>();
        for (String required : REQUIRED_TYPES) {
            if (!types.contains(required)) {
                missing.add(TYPE_NAMES.get(required));
            }
        }
        if (!missing.isEmpty()) {
            throw new BusinessException("还缺这些必填节点：" + String.join("、", missing));
        }
        validateTime(nodes);
        if (batch.getLng() == null || batch.getLat() == null) {
            throw new BusinessException("请先填写产地并定位（地图坐标）");
        }
        if (batch.getAltitude() == null || batch.getAvgTemp() == null) {
            throw new BusinessException("请填写气候参数（海拔、年均温至少两项）");
        }
        batchMapper.submit(batchId);
    }

    /** 时间合理性校验：采收不早于种植，物流不早于采收 */
    private void validateTime(List<TraceNode> nodes) {
        Map<String, LocalDate> map = new HashMap<>();
        for (TraceNode n : nodes) {
            if (n.getStartDate() != null) {
                map.put(n.getNodeType(), n.getStartDate());
            }
        }
        LocalDate plant = map.get("plant");
        LocalDate harvest = map.get("harvest");
        LocalDate logistics = map.get("logistics");
        if (plant != null && harvest != null && harvest.isBefore(plant)) {
            throw new BusinessException("采收日期不能早于种植日期，请检查");
        }
        if (harvest != null && logistics != null && logistics.isBefore(harvest)) {
            throw new BusinessException("物流日期不能早于采收日期，请检查");
        }
    }

    /** 管理员：审核 */
    public void audit(Integer batchId, boolean pass, String remark) {
        if (!pass && (remark == null || remark.isBlank())) {
            throw new BusinessException("驳回必须填写原因");
        }
        int rows = batchMapper.audit(batchId, pass ? 2 : 3, remark);
        if (rows == 0) {
            throw new BusinessException("该批次不在待审核状态");
        }
    }

    public List<TraceBatch> myBatches(String farmerName) {
        return batchMapper.selectByFarmer(farmerName);
    }

    public List<TraceBatch> pending() {
        return batchMapper.selectByStatus(1);
    }

    public Map<String, Object> batchDetail(Integer batchId) {
        TraceBatch batch = batchMapper.selectById(batchId);
        if (batch == null) {
            throw new BusinessException("批次不存在");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("batch", batch);
        result.put("nodes", fillNodeNames(nodeMapper.selectByBatchId(batchId)));
        result.put("types", TYPE_NAMES);
        return result;
    }

    private TraceBatch requireOwn(Integer batchId, String farmerName) {
        TraceBatch batch = batchMapper.selectById(batchId);
        if (batch == null) {
            throw new BusinessException("批次不存在");
        }
        if (!batch.getFarmerName().equals(farmerName)) {
            throw new BusinessException(StatusCode.FORBIDDEN, "只能操作自己的批次");
        }
        return batch;
    }

    private List<Map<String, Object>> fillNodeNames(List<TraceNode> nodes) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (TraceNode n : nodes) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("node", n);
            item.put("typeName", TYPE_NAMES.getOrDefault(n.getNodeType(), n.getNodeType()));
            item.put("imageList", n.getImages() == null ? List.of() : List.of(n.getImages().split(",")));
            list.add(item);
        }
        return list;
    }

    private List<Map<String, Object>> buildTimeline(List<TraceNode> nodes) {
        List<Map<String, Object>> timeline = new ArrayList<>();
        Set<String> exists = new HashSet<>();
        for (TraceNode n : nodes) {
            exists.add(n.getNodeType());
        }
        for (String type : TYPE_NAMES.keySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("type", type);
            item.put("typeName", TYPE_NAMES.get(type));
            item.put("done", exists.contains(type));
            nodes.stream().filter(n -> type.equals(n.getNodeType())).findFirst()
                    .ifPresent(n -> {
                        item.put("title", n.getTitle());
                        item.put("startDate", n.getStartDate());
                        item.put("endDate", n.getEndDate());
                        item.put("content", n.getContent());
                        item.put("imageList", n.getImages() == null
                                ? java.util.List.of()
                                : java.util.List.of(n.getImages().split(",")));
                    });
            timeline.add(item);
        }
        return timeline;
    }
}
