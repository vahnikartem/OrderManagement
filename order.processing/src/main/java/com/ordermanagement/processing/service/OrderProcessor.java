package com.ordermanagement.processing.service;

import com.ordermanagement.processing.exception.InvalidOrderException;
import com.ordermanagement.processing.internal.OrderValidator;
import com.ordermanagement.processing.model.Order;
import com.ordermanagement.processing.model.OrderStatus;
import com.ordermanagement.processing.model.Product;

public class OrderProcessor<T extends Product> {

    private final Class<T> productType;

    public OrderProcessor(Class<T> productType) {
        this.productType = productType;
    }

    public boolean supports(Order<? extends Product> order) {
        return order != null && productType.isInstance(order.getProduct());
    }

    public Order<T> process(Order<? extends Product> order) throws InvalidOrderException {
        if (!supports(order)) {
            throw new InvalidOrderException("Процесор для " + productType.getSimpleName()
                    + " не може обробити замовлення #" + (order == null ? "?" : order.getId()));
        }

        Order<T> typedOrder = cast(order);

        try {
            OrderValidator.validate(typedOrder);
        } catch (InvalidOrderException e) {
            typedOrder.setStatus(OrderStatus.REJECTED);
            throw e;
        }

        typedOrder.setStatus(OrderStatus.PROCESSED);
        return typedOrder;
    }

    @SuppressWarnings("unchecked")
    private Order<T> cast(Order<? extends Product> order) {
        return (Order<T>) order;
    }

    public Class<T> getProductType() {
        return productType;
    }
}
