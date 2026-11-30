package com.ordermanagement.threads.app;

import com.ordermanagement.processing.exception.InvalidOrderException;
import com.ordermanagement.processing.factory.ProductFactory;
import com.ordermanagement.processing.model.Clothing;
import com.ordermanagement.processing.model.Electronics;
import com.ordermanagement.processing.model.Order;
import com.ordermanagement.processing.model.OrderStatus;
import com.ordermanagement.processing.model.Product;
import com.ordermanagement.processing.service.OrderProcessor;
import com.ordermanagement.storage.repository.OrderRepository;
import com.ordermanagement.threads.service.OrderThreadService;

import java.util.List;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        ProductFactory factory = new ProductFactory();
        OrderRepository repository = new OrderRepository();

        factory.createOrders(8).forEach(repository::save);
        repository.save(factory.createOrder(factory.createClothing(), 0));

        System.out.println("===== УСІ ЗАМОВЛЕННЯ =====");
        repository.findAll().forEach(Main::printOrder);

        System.out.println("\n===== ЛИШЕ ОДЯГ =====");
        List<Order<Clothing>> clothingOrders = repository.findByType(Clothing.class);
        clothingOrders.forEach(order -> System.out.println(
                "#" + order.getId() + " " + order.getProduct().getName()
                        + ", розмір " + order.getProduct().getSize()));

        System.out.println("\n===== ПЕРЕВІРКА ТИПУ ПРОЦЕСОРА =====");
        OrderProcessor<Electronics> electronicsProcessor = new OrderProcessor<>(Electronics.class);
        try {
            electronicsProcessor.process(clothingOrders.get(0));
        } catch (InvalidOrderException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }

        System.out.println("\n===== БАГАТОПОТОКОВА ОБРОБКА =====");
        List<OrderProcessor<? extends Product>> processors = List.of(
                new OrderProcessor<>(Clothing.class),
                electronicsProcessor);
        new OrderThreadService(processors, 3).processAll(repository.findAll());

        System.out.println("\n===== ПІДСУМОК =====");
        for (OrderStatus status : OrderStatus.values()) {
            System.out.println(status + ": " + repository.findByStatus(status).size());
        }
    }

    private static void printOrder(Order<? extends Product> order) {
        System.out.printf("#%d %s — %s, %d шт.%n",
                order.getId(),
                order.getProduct().getClass().getSimpleName(),
                order.getProduct().getName(),
                order.getQuantity());
    }
}
