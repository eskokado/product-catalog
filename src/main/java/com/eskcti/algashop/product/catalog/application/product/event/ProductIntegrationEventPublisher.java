package com.eskcti.algashop.product.catalog.application.product.event;

import com.eskcti.algashop.product.catalog.application.IntegrationEvent;

public interface ProductIntegrationEventPublisher {
	void send(IntegrationEvent event);
}
