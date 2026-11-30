package com.ordermanagement.storage.repository;

import com.ordermanagement.processing.model.Order;
import com.ordermanagement.processing.model.OrderStatus;
import com.ordermanagement.processing.model.Product;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class OrderRepository {

    private final List<Order<? extends Product>> orders = new CopyOnWriteArrayList<>();

    public void save(Order<? extends Product> order) {
        orders.add(order);
    }

    public List<Order<? extends Product>> findAll() {
        return List.copyOf(orders);
    }

    public <T extends Product> List<Order<T>> findByType(Class<T> type) {
        return orders.stream()
                .filter(order -> type.isInstance(order.getProduct()))
                .map(order -> OrderRepository.<T>cast(order))
                .toList();
    }

    public List<Order<? extends Product>> findByStatus(OrderStatus status) {
        return orders.stream()
                .filter(order -> order.getStatus() == status)
                .toList();
    }

    @SuppressWarnings("unchecked")
    private static <T extends Product> Order<T> cast(Order<? extends Product> order) {
        return (Order<T>) order;
    }
}
