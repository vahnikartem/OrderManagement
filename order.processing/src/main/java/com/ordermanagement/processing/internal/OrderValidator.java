package com.ordermanagement.processing.internal;

import com.ordermanagement.processing.exception.InvalidOrderException;
import com.ordermanagement.processing.model.Order;
import com.ordermanagement.processing.model.Product;

public final class OrderValidator {

    private OrderValidator() {
    }

    public static void validate(Order<? extends Product> order) throws InvalidOrderException {
        if (order == null || order.getProduct() == null) {
            throw new InvalidOrderException("Замовлення або товар не задані");
        }

        Product product = order.getProduct();

        if (product.getName() == null || product.getName().isBlank()) {
            throw new InvalidOrderException("Назва товару не може бути порожньою");
        }

        if (product.getPrice() < 0) {
            throw new InvalidOrderException("Ціна товару не може бути від'ємною");
        }

        if (order.getQuantity() <= 0) {
            throw new InvalidOrderException("Кількість у замовленні #" + order.getId() + " має бути більшою за 0");
        }

        if (order.getQuantity() > product.getQuantity()) {
            throw new InvalidOrderException("Недостатньо товару «" + product.getName() + "» на складі");
        }
    }
}
