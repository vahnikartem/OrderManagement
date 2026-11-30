package com.ordermanagement.threads.service;

import com.ordermanagement.processing.exception.InvalidOrderException;
import com.ordermanagement.processing.model.Order;
import com.ordermanagement.processing.model.Product;
import com.ordermanagement.processing.service.OrderProcessor;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class OrderThreadService {

    private final List<OrderProcessor<? extends Product>> processors;
    private final int threadCount;

    public OrderThreadService(List<OrderProcessor<? extends Product>> processors, int threadCount) {
        this.processors = List.copyOf(processors);
        this.threadCount = threadCount;
    }

    public void processAll(List<Order<? extends Product>> orders) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            orders.forEach(order -> executor.submit(() -> processOrder(order)));
        } finally {
            executor.shutdown();
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        }
    }

    private void processOrder(Order<? extends Product> order) {
        OrderProcessor<? extends Product> processor = processors.stream()
                .filter(p -> p.supports(order))
                .findFirst()
                .orElse(null);

        if (processor == null) {
            log("Замовлення #" + order.getId() + ": немає процесора для "
                    + order.getProduct().getClass().getSimpleName());
            return;
        }

        try {
            Order<? extends Product> result = processor.process(order);
            log(String.format("Замовлення #%d (%s, %d шт.) — %s, сума %.2f",
                    result.getId(), result.getProduct().getName(), result.getQuantity(),
                    result.getStatus(), result.getTotalPrice()));
        } catch (InvalidOrderException e) {
            log("Замовлення #" + order.getId() + " відхилено: " + e.getMessage());
        }
    }

    private static synchronized void log(String message) {
        System.out.println("[" + Thread.currentThread().getName() + "] " + message);
    }
}
