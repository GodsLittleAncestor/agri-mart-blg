package com.qst.crop.module.expert;

import com.qst.crop.common.Result;
import com.qst.crop.entity.ExpertProfile;
import com.qst.crop.mapper.ExpertProfileMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 专家名片：小融助手页展示，公开可访问 */
@RestController
@RequestMapping("/api/expert")
public class ExpertController {

    private final ExpertProfileMapper mapper;

    public ExpertController(ExpertProfileMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping("/list")
    public Result<List<ExpertProfile>> list() {
        return Result.ok(mapper.selectAll());
    }
}
