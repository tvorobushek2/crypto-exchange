package com.example.cryptoexchange.service;

import com.example.cryptoexchange.exception.OrderNotFoundException;
import com.example.cryptoexchange.exception.UserNotFoundException;
import com.example.cryptoexchange.model.Order;
import com.example.cryptoexchange.model.OrderStatus;
import com.example.cryptoexchange.model.OrderType;
import com.example.cryptoexchange.model.CustomerUser;
import com.example.cryptoexchange.model.User;
import com.example.cryptoexchange.model.UserRole;
import com.example.cryptoexchange.repository.OrderRepository;
import com.example.cryptoexchange.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order testOrder;
    private User testUser;

    @BeforeEach
    public void setUp() {
        testOrder = new Order(1L, 1L, "BTC", 1.5, 30000.0, OrderType.BUY, OrderStatus.PENDING);
        testUser = new CustomerUser(1L, "trader", "t@t.com", "pass", 100000.0);
    }

    @Test
    public void testAddOrder() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        Order result = orderService.addOrder(testOrder);

        assertNotNull(result.getId());
        assertEquals("BTC", result.getCryptoSymbol());
        verify(orderRepository, times(1)).save(testOrder);
    }

    @Test
    public void testAddOrderUserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        Order badOrder = new Order(null, 999L, "BTC", 1.0, 30000.0, OrderType.BUY, OrderStatus.PENDING);

        assertThrows(UserNotFoundException.class, () -> orderService.addOrder(badOrder));
    }

    @Test
    public void testGetOrderById() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        Optional<Order> result = orderService.getOrderById(1L);

        assertTrue(result.isPresent());
        assertEquals("BTC", result.get().getCryptoSymbol());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    public void testGetOrderByIdNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrderOrThrow(999L));
    }

    @Test
    public void testFindOrdersBySymbol() {
        when(orderRepository.findByCryptoSymbolIgnoreCase("BTC")).thenReturn(Arrays.asList(testOrder));

        List<Order> btcOrders = orderService.findOrdersBySymbol("BTC");

        assertEquals(1, btcOrders.size());
        assertEquals("BTC", btcOrders.get(0).getCryptoSymbol());
        verify(orderRepository, times(1)).findByCryptoSymbolIgnoreCase("BTC");
    }

    @Test
    public void testFindOrdersByType() {
        when(orderRepository.findByType(OrderType.BUY)).thenReturn(Arrays.asList(testOrder));

        List<Order> buyOrders = orderService.findOrdersByType(OrderType.BUY);

        assertEquals(1, buyOrders.size());
        assertEquals(OrderType.BUY, buyOrders.get(0).getType());
        verify(orderRepository, times(1)).findByType(OrderType.BUY);
    }

    @Test
    public void testDeleteOrder() {
        when(orderRepository.existsById(1L)).thenReturn(true);
        doNothing().when(orderRepository).deleteById(1L);

        boolean isDeleted = orderService.deleteOrder(1L);

        assertTrue(isDeleted);
        verify(orderRepository, times(1)).deleteById(1L);
    }

    @Test
    public void testDeleteOrderNotFound() {
        when(orderRepository.existsById(999L)).thenReturn(false);

        assertThrows(OrderNotFoundException.class, () -> orderService.deleteOrder(999L));
    }

    @Test
    public void testUpdateOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        Order updated = new Order(null, 1L, "ETH", 2.0, 2000.0, OrderType.SELL, OrderStatus.FILLED);
        Order result = orderService.updateOrder(1L, updated);

        assertEquals("ETH", result.getCryptoSymbol());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    public void testGetAllOrders() {
        when(orderRepository.findAll()).thenReturn(Arrays.asList(testOrder));

        List<Order> all = orderService.getAllOrders();

        assertEquals(1, all.size());
        verify(orderRepository, times(1)).findAll();
    }
}