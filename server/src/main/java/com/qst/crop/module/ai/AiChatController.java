package com.qst.crop.module.ai;

import com.qst.crop.common.Result;
import com.qst.crop.entity.AiChatLog;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI 膳食助手：对话框形式，匿名可问，登录后可分析订单
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    /** 对话入口 */
    @PostMapping("/chat")
    public Result<AiChatLog> chat(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            return Result.ok("问题不能为空", null);
        }
        if (question.length() > 500) {
            question = question.substring(0, 500);
        }
        // 未登录也可聊，登录了才能做订单分析
        var user = UserContext.get();
        return Result.ok(aiChatService.chat(question.trim(), user == null ? null : user.getUserName()));
    }

    /** 当前用户的最近对话（未登录返回空） */
    @GetMapping("/history")
    public Result<List<AiChatLog>> history() {
        var user = UserContext.get();
        return Result.ok(aiChatService.history(user == null ? null : user.getUserName()));
    }

    /** 快捷提问建议 */
    @GetMapping("/suggest")
    public Result<List<String>> suggest() {
        return Result.ok(List.of(
                "帮我配一日减脂餐",
                "增肌的人一日三餐怎么吃",
                "分析一下我订单里的食材",
                "菠菜几月上市，怎么种",
                "山药怎么储存，有什么禁忌",
                "学生党一周营养早餐怎么安排"
        ));
    }
}
