package com.ecommerce.modules.order.application.mapper;

import com.ecommerce.modules.order.application.dto.OrderDto;
import com.ecommerce.modules.order.application.dto.OrderItemDto;
import com.ecommerce.modules.order.application.dto.ShippingAddressDto;
import com.ecommerce.modules.order.domain.model.Order;
import com.ecommerce.modules.order.domain.model.OrderItem;
import com.ecommerce.modules.order.domain.valueobject.OrderItemData;
import com.ecommerce.modules.order.domain.valueobject.ShippingAddress;
import com.ecommerce.shared.domain.valueobject.Money;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "status", expression = "java(order.getStatus().name())")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "shippingAddress", source = "shippingAddress")
    @Mapping(target = "totalAmount", expression = "java(order.getTotalAmount().amount())")
    @Mapping(target = "currency", expression = "java(order.getTotalAmount().currency().getCurrencyCode())")
    @Mapping(target = "itemsCount", expression = "java(order.getItemsCount())")
    @Mapping(target = "totalQuantity", expression = "java(order.getTotalQuantity())")
    OrderDto toDto(Order order);

    List<OrderDto> toDtoList(List<Order> orders);

    @Mapping(target = "unitPrice", expression = "java(item.getUnitPrice().amount())")
    @Mapping(target = "currency", expression = "java(item.getUnitPrice().currency().getCurrencyCode())")
    @Mapping(target = "totalPrice", expression = "java(item.getTotalPrice().amount())")
    OrderItemDto toItemDto(OrderItem item);

    List<OrderItemDto> toItemDtoList(List<OrderItem> items);

    ShippingAddressDto toAddressDto(ShippingAddress address);

    default ShippingAddress toAddress(ShippingAddressDto dto) {
        if (dto == null) {
            return null;
        }

        return ShippingAddress.complete(
                dto.fullName(),
                dto.phoneNumber(),
                dto.streetAddress(),
                dto.city(),
                dto.state(),
                dto.postalCode(),
                dto.country()
        );
    }

    default OrderItemData toItemData(
            Long productId,
            String productName,
            String sku,
            int quantity,
            BigDecimal unitPrice,
            String currency
    ) {
        Money price = new Money(unitPrice, Currency.getInstance(currency));

        return OrderItemData.of(
                productId,
                productName,
                sku,
                quantity,
                price
        );
    }
}
