package edu.cafuc.controller;

import edu.cafuc.model.*;
import edu.cafuc.service.PointsMallService;
import edu.cafuc.service.StoreService;
import edu.cafuc.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coffee")
@CrossOrigin(origins = "*")
public class CoffeeShopController {

    @Autowired
    private StoreService storeService;

    @Autowired
    private UserService userService;  // 改：小写开头
    @Autowired
    private PointsMallService pointsMallService;

    // 1. 查看菜单
    @GetMapping("/menu")
    public Result<List<Coffee>> getMenu() {
        return Result.success(storeService.getMenu());
    }

    // 2. 下单
    @PostMapping("/order")
    public Result<Order> placeOrder(@RequestBody OrderRequest request) {
        try {
            Long userId = request.getUserId();
            System.out.println("Controller 收到的 userId: " + userId);

            Order order = storeService.placeOrder(
                    request.getCustomerName(),
                    request.getCoffeeName(),
                    request.getPhone(),
                    request.getRemark(),
                    request.getPickupTime(),
                    userId
            );
            return Result.success(order);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 3. 查询订单状态
    @GetMapping("/order/{orderId}")
    public Result<Order> getOrderStatus(@PathVariable String orderId) {
        try {
            Order order = storeService.getOrderStatus(orderId);
            return Result.success(order);
        } catch (RuntimeException e) {
            return Result.error(404, e.getMessage());
        }
    }

    // 4. 取消订单
    @PutMapping("/order/{orderId}/cancel")
    public Result<String> cancelOrder(@PathVariable String orderId) {
        try {
            storeService.cancelOrder(orderId);
            return Result.success("订单已取消");
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 5. 店员接口：查看所有订单
    @GetMapping("/admin/orders")
    public Result<List<Order>> getAllOrders() {
        return Result.success(storeService.getAllOrders());
    }

    // 6. 店员接口：确认取餐
    @PutMapping("/admin/order/{orderId}/pickup")
    public Result<String> confirmPickup(@PathVariable String orderId) {
        try {
            storeService.confirmPickup(orderId);
            return Result.success("已确认取餐");
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 7. 微信登录接口
    @PostMapping("/login")
    public Result<User> login(@RequestBody LoginRequest request) {
        try {
            String openid = "user_" + request.getNickname();
            User user = userService.login(openid, request.getNickname(), request.getAvatarUrl());
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(500, "登录失败：" + e.getMessage());
        }
    }

    // 8. 获取用户信息（积分、等级）- 根据 openid 查询
    @GetMapping("/user/info")
    public Result<User> getUserInfo(@RequestParam String openid) {
        try {
            User user = userService.getUserByOpenid(openid);
            if (user == null) {
                return Result.error(404, "用户不存在");
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
    // 积分商城 - 获取可兑换商品
    @GetMapping("/mall/rewards")
    public Result<List<Reward>> getRewards() {
        try {
            return Result.success(pointsMallService.getRewards());
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
    // 积分商城 - 兑换商品
    @PostMapping("/mall/exchange")
    public Result<ExchangeRecord> exchange(@RequestBody ExchangeRequest request) {
        try {
            ExchangeRecord record = pointsMallService.exchange(request.getUserId(), request.getRewardId());
            return Result.success(record);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }
    // 获取用户兑换记录
    @GetMapping("/mall/records")
    public Result<List<ExchangeRecord>> getExchangeRecords(@RequestParam Long userId) {
        try {
            return Result.success(pointsMallService.getUserExchangeRecords(userId));
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    static class LoginRequest {
        private String nickname;
        private String avatarUrl;

        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }
        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    }

    // 统一返回格式
    static class Result<T> {
        private int code;
        private String message;
        private T data;

        public static <T> Result<T> success(T data) {
            Result<T> result = new Result<>();
            result.code = 200;
            result.message = "success";
            result.data = data;
            return result;
        }

        public static <T> Result<T> error(int code, String message) {
            Result<T> result = new Result<>();
            result.code = code;
            result.message = message;
            return result;
        }

        public int getCode() { return code; }
        public String getMessage() { return message; }
        public T getData() { return data; }
    }

    static class OrderRequest {
        private String customerName;
        private String coffeeName;
        private String phone;
        private String remark;
        private String pickupTime;
        private Long userId;

        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getCoffeeName() { return coffeeName; }
        public void setCoffeeName(String coffeeName) { this.coffeeName = coffeeName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
        public String getPickupTime() { return pickupTime; }
        public void setPickupTime(String pickupTime) { this.pickupTime = pickupTime; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
    }
    static class ExchangeRequest {
        private Long userId;
        private Long rewardId;

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public Long getRewardId() { return rewardId; }
        public void setRewardId(Long rewardId) { this.rewardId = rewardId; }
    }
}