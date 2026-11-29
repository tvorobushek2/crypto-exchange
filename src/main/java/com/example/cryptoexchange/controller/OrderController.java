package com.example.cryptoexchange.controller;

import com.example.cryptoexchange.dto.OrderDto;
import com.example.cryptoexchange.model.Order;
import com.example.cryptoexchange.model.OrderType;
import com.example.cryptoexchange.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Операции с торговыми заявками")
public class OrderController {

    private final OrderService orderService;
    private final OrderRequestMapper orderMapper;

    public OrderController(OrderService orderService, OrderRequestMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @Operation(summary = "Создать новую заявку",
               description = "Создаёт заявку на покупку/продажу криптовалюты")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Заявка создана"),
        @ApiResponse(responseCode = "400", description = "Некорректные данные или недостаточно средств"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderDto dto) {
        Order order = orderMapper.toEntity(dto);
        return ResponseEntity.ok(orderService.addOrder(order));
    }

    @Operation(summary = "Получить все заявки")
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @Operation(summary = "Получить заявку по ID")
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderOrThrow(id));
    }

    @Operation(summary = "Получить заявки по символу криптовалюты",
               description = "Фильтрация: BTC, ETH, USDT и т.д.")
    @GetMapping("/symbol/{symbol}")
    public ResponseEntity<List<Order>> getOrdersBySymbol(@PathVariable String symbol) {
        return ResponseEntity.ok(orderService.findOrdersBySymbol(symbol));
    }

    @Operation(summary = "Получить заявки по типу",
               description = "Фильтрация: BUY или SELL")
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Order>> getOrdersByType(@PathVariable String type) {
        OrderType orderType = OrderType.valueOf(type.toUpperCase());
        return ResponseEntity.ok(orderService.findOrdersByType(orderType));
    }

    @Operation(summary = "Обновить заявку")
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable Long id, @RequestBody OrderDto dto) {
        Order order = orderMapper.toEntity(dto);
        return ResponseEntity.ok(orderService.updateOrder(id, order));
    }

    @Operation(summary = "Удалить заявку",
               description = "Только для роли ADMIN")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}