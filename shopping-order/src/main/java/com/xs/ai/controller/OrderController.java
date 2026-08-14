package com.xs.ai.Controller;

import com.xs.ai.Entity.Order;
import com.xs.ai.Entity.User;
import com.xs.ai.Config.HttpResult;
import com.xs.ai.Service.OrderService;
import com.xs.ai.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @GetMapping("/my")
    public HttpResult my(@RequestParam Long userId, @RequestParam(required = false) String productName) {
        List<Order> orders = orderService.listByUserWithItems(userId, productName);
        return HttpResult.successResult(orders);
    }

    @PostMapping("/create")
    public HttpResult create(@RequestParam String phone,
                             @RequestParam Long productId,
                             @RequestParam Integer count,
                             @RequestParam String address) {
        User user = userService.findByUsername(phone);
        if (user == null) {
            return HttpResult.errorResult("用户不存在");
        }
        try {
            Order order = orderService.createOrder(user.getUserId(), productId, count, address);
            return HttpResult.successResult(order);
        } catch (IllegalArgumentException e) {
            return HttpResult.errorResult(e.getMessage());
        }
    }

    @PostMapping("/cancel")
    public HttpResult cancel(@RequestParam String phone, @RequestParam String orderNo) {
        User user = userService.findByUsername(phone);
        if (user == null) {
            return HttpResult.errorResult("用户不存在");
        }
        try {
            orderService.cancelOrder(user.getUserId(), orderNo);
            return HttpResult.successResult("取消成功");
        } catch (IllegalArgumentException e) {
            return HttpResult.errorResult(e.getMessage());
        }
    }
}
