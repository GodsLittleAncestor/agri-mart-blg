package com.qst.crop.module.admin;

import com.qst.crop.common.PageQuery;
import com.qst.crop.common.PageResult;
import com.qst.crop.common.Result;
import com.qst.crop.entity.User;
import com.qst.crop.mapper.StatsMapper;
import com.qst.crop.mapper.UserMapper;
import com.qst.crop.security.RequireRole;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 运营后台：数据看板、用户管理、待办中心
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@RequireRole({"admin"})
public class AdminController {

    private final StatsMapper statsMapper;
    private final UserMapper userMapper;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("users", statsMapper.users());
        data.put("products", statsMapper.products());
        data.put("presales", statsMapper.presales());
        data.put("publishedBatches", statsMapper.publishedBatches());
        data.put("trend", statsMapper.presaleTrend());
        return Result.ok(data);
    }

    /** 待办中心：四类审核数量 */
    @GetMapping("/todo")
    public Result<Map<String, Object>> todo() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("farmerCert", statsMapper.pendingFarmers());
        data.put("seasonSlot", statsMapper.pendingSlots());
        data.put("traceBatch", statsMapper.pendingBatches());
        data.put("loan", statsMapper.pendingLoans());
        data.put("expertCert", statsMapper.pendingExpertCerts());
        return Result.ok(data);
    }

    @GetMapping("/users")
    public Result<PageResult<User>> users(PageQuery query,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String role) {
        com.github.pagehelper.PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<User> list = userMapper.selectList(keyword, role);
        return Result.ok(PageResult.of(list));
    }
}
