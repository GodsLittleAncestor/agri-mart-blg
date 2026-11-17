package com.qst.crop.module.feed;

import com.qst.crop.common.PageQuery;
import com.qst.crop.common.PageResult;
import com.qst.crop.common.Result;
import com.qst.crop.entity.FeedPost;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 农户主页与作品
 */
@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {

    private final FeedService feedService;

    /** 公开：作品流 */
    @GetMapping("/list")
    public Result<PageResult<FeedPost>> list(PageQuery query,
                                             @RequestParam(required = false) String farmerName,
                                             @RequestParam(required = false) String keyword) {
        return Result.ok(feedService.page(query, farmerName, keyword));
    }

    /** 公开：作品详情 */
    @GetMapping("/detail/{postId}")
    public Result<Map<String, Object>> detail(@PathVariable Integer postId) {
        return Result.ok(feedService.detail(postId));
    }

    /** 农户：发布作品 */
    @PostMapping("/publish")
    public Result<Integer> publish(@RequestBody Map<String, Object> body) {
        FeedPost post = new FeedPost();
        post.setTitle(str(body.get("title")));
        post.setContent(str(body.get("content")));
        post.setCover(str(body.get("cover")));
        post.setVideoUrl(str(body.get("videoUrl")));
        post.setImages(str(body.get("images")));
        post.setMediaType(body.get("mediaType") == null ? 1 : Integer.valueOf(str(body.get("mediaType"))));
        @SuppressWarnings("unchecked")
        List<Integer> productIds = (List<Integer>) body.get("productIds");
        return Result.ok("发布成功", feedService.publish(post, productIds, UserContext.userName()));
    }

    /** 农户：我的作品 */
    @GetMapping("/my")
    public Result<List<FeedPost>> my() {
        return Result.ok(feedService.myPosts(UserContext.userName()));
    }

    /** 用户：点赞 */
    @PostMapping("/like/{postId}")
    public Result<Void> like(@PathVariable Integer postId) {
        feedService.like(postId);
        return Result.ok();
    }

    /** 农户：下架作品 */
    @PutMapping("/off/{postId}")
    public Result<Void> off(@PathVariable Integer postId) {
        feedService.offShelf(postId, UserContext.userName());
        return Result.ok();
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
