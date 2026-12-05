package com.eskcti.algashop.product.catalog.application.product.event;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.eskcti.algashop.product.catalog.application.IntegrationEvent;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDelistedIntegrationEvent implements IntegrationEvent {
	private UUID productId;
	private OffsetDateTime delistedAt;

	@Override
	public String getAggregateId() {
		if (productId == null) {
			return null;
		}
		return productId.toString();
	}
}