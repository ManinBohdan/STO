package com.sto.manager.controller;

import com.sto.manager.dto.VinResultDto;
import com.sto.manager.model.Client;
import com.sto.manager.model.ServiceOrder;
import com.sto.manager.model.Vehicle;
import com.sto.manager.service.ClientService;
import com.sto.manager.service.OrderService;
import com.sto.manager.service.VinDecoderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class StoController {

    private final ClientService clientService;
    private final OrderService orderService;
    private final VinDecoderService vinDecoderService;

    @GetMapping
    public String showDashboard(Model model) {
        // Загружаем данные из БД и передаем их на HTML-страницу
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("orders", orderService.getAllOrders());

        // Создаем пустые объекты для форм добавления (чтобы Thymeleaf мог их заполнить)
        model.addAttribute("newClient", new Client());
        model.addAttribute("newVehicle", new Vehicle());
        model.addAttribute("newOrder", new ServiceOrder());

        return "dashboard"; // Спринг будет искать файл dashboard.html в папке templates
    }

    @PostMapping("/clients/create")
    public String createClient(@ModelAttribute("newClient") Client client) {
        try {
            // 🔥 Обернули в try-catch: если прилетит дубликат телефона/ID, база не уронит сервер
            clientService.registerClient(client);
        } catch (Exception e) {
            System.err.println("⚠️ Попытка добавить дубликата клиента: " + e.getMessage());
            // Сервер больше не падает в 500 ошибку, а просто идет дальше
        }
        return "redirect:/"; // После сохранения или дубликата просто обновляем главную страницу
    }

    @PostMapping("/clients/{id}/vehicles")
    public String addVehicle(@PathVariable("id") Long clientId,
                             @ModelAttribute("newVehicle") Vehicle vehicle) {
        vehicle.setId(null);
        try {
            // 1. Отправляем VIN в API
            VinResultDto carData = vinDecoderService.decodeVin(vehicle.getVin());

            // 2. Страховка от NULL: если API вернуло null, подставляем безопасные дефолты
            String make = (carData != null && carData.getMake() != null) ? carData.getMake() : "Неизвестно";
            String model = (carData != null && carData.getModel() != null) ? carData.getModel() : "Определить на месте";

            int year = 2000; // Дефолтный год на случай сбоя парсинга
            if (carData != null && carData.getYear() != null && !carData.getYear().isEmpty()) {
                try {
                    year = Integer.parseInt(carData.getYear());
                } catch (NumberFormatException nfe) {
                    System.err.println("Не удалось распарсить год, ставим 2000: " + carData.getYear());
                }
            }

            // Записываем очищенные данные в объект машины
            vehicle.setMake(make);
            vehicle.setModel(model);
            vehicle.setYear(year);

            // 3. Переносим сохранение внутрь try! Если БД начнет ругаться — мы это поймаем
            clientService.addVehicleToClient(clientId, vehicle);

        } catch (Exception e) {
            // Если упало API, упал интернет или база данных — этот блок спасет приложение от экрана 500
            System.err.println("🛑 ПРОИЗОШЛА ОШИБКА ПРИ ДОБАВЛЕНИИ АВТО: " + e.getMessage());
            e.printStackTrace(); // Печатаем подробный след ошибки в консоль IntelliJ IDEA

            // Спасаем операцию: создаем безопасную "заглушку", чтобы мастер мог работать дальше
            try {
                vehicle.setMake("Неизвестно");
                vehicle.setModel("Ошибка API / Дубликат");
                vehicle.setYear(2000);
                clientService.addVehicleToClient(clientId, vehicle);
            } catch (Exception dbError) {
                System.err.println("Критический сбой базы данных, сохранение невозможно: " + dbError.getMessage());
            }
        }

        return "redirect:/"; // В любом случае мирно возвращаем пользователя на главную страницу
    }

    @PostMapping("/vehicles/{id}/orders")
    public String createOrder(@PathVariable("id") Long vehicleId, @ModelAttribute("newOrder") ServiceOrder order) {
        order.setId(null);
        orderService.createOrder(vehicleId, order);
        return "redirect:/";
    }

    @PostMapping("/orders/{id}/complete")
    public String completeOrder(@PathVariable("id") Long orderId) {
        // Меняем статус на ГОТОВ. Внутри сервиса сработает отправка уведомления в ТГ!
        orderService.updateOrderStatus(orderId, "Замовлення завершено");
        return "redirect:/";
    }

}
