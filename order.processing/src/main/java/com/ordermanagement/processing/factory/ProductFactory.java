package com.ordermanagement.processing.factory;

import com.ordermanagement.processing.model.Clothing;
import com.ordermanagement.processing.model.Electronics;
import com.ordermanagement.processing.model.Order;
import com.ordermanagement.processing.model.Product;
import net.datafaker.Faker;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class ProductFactory {

    private final Faker faker = new Faker();
    private final AtomicInteger orderIds = new AtomicInteger(1);

    public Clothing createClothing() {
        return Clothing.builder()
                .name(faker.commerce().productName())
                .price(faker.number().randomDouble(2, 100, 2000))
                .quantity(faker.number().numberBetween(1, 20))
                .size(faker.options().option("S", "M", "L", "XL"))
                .material(faker.options().option("Cotton", "Wool", "Polyester"))
                .build();
    }

    public Electronics createElectronics() {
        return Electronics.builder()
                .name(faker.commerce().productName())
                .price(faker.number().randomDouble(2, 500, 10000))
                .quantity(faker.number().numberBetween(1, 10))
                .warrantyMonths(faker.number().numberBetween(12, 36))
                .brand(faker.company().name())
                .build();
    }

    public <T extends Product> Order<T> createOrder(T product, int quantity) {
        return Order.<T>builder()
                .id(orderIds.getAndIncrement())
                .product(product)
                .quantity(quantity)
                .build();
    }

    public List<Order<? extends Product>> createOrders(int count) {
        return IntStream.range(0, count)
                .<Order<? extends Product>>mapToObj(i -> {
                    int quantity = faker.number().numberBetween(1, 5);
                    if (i % 2 == 0) {
                        return createOrder(createClothing(), quantity);
                    }
                    return createOrder(createElectronics(), quantity);
                })
                .toList();
    }
}
