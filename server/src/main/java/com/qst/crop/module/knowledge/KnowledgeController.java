package com.qst.crop.module.knowledge;

import com.qst.crop.common.Result;
import com.qst.crop.entity.Knowledge;
import com.qst.crop.entity.Question;
import com.qst.crop.security.RequireRole;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService service;

    @GetMapping("/list")
    public Result<List<Knowledge>> list() {
        return Result.ok(service.list());
    }

    @GetMapping("/detail/{id}")
    public Result<Knowledge> detail(@PathVariable Integer id) {
        return Result.ok(service.detail(id));
    }

    @RequireRole({"expert", "admin"})
    @PostMapping("/publish")
    public Result<Integer> publish(@RequestBody Knowledge knowledge) {
        return Result.ok("发布成功", service.publish(knowledge, UserContext.userName()));
    }

    @GetMapping("/questions")
    public Result<List<Question>> questions(@RequestParam(required = false) Integer status) {
        return Result.ok(service.questions(status));
    }

    @GetMapping("/questions/my")
    public Result<List<Question>> myQuestions() {
        return Result.ok(service.myQuestions(UserContext.userName()));
    }

    @PostMapping("/questions")
    public Result<Integer> ask(@RequestBody Question question) {
        return Result.ok("提问已提交", service.ask(question, UserContext.userName()));
    }

    @RequireRole({"expert", "admin"})
    @PostMapping("/questions/{id}/answer")
    public Result<Void> answer(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        service.answer(id, String.valueOf(body.get("answer")));
        return Result.ok("已回复", null);
    }
}
