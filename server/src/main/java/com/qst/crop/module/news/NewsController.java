package com.qst.crop.module.news;

import com.qst.crop.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 首页资讯与政策公告（公开接口，数据来自 tb_news）
 */
@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final JdbcTemplate jdbc;

    private static final String BASE_SQL =
            "SELECT id, type, title, summary, img, link, publish_date AS publishDate, sort FROM tb_news";

    /**
     * 资讯列表：type 可选 slide / policy / notice / brief，不传返回全部
     */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(@RequestParam(required = false) String type) {
        List<Map<String, Object>> list;
        if (type != null && !type.isBlank()) {
            list = jdbc.queryForList(BASE_SQL + " WHERE type=? ORDER BY sort, id", type);
        } else {
            list = jdbc.queryForList(BASE_SQL + " ORDER BY sort, id");
        }
        return Result.ok(list);
    }
}
