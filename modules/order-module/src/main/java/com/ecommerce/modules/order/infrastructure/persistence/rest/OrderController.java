package com.ecommerce.modules.order.infrastructure.persistence.rest;

import com.ecommerce.modules.order.application.dto.CancelOrderCommand;
import com.ecommerce.modules.order.application.dto.CreateOrderCommand;
import com.ecommerce.modules.order.application.dto.OrderDto;
import com.ecommerce.modules.order.application.usecase.CancelOrderUseCase;
import com.ecommerce.modules.order.application.usecase.GetOrderByIdUseCase;
import com.ecommerce.modules.order.application.usecase.GetOrdersByUserUseCase;
import com.ecommerce.modules.order.application.usecase.PlaceOrderUseCase;
import com.ecommerce.shared.infrastructure.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Orders", description = "Order Management APIs")
@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final PlaceOrderUseCase placeOrderUseCase;
    private final GetOrderByIdUseCase getOrderByIdUseCase;
    private final GetOrdersByUserUseCase getOrdersByUserUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;

    @Operation(
            summary = "Place new order",
            description = "Create a new order. Customer only.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PostMapping
    @PreAuthorize("hasAnyAuthority('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderDto>> placeOrder(
            @Valid @RequestBody CreateOrderCommand command
    ) {
        log.info("Place order request for user: {}", command.userId());

        OrderDto order = placeOrderUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order placed successfully", order));
    }

    @Operation(
            summary = "Get order by ID",
            description = "Get order details by ID",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CUSTOMER', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderDto>> getOrderById(
            @PathVariable Long id
    ) {
        log.info("Get order request: {}", id);

        OrderDto order = getOrderByIdUseCase.execute(id);

        return ResponseEntity.ok(ApiResponse.success(order));
    }

    @Operation(
            summary = "Get orders by user ID",
            description = "Get all orders for a specific user",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyAuthority('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getOrdersByUser(
            @PathVariable Long userId
    ) {
        log.info("Get orders for user: {}", userId);

        List<OrderDto> orders = getOrdersByUserUseCase.execute(userId);

        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @Operation(
            summary = "Cancel order",
            description = "Cancel an existing order. Customer only.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyAuthority('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderDto>> cancelOrder(
            @PathVariable Long id,
            @Valid @RequestBody CancelOrderRequest request
    ) {
        log.info("Cancel order request: {}", id);

        CancelOrderCommand command = new CancelOrderCommand(id, request.reason());
        OrderDto order = cancelOrderUseCase.execute(command);

        return ResponseEntity.ok(
                ApiResponse.success("Order cancelled successfully", order)
        );
    }

    public record CancelOrderRequest(
            @NotBlank(message = "Cancellation reason is required")
            String reason
    ) {}
}
