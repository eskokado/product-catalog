package com.eskcti.algashop.product.catalog.application;

public interface LocalEventPublisher {
    void send(Object message);
}
