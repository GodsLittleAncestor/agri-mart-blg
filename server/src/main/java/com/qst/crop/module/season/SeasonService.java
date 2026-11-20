package com.qst.crop.module.season;

import com.qst.crop.common.BusinessException;
import com.qst.crop.common.StatusCode;
import com.qst.crop.entity.Order;
import com.qst.crop.entity.PresaleOrder;
import com.qst.crop.entity.SeasonSlot;
import com.qst.crop.mapper.ProductMapper;
import com.qst.crop.mapper.PresaleOrderMapper;
import com.qst.crop.mapper.SeasonSlotMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeasonService {

    private final SeasonSlotMapper slotMapper;
    private final PresaleOrderMapper presaleMapper;
    private final ProductMapper productMapper;

    /** 首页/时令页：全部可展示档期（含已截止/已上市）+ 倒计时 + 剩余份额 */
    public List<Map<String, Object>> calendar() {
        List<SeasonSlot> slots = slotMapper.selectAllVisible();
        List<Map<String, Object>> result = new ArrayList<>();
        for (SeasonSlot slot : slots) {
            Map<String, Object> item = new HashMap<>();
            item.put("slot", slot);
            item.put("remain", Math.max(slot.getQuota() - slot.getSold(), 0));
            long days = ChronoUnit.DAYS.between(LocalDate.now(), slot.getShipStart().toLocalDate());
            item.put("daysToShip", Math.max(days, 0));
            item.put("phase", phaseOf(slot));
            result.add(item);
        }
        return result;
    }

    /** 当前阶段：notOpen / onSale / closed / shipped */
    public static String phaseOf(SeasonSlot slot) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(slot.getSlotOpen())) {
            return "notOpen";
        }
        if (now.isBefore(slot.getSlotClose())) {
            return "onSale";
        }
        if (now.isBefore(slot.getShipStart())) {
            return "closed";
        }
        return "shipped";
    }

    public Map<String, Object> detail(Integer slotId) {
        SeasonSlot slot = slotMapper.selectById(slotId);
        if (slot == null) {
            throw new BusinessException("档期不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("slot", slot);
        result.put("remain", Math.max(slot.getQuota() - slot.getSold(), 0));
        result.put("phase", phaseOf(slot));
        long days = ChronoUnit.DAYS.between(LocalDate.now(), slot.getShipStart().toLocalDate());
        result.put("daysToShip", Math.max(days, 0));
        if (slot.getOrderId() != null) {
            Order product = productMapper.selectById(slot.getOrderId());
            result.put("product", product);
        }
        return result;
    }

    /** 农户创建档期，提交后进入待审核 */
    public Integer create(SeasonSlot slot, String farmerName) {
        if (slot.getProductName() == null || slot.getSlotOpen() == null
                || slot.getSlotClose() == null || slot.getShipStart() == null) {
            throw new BusinessException("请填写商品名称与三个时间点");
        }
        if (!slot.getSlotClose().isAfter(slot.getSlotOpen())) {
            throw new BusinessException("截止日必须晚于开订日");
        }
        if (!slot.getShipStart().isAfter(slot.getSlotClose())) {
            throw new BusinessException("上市日必须晚于截止日");
        }
        if (slot.getQuota() == null || slot.getQuota() <= 0) {
            throw new BusinessException("请填写放量上限");
        }
        if (slot.getCategory() == null || slot.getCategory().isBlank()) {
            throw new BusinessException("请选择品类");
        }
        slot.setFarmerName(farmerName);
        slot.setSlotNo("SLOT-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        if (slot.getDepositRate() == null) {
            slot.setDepositRate(new BigDecimal("0.20"));
        }
        if (slot.getUnit() == null || slot.getUnit().isBlank()) {
            slot.setUnit("份");
        }
        if (slot.getPriceRef() == null) {
            throw new BusinessException("请填写参考单价");
        }
        slotMapper.insert(slot);
        return slot.getSlotId();
    }

    public void update(SeasonSlot slot, String farmerName) {
        SeasonSlot exist = slotMapper.selectById(slot.getSlotId());
        if (exist == null || !exist.getFarmerName().equals(farmerName)) {
            throw new BusinessException("只能修改自己的档期");
        }
        if (exist.getStatus() != null && exist.getStatus() == 2) {
            throw new BusinessException("已上架档期请先下架再修改");
        }
        slotMapper.update(slot);
    }

    public List<SeasonSlot> mySlots(String farmerName) {
        return slotMapper.selectByFarmer(farmerName);
    }

    /** 管理员：待审核档期 */
    public List<SeasonSlot> pending() {
        return slotMapper.selectPendingAudit();
    }

    /**
     * 预定：先原子扣减份额，再落预定单；扣减失败直接返回份额不足。
     */
    @Transactional(rollbackFor = Exception.class)
    public PresaleOrder presale(Integer slotId, Integer count, String userName, String address) {
        if (count == null || count <= 0) {
            throw new BusinessException("预定份数不正确");
        }
        SeasonSlot slot = slotMapper.selectById(slotId);
        if (slot == null) {
            throw new BusinessException("档期不存在");
        }
        String phase = phaseOf(slot);
        if (!"onSale".equals(phase)) {
            throw new BusinessException("notOpen".equals(phase) ? "还未开订，可以先订阅提醒" : "本季预定已截止");
        }
        int rows = slotMapper.takeStock(slotId, count);
        if (rows == 0) {
            throw new BusinessException(StatusCode.CONFLICT, "份额不足，本季已被订完");
        }

        PresaleOrder order = new PresaleOrder();
        order.setPresaleNo("PS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", (int) (Math.random() * 1000)));
        order.setSlotId(slotId);
        order.setUserName(userName);
        order.setCount(count);
        order.setUnitPrice(slot.getPriceRef());
        BigDecimal total = slot.getPriceRef().multiply(BigDecimal.valueOf(count)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal deposit = total.multiply(slot.getDepositRate()).setScale(2, RoundingMode.HALF_UP);
        order.setTotalAmount(total);
        order.setDepositAmount(deposit);
        order.setBalanceAmount(total.subtract(deposit));
        order.setAddress(address);
        presaleMapper.insert(order);
        return order;
    }

    /** 支付定金（模拟） */
    public void payDeposit(Integer presaleId, String userName) {
        PresaleOrder order = requireOwn(presaleId, userName);
        if (order.getPayStatus() != 0) {
            throw new BusinessException("该单当前状态不能支付定金");
        }
        presaleMapper.updatePayStatus(presaleId, 1, null);
    }

    /** 支付尾款（模拟），结清后生成正式订单并回填 order_id */
    @Transactional(rollbackFor = Exception.class)
    public Integer payBalance(Integer presaleId, String userName) {
        PresaleOrder order = requireOwn(presaleId, userName);
        if (order.getPayStatus() != 1) {
            throw new BusinessException("请先支付定金");
        }
        SeasonSlot slot = slotMapper.selectById(order.getSlotId());
        Order product = slot.getOrderId() == null ? null : productMapper.selectById(slot.getOrderId());

        Order formal = new Order();
        formal.setTitle((slot.getProductName() == null ? "预定商品" : slot.getProductName())
                + " · 预定单 " + order.getPresaleNo());
        formal.setPrice(order.getUnitPrice());
        formal.setContent("由预定单转入，份数 " + order.getCount());
        formal.setPicture(product == null ? null : product.getPicture());
        formal.setAddress(order.getAddress());
        formal.setOwnName(slot.getFarmerName());
        // 预定转来的正式订单，不作为商品在商城展示
        formal.setType("3");
        productMapper.insert(formal);

        presaleMapper.updatePayStatus(presaleId, 2, formal.getOrderId());
        return formal.getOrderId();
    }

    public List<PresaleOrder> myPresales(String userName) {
        return presaleMapper.selectByUser(userName);
    }

    private PresaleOrder requireOwn(Integer presaleId, String userName) {
        PresaleOrder order = presaleMapper.selectById(presaleId);
        if (order == null) {
            throw new BusinessException("预定单不存在");
        }
        if (!order.getUserName().equals(userName)) {
            throw new BusinessException(StatusCode.FORBIDDEN, "只能操作自己的预定单");
        }
        return order;
    }

    /** 管理员：档期审核，通过后进入在售 */
    public void audit(Integer slotId, boolean pass, String remark) {
        if (!pass && (remark == null || remark.isBlank())) {
            throw new BusinessException("驳回必须填写原因");
        }
        SeasonSlot slot = slotMapper.selectById(slotId);
        if (slot == null) {
            throw new BusinessException("档期不存在");
        }
        if (slot.getStatus() == null || slot.getStatus() != 1) {
            throw new BusinessException("该档期不在待审核状态");
        }
        slotMapper.updateStatus(slotId, pass ? 2 : 0, remark);
    }

    /** 定时任务：推进档期状态 + 关闭超期未付尾款的预定 */
    @Scheduled(cron = "0 0/10 * * * ?")
    public void autoAdvance() {
        int slots = slotMapper.autoAdvanceStatus();
        int closed = presaleMapper.closeExpired();
        if (slots > 0 || closed > 0) {
            log.info("档期状态推进 {} 条，关闭超期预定 {} 条", slots, closed);
        }
    }
}
