package com.example.cryptoexchange.service;

import com.example.cryptoexchange.exception.InsufficientBalanceException;
import com.example.cryptoexchange.exception.OrderNotFoundException;
import com.example.cryptoexchange.exception.UserNotFoundException;
import com.example.cryptoexchange.model.CustomerUser;
import com.example.cryptoexchange.model.Order;
import com.example.cryptoexchange.model.OrderType;
import com.example.cryptoexchange.model.User;
import com.example.cryptoexchange.repository.OrderRepository;
import com.example.cryptoexchange.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Order addOrder(Order order) {
        logger.info("Создание заявки: userId={}, symbol={}, type={}",
                order.getUserId(), order.getCryptoSymbol(), order.getType());

        User user = userRepository.findById(order.getUserId())
                .orElseThrow(() -> {
                    logger.warn("Пользователь {} не найден", order.getUserId());
                    return new UserNotFoundException(order.getUserId());
                });

        if (order.getType() == OrderType.BUY && user instanceof CustomerUser) {
            CustomerUser customer = (CustomerUser) user;
            double total = order.getAmount() * order.getPrice();
            if (customer.getWalletBalance() < total) {
                logger.warn("Недостаточно средств у пользователя {}: требуется {}, доступно {}",
                        customer.getId(), total, customer.getWalletBalance());
                throw new InsufficientBalanceException(user.getId(), total, customer.getWalletBalance());
            }
        }

        Order saved = orderRepository.save(order);
        logger.info("Заявка создана с ID={}", saved.getId());
        return saved;
    }

    @Override
    public Order updateOrder(Long id, Order order) {
        logger.info("Обновление заявки ID={}", id);
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        existing.setCryptoSymbol(order.getCryptoSymbol());
        existing.setAmount(order.getAmount());
        existing.setPrice(order.getPrice());
        existing.setType(order.getType());
        existing.setStatus(order.getStatus());
        return orderRepository.save(existing);
    }

    @Override
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    @Override
    public Order getOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    public List<Order> getAllOrders() {
        logger.debug("Получение всех заявок");
        return orderRepository.findAll();
    }

    @Override
    public List<Order> findOrdersBySymbol(String symbol) {
        logger.debug("Поиск заявок по символу {}", symbol);
        return orderRepository.findByCryptoSymbolIgnoreCase(symbol);
    }

    @Override
    public List<Order> findOrdersByType(OrderType type) {
        logger.debug("Поиск заявок по типу {}", type);
        return orderRepository.findByType(type);
    }

    @Override
    public boolean deleteOrder(Long id) {
        logger.info("Удаление заявки ID={}", id);
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            logger.info("Заявка ID={} удалена", id);
            return true;
        }
        throw new OrderNotFoundException(id);
    }
}