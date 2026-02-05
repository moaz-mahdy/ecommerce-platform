package com.ecommerce.modules.order.application.usecase;

import com.ecommerce.modules.order.application.dto.CreateOrderCommand;
import com.ecommerce.modules.order.application.dto.OrderDto;
import com.ecommerce.modules.order.application.mapper.OrderMapper;
import com.ecommerce.modules.order.domain.model.Order;
import com.ecommerce.modules.order.domain.repository.OrderRepository;
import com.ecommerce.modules.order.domain.service.OrderNumberGenerator;
import com.ecommerce.modules.order.domain.valueobject.OrderItemData;
import com.ecommerce.modules.order.domain.valueobject.ShippingAddress;
import com.ecommerce.modules.product.domain.model.Product;
import com.ecommerce.modules.product.domain.model.ProductVariant;
import com.ecommerce.modules.product.domain.repository.ProductRepository;
import com.ecommerce.shared.application.event.EventPublisher;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class PlaceOrderUseCase {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final EventPublisher eventPublisher;

    @Transactional
    public OrderDto execute(CreateOrderCommand command) {
        log.info("Placing order for user: {}", command.userId());

        List<OrderItemData> itemsData = prepareOrderItems(command.items());

        ShippingAddress shippingAddress = orderMapper.toAddress(command.shippingAddress());

        String orderNumber = generateUniqueOrderNumber();

        Order order = Order.create(
                command.userId(),
                orderNumber,
                itemsData,
                shippingAddress
        );

        order = orderRepository.save(order);

        log.info("Order created successfully: {} with {} items",
                order.getOrderNumber(),
                order.getItemsCount());

        eventPublisher.publishAll(order.getDomainEvents());
        order.clearDomainEvents();

        return orderMapper.toDto(order);
    }

    private List<OrderItemData> prepareOrderItems(
            List<CreateOrderCommand.CreateOrderItemDto> items
    ) {
        List<OrderItemData> itemsData = new ArrayList<>();

        for (CreateOrderCommand.CreateOrderItemDto item : items) {

            Product product = productRepository.findById(String.valueOf(item.productId()))
                    .orElseThrow(() -> new NotFoundException("Product", item.productId().toString()));

            if (!product.isAvailableForPurchase()) {
                throw new DomainException(
                        "Product is not available for purchase: " + product.getName()
                );
            }

            ProductVariant variant = product.getVariants().stream()
                    .filter(ProductVariant::isAvailableForPurchase)
                    .findFirst()
                    .orElseThrow(() -> new DomainException(
                            "No available variants for product: " + product.getName()
                    ));

            OrderItemData itemData = orderMapper.toItemData(
                    Long.valueOf(product.getId()),
                    product.getName(),
                    variant.getSku().value(),
                    item.quantity(),
                    variant.getPrice().amount(),
                    variant.getPrice().currency().getCurrencyCode()
            );

            itemsData.add(itemData);
        }

        return itemsData;
    }

    private String generateUniqueOrderNumber() {
        String orderNumber;
        int attempts = 0;
        int maxAttempts = 5;

        do {
            orderNumber = OrderNumberGenerator.generate();
            attempts++;

            if (attempts >= maxAttempts) {
                throw new DomainException(
                        "Failed to generate unique order number after " + maxAttempts + " attempts"
                );
            }
        } while (orderRepository.existsByOrderNumber(orderNumber));

        return orderNumber;
    }
}
