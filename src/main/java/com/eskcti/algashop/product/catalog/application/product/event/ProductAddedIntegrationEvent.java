package com.eskcti.algashop.product.catalog.application.product.event;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.eskcti.algashop.product.catalog.application.IntegrationEvent;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductAddedIntegrationEvent implements IntegrationEvent {
	private UUID productId;
	private OffsetDateTime addedAt;

	@Override
	public String getAggregateId() {
		if (productId == null) {
			return null;
		}
		return productId.toString();
	}
}