package edu.cafuc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import edu.cafuc.mapper.OrderMapper;
import edu.cafuc.mapper.UserMapper;
import edu.cafuc.model.Coffee;
import edu.cafuc.model.Order;
import edu.cafuc.model.User;
import edu.cafuc.websocket.CoffeeNotifyHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class StoreService {

    @Autowired
    private CoffeeService coffeeService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;

    // 顾客下单
    public Order placeOrder(String customerName, String coffeeName, String phone,
                            String remark, String pickupTimeStr, Long userId) {
        // 1. 验证咖啡
        Coffee coffee = coffeeService.findCoffeeByName(coffeeName)
                .orElseThrow(() -> new RuntimeException("咖啡[" + coffeeName + "]不在菜单中"));

        // 2. 生成订单号
        String orderId = "CO" + System.currentTimeMillis() +
                String.format("%04d", new Random().nextInt(10000));

        // 3. 创建订单
        Order order = new Order();
        order.setOrderId(orderId);
        order.setCustomerName(customerName);
        order.setCoffeeName(coffee.getName());
        order.setCoffeePrice(java.math.BigDecimal.valueOf(coffee.getPrice()));
        order.setStatus(Order.OrderStatus.PENDING.name());
        order.setUserId(userId);

        if (phone != null && !phone.isEmpty()) {
            order.setCustomerPhone(phone);
        }

        // 设置备注
        if (remark != null && !remark.isEmpty()) {
            order.setRemark(remark);
            System.out.println("订单备注：" + remark);
        }

        // 预约时间
        if (pickupTimeStr != null && !pickupTimeStr.isEmpty()) {
            try {
                LocalDateTime pickupTime = LocalDateTime.parse(pickupTimeStr);
                order.setPickupTime(pickupTime);
                System.out.println("预约取餐时间：" + pickupTime);
            } catch (Exception e) {
                System.out.println("解析预约时间失败，格式：" + pickupTimeStr);
            }
        }

        // 4. 保存到数据库
        orderMapper.insert(order);
        System.out.println("新订单：" + orderId + "，顾客：" + customerName + "，咖啡：" + coffeeName);

        // 5. 增加积分（下单后立即加）
        addPointsForOrder(order);

        // 6. 异步制作咖啡
        makeCoffeeAsync(order);

        return order;
    }

    // 异步制作咖啡（完成后推送通知）
    private void makeCoffeeAsync(Order order) {
        new Thread(() -> {
            try {
                // 更新状态：制作中
                order.setStatus(Order.OrderStatus.MAKING.name());
                orderMapper.updateById(order);

                // 模拟制作耗时
                int makingTime = getMakingTime(order.getCoffeeName());
                Thread.sleep(makingTime * 1000L);

                // 制作完成
                order.setStatus(Order.OrderStatus.FINISHED.name());
                order.setFinishTime(LocalDateTime.now());
                orderMapper.updateById(order);

                // 推送通知给顾客
                CoffeeNotifyHandler.notifyCoffeeReady(order.getOrderId(), order.getCustomerName());

                System.out.println("订单完成：" + order.getOrderId());
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // 下单成功后增加积分
    private void addPointsForOrder(Order order) {
        System.out.println("=== 开始增加积分，订单用户ID: " + order.getUserId());

        if (order.getUserId() != null && order.getUserId() > 0) {
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                // 每消费1元送1积分
                int pointsToAdd = order.getCoffeePrice().intValue();
                int newPoints = user.getPoints() + pointsToAdd;
                user.setPoints(newPoints);

                // 更新会员等级
                String newLevel = calculateLevel(newPoints);
                user.setLevel(newLevel);

                userMapper.updateById(user);
                System.out.println("用户[" + user.getNickname() + "] 消费 " + order.getCoffeePrice() +
                        " 元，获得 " + pointsToAdd + " 积分，当前积分：" + newPoints +
                        "，等级：" + newLevel);
            } else {
                System.out.println("=== 用户不存在！userId=" + order.getUserId());
            }
        } else {
            System.out.println("=== order.getUserId() 为 null 或 0");
        }
    }

    // 根据积分计算会员等级
    private String calculateLevel(int points) {
        if (points >= 1000) return "钻石会员";
        if (points >= 500) return "黄金会员";
        if (points >= 200) return "白银会员";
        return "普通会员";
    }

    // 制作时间
    private int getMakingTime(String coffeeName) {
        switch (coffeeName) {
            case "美式": return 3;
            case "拿铁": return 5;
            case "卡布奇诺": return 6;
            case "摩卡": return 7;
            default: return 5;
        }
    }

    // 查看菜单
    public List<Coffee> getMenu() {
        return coffeeService.getAllCoffee();
    }

    // 查询订单（从数据库）
    public Order getOrderStatus(String orderId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderId, orderId);
        Order order = orderMapper.selectOne(wrapper);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }

    // 获取所有订单（从数据库）
    public List<Order> getAllOrders() {
        return orderMapper.selectList(null);
    }

    // 取消订单
    public void cancelOrder(String orderId) {
        Order order = getOrderStatus(orderId);
        if (order.getStatus().equals(Order.OrderStatus.FINISHED.name())) {
            throw new RuntimeException("订单已完成，无法取消");
        }
        if (order.getStatus().equals(Order.OrderStatus.PICKED.name())) {
            throw new RuntimeException("订单已取餐，无法取消");
        }
        order.setStatus(Order.OrderStatus.CANCELLED.name());
        orderMapper.updateById(order);
        System.out.println("订单已取消：" + orderId);
    }

    // 确认取餐
    public void confirmPickup(String orderId) {
        Order order = getOrderStatus(orderId);
        if (!order.getStatus().equals(Order.OrderStatus.FINISHED.name())) {
            throw new RuntimeException("订单未完成，无法取餐");
        }
        order.setStatus(Order.OrderStatus.PICKED.name());
        orderMapper.updateById(order);
        System.out.println("订单已取餐：" + orderId);
    }
}