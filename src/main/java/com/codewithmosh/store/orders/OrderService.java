package com.codewithmosh.store.orders;

import com.codewithmosh.store.authentication.AuthService;
import com.codewithmosh.store.common.exceptions.OrderNotFoundException;
import com.codewithmosh.store.orders.dto.OrderResponse;
import com.codewithmosh.store.users.User;
import lombok.AllArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class OrderService {

    private final AuthService authService;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    public List<OrderResponse> getAllOrders() {
        User currentCustomer = authService.getCurrentUser();
        List<Order> orders = orderRepository.getOrdersByCustomer(currentCustomer);
        return orders.stream().map(orderMapper::toDto).toList();
    }

    public OrderResponse getOrder(Long orderId) {
        Order order = orderRepository.getOrderById(orderId).orElseThrow(() -> new OrderNotFoundException());
        User currentCustomer = authService.getCurrentUser();
        if (!order.isPlacedBy(currentCustomer))
            throw new AccessDeniedException("You don't have access to this order");

        return orderMapper.toDto(order);
    }
}