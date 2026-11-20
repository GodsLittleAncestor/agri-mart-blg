package com.qst.crop.module.admin;

import com.qst.crop.common.Result;
import com.qst.crop.security.RequireRole;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 运营后台：数据面板增强 + 商品/内容/订单/档期/问答/溯源管理 + 用户管控 + 金融银行维度统计
 * 统一使用 JdbcTemplate 直查，只读统计 + 受控写操作
 */
@RestController
@RequestMapping("/api/admin/manage")
@RequiredArgsConstructor
@RequireRole({"admin"})
public class AdminManageController {

    private final JdbcTemplate jdbc;

    /* ==================== A. 数据面板增强 ==================== */

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        // 核心指标
        data.put("userTotal", jdbc.queryForObject("SELECT COUNT(*) FROM tb_user", Integer.class));
        data.put("farmerCount", jdbc.queryForObject("SELECT COUNT(*) FROM tb_user WHERE role='farmer'", Integer.class));
        data.put("certifiedFarmers", jdbc.queryForObject("SELECT COUNT(*) FROM tb_farmer_profile WHERE cert_status=2", Integer.class));
        data.put("productTotal", jdbc.queryForObject("SELECT COUNT(*) FROM tb_order", Integer.class));
        data.put("productOnSale", jdbc.queryForObject("SELECT COUNT(*) FROM tb_order WHERE order_status=0", Integer.class));
        data.put("orderTotal", jdbc.queryForObject("SELECT COUNT(*) FROM tb_purchase", Integer.class));
        Double gmv = jdbc.queryForObject("SELECT COALESCE(SUM(total_price),0) FROM tb_purchase WHERE purchase_status>=1", Double.class);
        data.put("gmv", gmv == null ? 0 : gmv);
        data.put("loanTotal", jdbc.queryForObject("SELECT COUNT(*) FROM tb_finance", Integer.class));
        Double loanAmount = jdbc.queryForObject("SELECT COALESCE(SUM(money),0) FROM tb_finance WHERE status=3", Double.class);
        data.put("loanAmount", loanAmount == null ? 0 : loanAmount);
        data.put("feedTotal", jdbc.queryForObject("SELECT COUNT(*) FROM tb_feed_post", Integer.class));
        Long feedViews = jdbc.queryForObject("SELECT COALESCE(SUM(view_count),0) FROM tb_feed_post", Long.class);
        data.put("feedViews", feedViews == null ? 0 : feedViews);
        // 趋势：近30天 订单量+交易额、注册、内容发布
        data.put("orderTrend", jdbc.queryForList(
                "SELECT DATE_FORMAT(create_time,'%m-%d') d, COUNT(*) c, COALESCE(SUM(total_price),0) v FROM tb_purchase " +
                        "WHERE create_time>=DATE_SUB(NOW(),INTERVAL 30 DAY) GROUP BY d ORDER BY d"));
        data.put("userTrend", jdbc.queryForList(
                "SELECT DATE_FORMAT(create_time,'%m-%d') d, COUNT(*) c FROM tb_user " +
                        "WHERE create_time>=DATE_SUB(NOW(),INTERVAL 30 DAY) GROUP BY d ORDER BY d"));
        data.put("feedTrend", jdbc.queryForList(
                "SELECT DATE_FORMAT(create_time,'%m-%d') d, COUNT(*) c, COALESCE(SUM(view_count),0) v FROM tb_feed_post " +
                        "WHERE create_time>=DATE_SUB(NOW(),INTERVAL 30 DAY) GROUP BY d ORDER BY d"));
        // 品类结构 / 状态分布
        data.put("categoryDist", jdbc.queryForList(
                "SELECT CASE WHEN title LIKE '%茶%' THEN '茶叶' " +
                        "WHEN title LIKE '%果%' OR title LIKE '%橙%' OR title LIKE '%莓%' OR title LIKE '%瓜%' OR title LIKE '%柿%' OR title LIKE '%枣%' OR title LIKE '%苹果%' THEN '水果' " +
                        "WHEN title LIKE '%笋%' OR title LIKE '%藕%' OR title LIKE '%菜%' OR title LIKE '%菇%' OR title LIKE '%菌%' OR title LIKE '%番茄%' THEN '蔬菜菌菇' " +
                        "WHEN title LIKE '%米%' OR title LIKE '%粮%' OR title LIKE '%豆%' OR title LIKE '%油%' THEN '粮油' " +
                        "ELSE '其他' END name, COUNT(*) value FROM tb_order GROUP BY name ORDER BY value DESC"));
        data.put("orderStatusDist", jdbc.queryForList(
                "SELECT purchase_status s, COUNT(*) value FROM tb_purchase GROUP BY purchase_status"));
        data.put("loanStatusDist", jdbc.queryForList(
                "SELECT status s, COUNT(*) value FROM tb_finance GROUP BY status"));
        data.put("productProvinceDist", jdbc.queryForList(
                "SELECT address name, COUNT(*) value FROM tb_order GROUP BY address ORDER BY value DESC LIMIT 12"));
        // 风险提示
        data.put("pendingCerts", jdbc.queryForObject("SELECT COUNT(*) FROM tb_farmer_profile WHERE cert_status=1", Integer.class));
        data.put("pendingSlots", jdbc.queryForObject("SELECT COUNT(*) FROM tb_season_slot WHERE status IN (0,1)", Integer.class));
        data.put("pendingTraces", jdbc.queryForObject("SELECT COUNT(*) FROM tb_trace_batch WHERE status=1", Integer.class));
        data.put("pendingLoans", jdbc.queryForObject("SELECT COUNT(*) FROM tb_finance WHERE status=0", Integer.class));
        data.put("slotExpiring", jdbc.queryForObject(
                "SELECT COUNT(*) FROM tb_season_slot WHERE status=2 AND slot_close BETWEEN NOW() AND DATE_ADD(NOW(),INTERVAL 7 DAY)", Integer.class));
        data.put("bannedUsers", jdbc.queryForObject("SELECT COUNT(*) FROM tb_user WHERE status=1", Integer.class));
        return Result.ok(data);
    }

    /* ==================== B1. 商品管理 ==================== */

    @GetMapping("/products")
    public Result<Map<String, Object>> products(@RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "10") int pageSize,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String type,
                                                @RequestParam(required = false) Integer status) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (keyword != null && !keyword.isBlank()) where.append(" AND title LIKE CONCAT('%','").append(esc(keyword)).append("','%')");
        if (type != null && !type.isBlank()) where.append(" AND type='").append(esc(type)).append("'");
        if (status != null) where.append(" AND order_status=").append(status);
        int total = jdbc.queryForObject("SELECT COUNT(*) FROM tb_order" + where, Integer.class);
        List<Map<String, Object>> list = jdbc.queryForList("SELECT o.*, u.nick_name seller_name FROM tb_order o " +
                "LEFT JOIN tb_user u ON u.user_name=o.own_name" + where +
                " ORDER BY o.create_time DESC LIMIT " + (Math.max(pageNum - 1, 0) * pageSize) + "," + pageSize);
        Map<String, Object> page = new HashMap<>();
        page.put("list", list);
        page.put("total", total);
        return Result.ok(page);
    }

    @PutMapping("/product/{id}/status")
    public Result<Void> productStatus(@PathVariable int id, @RequestParam int status) {
        jdbc.update("UPDATE tb_order SET order_status=? WHERE order_id=?", status, id);
        return Result.ok(status == 0 ? "商品已上架" : "商品已下架", null);
    }

    @DeleteMapping("/product/{id}")
    public Result<Void> productDelete(@PathVariable int id) {
        jdbc.update("DELETE FROM tb_order WHERE order_id=?", id);
        return Result.ok("商品已删除", null);
    }

    /* ==================== B2. 内容审核 ==================== */

    @GetMapping("/feeds")
    public Result<Map<String, Object>> feeds(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) String farmer,
                                              @RequestParam(required = false) Integer status) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (farmer != null && !farmer.isBlank()) where.append(" AND farmer_name LIKE CONCAT('%','").append(esc(farmer)).append("','%')");
        if (status != null) where.append(" AND status=").append(status);
        int total = jdbc.queryForObject("SELECT COUNT(*) FROM tb_feed_post" + where, Integer.class);
        List<Map<String, Object>> list = jdbc.queryForList("SELECT f.*, u.nick_name, u.avatar FROM tb_feed_post f " +
                "LEFT JOIN tb_user u ON u.user_name=f.farmer_name" + where +
                " ORDER BY f.create_time DESC LIMIT " + (Math.max(pageNum - 1, 0) * pageSize) + "," + pageSize);
        Map<String, Object> page = new HashMap<>();
        page.put("list", list);
        page.put("total", total);
        return Result.ok(page);
    }

    @PutMapping("/feed/{id}/status")
    public Result<Void> feedStatus(@PathVariable int id, @RequestParam int status) {
        jdbc.update("UPDATE tb_feed_post SET status=? WHERE post_id=?", status, id);
        return Result.ok(status == 1 ? "内容已通过" : "内容已驳回", null);
    }

    @DeleteMapping("/feed/{id}")
    public Result<Void> feedDelete(@PathVariable int id) {
        jdbc.update("DELETE FROM tb_feed_post WHERE post_id=?", id);
        return Result.ok("内容已删除", null);
    }

    /* ==================== B3. 订单管理 ==================== */

    @GetMapping("/orders")
    public Result<Map<String, Object>> orders(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (status != null) where.append(" AND p.purchase_status=").append(status);
        if (keyword != null && !keyword.isBlank()) where.append(" AND (p.own_name LIKE CONCAT('%','").append(esc(keyword)).append("','%') OR p.address LIKE CONCAT('%','").append(esc(keyword)).append("','%'))");
        int total = jdbc.queryForObject("SELECT COUNT(*) FROM tb_purchase p" + where, Integer.class);
        List<Map<String, Object>> list = jdbc.queryForList("SELECT p.*, u.nick_name buyer_name, " +
                "(SELECT COUNT(*) FROM tb_purchase_detail d WHERE d.purchase_id=p.purchase_id) item_count " +
                "FROM tb_purchase p LEFT JOIN tb_user u ON u.user_name=p.own_name" + where +
                " ORDER BY p.create_time DESC LIMIT " + (Math.max(pageNum - 1, 0) * pageSize) + "," + pageSize);
        Map<String, Object> page = new HashMap<>();
        page.put("list", list);
        page.put("total", total);
        return Result.ok(page);
    }

    @PutMapping("/order/{id}/status")
    public Result<Void> orderStatus(@PathVariable int id, @RequestParam int status) {
        jdbc.update("UPDATE tb_purchase SET purchase_status=? WHERE purchase_id=?", status, id);
        return Result.ok("订单状态已更新", null);
    }

    /* ==================== B4. 档期管理 ==================== */

    @GetMapping("/slots")
    public Result<Map<String, Object>> slots(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) String keyword) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (status != null) where.append(" AND s.status=").append(status);
        if (keyword != null && !keyword.isBlank()) where.append(" AND (s.product_name LIKE CONCAT('%','").append(esc(keyword)).append("','%') OR s.farmer_name LIKE CONCAT('%','").append(esc(keyword)).append("','%'))");
        int total = jdbc.queryForObject("SELECT COUNT(*) FROM tb_season_slot s" + where, Integer.class);
        List<Map<String, Object>> list = jdbc.queryForList("SELECT s.*, u.nick_name farmer_nick, " +
                "(SELECT COUNT(*) FROM tb_presale_order o WHERE o.slot_id=s.slot_id) presale_count " +
                "FROM tb_season_slot s LEFT JOIN tb_user u ON u.user_name=s.farmer_name" + where +
                " ORDER BY s.create_time DESC LIMIT " + (Math.max(pageNum - 1, 0) * pageSize) + "," + pageSize);
        Map<String, Object> page = new HashMap<>();
        page.put("list", list);
        page.put("total", total);
        return Result.ok(page);
    }

    @PutMapping("/slot/{id}/close")
    public Result<Void> slotClose(@PathVariable int id) {
        jdbc.update("UPDATE tb_season_slot SET status=4, audit_remark=CONCAT(IFNULL(audit_remark,''),'|管理员强制关闭') WHERE slot_id=?", id);
        return Result.ok("档期已强制关闭", null);
    }

    /* ==================== B5. 问答管理 ==================== */

    @GetMapping("/questions")
    public Result<Map<String, Object>> questions(@RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "10") int pageSize,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String keyword) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (status != null) where.append(" AND q.status=").append(status);
        if (keyword != null && !keyword.isBlank()) where.append(" AND (q.title LIKE CONCAT('%','").append(esc(keyword)).append("','%') OR q.question LIKE CONCAT('%','").append(esc(keyword)).append("','%'))");
        int total = jdbc.queryForObject("SELECT COUNT(*) FROM tb_question q" + where, Integer.class);
        List<Map<String, Object>> list = jdbc.queryForList("SELECT q.*, u.nick_name asker_name FROM tb_question q " +
                "LEFT JOIN tb_user u ON u.user_name=q.questioner" + where +
                " ORDER BY q.id DESC LIMIT " + (Math.max(pageNum - 1, 0) * pageSize) + "," + pageSize);
        Map<String, Object> page = new HashMap<>();
        page.put("list", list);
        page.put("total", total);
        return Result.ok(page);
    }

    @PutMapping("/question/{id}/assign")
    public Result<Void> questionAssign(@PathVariable int id, @RequestParam String expert) {
        jdbc.update("UPDATE tb_question SET expert_name=? WHERE id=?", expert, id);
        return Result.ok("已分配给专家：" + expert, null);
    }

    @DeleteMapping("/question/{id}")
    public Result<Void> questionDelete(@PathVariable int id) {
        jdbc.update("DELETE FROM tb_question WHERE id=?", id);
        return Result.ok("问题已删除", null);
    }

    /* ==================== B6. 溯源管理 ==================== */

    @GetMapping("/traces")
    public Result<Map<String, Object>> traces(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (status != null) where.append(" AND b.status=").append(status);
        if (keyword != null && !keyword.isBlank()) where.append(" AND (b.batch_code LIKE CONCAT('%','").append(esc(keyword)).append("','%') OR b.product_name LIKE CONCAT('%','").append(esc(keyword)).append("','%'))");
        int total = jdbc.queryForObject("SELECT COUNT(*) FROM tb_trace_batch b" + where, Integer.class);
        List<Map<String, Object>> list = jdbc.queryForList("SELECT b.*, u.nick_name farmer_nick, " +
                "(SELECT COUNT(*) FROM tb_trace_node n WHERE n.batch_id=b.batch_id) node_count " +
                "FROM tb_trace_batch b LEFT JOIN tb_user u ON u.user_name=b.farmer_name" + where +
                " ORDER BY b.create_time DESC LIMIT " + (Math.max(pageNum - 1, 0) * pageSize) + "," + pageSize);
        Map<String, Object> page = new HashMap<>();
        page.put("list", list);
        page.put("total", total);
        return Result.ok(page);
    }

    @PutMapping("/trace/{id}/status")
    public Result<Void> traceStatus(@PathVariable int id, @RequestParam int status,
                                    @RequestParam(required = false) String remark) {
        jdbc.update("UPDATE tb_trace_batch SET status=?, audit_remark=? WHERE batch_id=?", status, remark, id);
        return Result.ok(status == 2 ? "溯源批次已通过" : "溯源批次已驳回", null);
    }

    @DeleteMapping("/trace/{id}")
    public Result<Void> traceDelete(@PathVariable int id) {
        jdbc.update("DELETE FROM tb_trace_node WHERE batch_id=?", id);
        jdbc.update("DELETE FROM tb_trace_batch WHERE batch_id=?", id);
        return Result.ok("溯源批次已删除", null);
    }

    /* ==================== C. 用户管控 + 金融银行维度 ==================== */

    @PutMapping("/user/{name}/ban")
    public Result<Void> ban(@PathVariable String name, @RequestParam int ban) {
        if ("admin".equals(name)) return Result.fail("不能封禁管理员账号");
        jdbc.update("UPDATE tb_user SET status=? WHERE user_name=?", ban, name);
        return Result.ok(ban == 1 ? "账号已封禁" : "账号已解封", null);
    }

    @PutMapping("/user/{name}/resetpwd")
    public Result<Void> resetPwd(@PathVariable String name) {
        jdbc.update("UPDATE tb_user SET password='e10adc3949ba59abbe56e057f20f883e' WHERE user_name=?", name);
        return Result.ok("密码已重置为 123456", null);
    }

    @PutMapping("/user/{name}/role")
    public Result<Void> role(@PathVariable String name, @RequestParam String role) {
        if ("admin".equals(name)) return Result.fail("不能调整管理员角色");
        jdbc.update("UPDATE tb_user SET role=? WHERE user_name=?", role, name);
        return Result.ok("角色已更新", null);
    }

    /** 金融统计：按银行维度 */
    @GetMapping("/finance/by-bank")
    public Result<List<Map<String, Object>>> financeByBank() {
        List<Map<String, Object>> list = jdbc.queryForList(
                "SELECT b.bank_name, b.product_name, COUNT(f.finance_id) loan_count, COALESCE(SUM(f.money),0) loan_amount, " +
                        "SUM(CASE WHEN f.status=3 THEN 1 ELSE 0 END) released_count, " +
                        "SUM(CASE WHEN f.status IN (4) THEN 1 ELSE 0 END) rejected_count, " +
                        "SUM(CASE WHEN f.status=0 THEN 1 ELSE 0 END) pending_count, " +
                        "SUM(CASE WHEN f.status=5 THEN 1 ELSE 0 END) settled_count " +
                        "FROM tb_bank b LEFT JOIN tb_finance f ON f.bank_id=b.bank_id " +
                        "GROUP BY b.bank_id, b.bank_name, b.product_name ORDER BY loan_count DESC");
        return Result.ok(list);
    }

    /** 防 SQL 注入：仅拼接白名单外的字符串时转义单引号 */
    private String esc(String s) {
        return s.replace("'", "''").replace("\\", "\\\\").replace("--", "");
    }
}
