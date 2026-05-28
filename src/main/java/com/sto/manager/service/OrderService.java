package com.sto.manager.service;

import com.sto.manager.model.ServiceOrder;
import com.sto.manager.model.Vehicle;
import com.sto.manager.repository.ServiceOrderRepository;
import com.sto.manager.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
@RequiredArgsConstructor
public class OrderService {
    @Autowired
    private TelegramBotService telegramBotService;
    private final ServiceOrderRepository orderRepository;
    private final VehicleRepository vehicleRepository;

    @Transactional
        public ServiceOrder createOrder(Long vehicleId, ServiceOrder order) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Машина з ID " + vehicleId + " не знайдена"));

        order.setVehicle(vehicle);

        // Сначала сохраняем заказ в БД
        ServiceOrder savedOrder = orderRepository.save(order);

        // 🚀 ТОЧЕЧНОЕ УВЕДОМЛЕНИЕ О НАЧАЛЕ РЕМОНТА
        try {
            if (vehicle.getClient() != null) {
                var client = vehicle.getClient();
                telegramBotService.sendRepairStartedNotification(
                        client.getTelegramChatId(), // Твой геттер для Telegram ID
                        client.getName(),
                        savedOrder.getDescription(),
                        savedOrder.getPrice()
                );
            }
        } catch (Exception e) {
            System.err.println("Помилка відправки повідомлення в Telegram: " + e.getMessage());
        }

        return savedOrder;
    }

    @Transactional
    public ServiceOrder updateOrderStatus(Long orderId, String newStatus) {
        ServiceOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Заказ с ID " + orderId + " не найден"));

        order.setStatus(newStatus);
        ServiceOrder updatedOrder = orderRepository.save(order);

        // --- МАГИЯ TELEGRAM ---
        // Проверяем, что статус стал "Замовлення завершено" (как в твоей БД)
        if ("Замовлення завершено".equals(newStatus)) {
            try {
                // Достаем клиента через связь Заказ -> Машина -> Клиент
                if (order.getVehicle() != null && order.getVehicle().getClient() != null) {
                    var client = order.getVehicle().getClient();

                    // Вызываем метод уведомления
                    telegramBotService.sendRepairFinishedNotification(
                            client.getTelegramChatId(),
                            client.getName(),
                            order.getDescription()
                    );
                }
            } catch (Exception e) {
                System.err.println("Помилка відправки Telegram: " + e.getMessage());
            }
        }
        // ----------------------

        return updatedOrder;
    }

    public List<ServiceOrder> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }

    public List<ServiceOrder> getAllOrders() {
        return orderRepository.findAll();
    }

}
