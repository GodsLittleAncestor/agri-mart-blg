package com.qst.crop.module.trade;

import com.qst.crop.common.Result;
import com.qst.crop.entity.Address;
import com.qst.crop.entity.Purchase;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 地址、购物车、下单
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TradeController {

    private final TradeService tradeService;

    @GetMapping("/address/list")
    public Result<List<Address>> addresses() {
        return Result.ok(tradeService.addresses(UserContext.userName()));
    }

    @PostMapping("/address")
    public Result<Void> saveAddress(@RequestBody Address address) {
        tradeService.saveAddress(address, UserContext.userName());
        return Result.ok();
    }

    @DeleteMapping("/address/{id}")
    public Result<Void> deleteAddress(@PathVariable Integer id) {
        tradeService.deleteAddress(id, UserContext.userName());
        return Result.ok();
    }

    @GetMapping("/cart/list")
    public Result<List<Map<String, Object>>> cart() {
        return Result.ok(tradeService.cart(UserContext.userName()));
    }

    @PostMapping("/cart")
    public Result<Void> addCart(@RequestBody Map<String, Object> body) {
        tradeService.addCart(Integer.valueOf(String.valueOf(body.get("orderId"))),
                Integer.valueOf(String.valueOf(body.getOrDefault("count", 1))),
                UserContext.userName());
        return Result.ok();
    }

    @PutMapping("/cart/{id}")
    public Result<Void> updateCart(@PathVariable Integer id, @RequestParam Integer count) {
        tradeService.updateCart(id, count, UserContext.userName());
        return Result.ok();
    }

    @DeleteMapping("/cart/{id}")
    public Result<Void> deleteCart(@PathVariable Integer id) {
        tradeService.deleteCart(id, UserContext.userName());
        return Result.ok();
    }

    @PostMapping("/trade/checkout")
    public Result<Integer> checkout(@RequestBody Map<String, Object> body) {
        return Result.ok("下单成功", tradeService.checkout(UserContext.userName(),
                String.valueOf(body.get("address"))));
    }

    @GetMapping("/trade/purchases")
    public Result<List<Purchase>> purchases() {
        return Result.ok(tradeService.purchases(UserContext.userName()));
    }

    @GetMapping("/trade/purchase/{id}")
    public Result<Map<String, Object>> purchase(@PathVariable Integer id) {
        return Result.ok(tradeService.purchaseDetail(id, UserContext.userName()));
    }

    @PostMapping("/trade/pay/{id}")
    public Result<Void> pay(@PathVariable Integer id) {
        tradeService.pay(id, UserContext.userName());
        return Result.ok("支付成功", null);
    }
}
