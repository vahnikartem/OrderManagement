package com.ordermanagement.processing.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Builder
@ToString
public class Order<T extends Product> {

    private final int id;
    private final T product;
    private final int quantity;

    @Setter
    @Builder.Default
    private volatile OrderStatus status = OrderStatus.NEW;

    public double getTotalPrice() {
        return product.getPrice() * quantity;
    }
}
