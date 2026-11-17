package com.qst.crop.module.product;

import com.qst.crop.common.PageQuery;
import com.qst.crop.common.PageResult;
import com.qst.crop.common.Result;
import com.qst.crop.entity.Order;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品与交易（销售单）
 */
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /** 公开：商品列表 */
    @GetMapping("/list")
    public Result<PageResult<Order>> list(PageQuery query,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String farmerName,
                                          @RequestParam(required = false) String sort) {
        return Result.ok(productService.page(query, keyword, farmerName, sort));
    }

    /** 公开：商品详情 */
    @GetMapping("/detail/{orderId}")
    public Result<Order> detail(@PathVariable Integer orderId) {
        return Result.ok(productService.detail(orderId));
    }

    /** 农户：发布商品 */
    @PostMapping("/publish")
    public Result<Integer> publish(@RequestBody Order order) {
        return Result.ok("发布成功", productService.publish(order, UserContext.userName()));
    }

    /** 农户：修改商品 */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody Order order) {
        productService.update(order, UserContext.userName());
        return Result.ok();
    }

    /** 农户：下架商品 */
    @PutMapping("/off/{orderId}")
    public Result<Void> off(@PathVariable Integer orderId) {
        productService.offShelf(orderId, UserContext.userName());
        return Result.ok();
    }

    /** 农户：我发布的商品 */
    @GetMapping("/my")
    public Result<List<Order>> my() {
        return Result.ok(productService.myProducts(UserContext.userName()));
    }
}
