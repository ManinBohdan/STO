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

        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("orders", orderService.getAllOrders());


        model.addAttribute("newClient", new Client());
        model.addAttribute("newVehicle", new Vehicle());
        model.addAttribute("newOrder", new ServiceOrder());

        return "dashboard";
    }

    @PostMapping("/clients/create")
    public String createClient(@ModelAttribute("newClient") Client client) {
        try {

            clientService.registerClient(client);
        } catch (Exception e) {
            System.err.println("Дублікат " + e.getMessage());

        }
        return "redirect:/";
    }

    @PostMapping("/clients/{id}/vehicles")
    public String addVehicle(@PathVariable("id") Long clientId,
                             @ModelAttribute("newVehicle") Vehicle vehicle) {
        vehicle.setId(null);
        try {

            VinResultDto carData = vinDecoderService.decodeVin(vehicle.getVin());


            String make = (carData != null && carData.getMake() != null) ? carData.getMake() : "Невідомо";
            String model = (carData != null && carData.getModel() != null) ? carData.getModel() : "Невідомо";

            int year = 2000;
            if (carData != null && carData.getYear() != null && !carData.getYear().isEmpty()) {
                try {
                    year = Integer.parseInt(carData.getYear());
                } catch (NumberFormatException nfe) {
                    System.err.println("Не вдалося визначити рік, ставимо 2000: " + carData.getYear());
                }
            }

            vehicle.setMake(make);
            vehicle.setModel(model);
            vehicle.setYear(year);

            clientService.addVehicleToClient(clientId, vehicle);

        } catch (Exception e) {

            System.err.println("Помилка при додаванні авто: " + e.getMessage());
            e.printStackTrace();

            try {
                vehicle.setMake("Невідомо");
                vehicle.setModel("Помилка API / Дублікат");
                vehicle.setYear(2000);
                clientService.addVehicleToClient(clientId, vehicle);
            } catch (Exception dbError) {
                System.err.println("Збереження неможливо " + dbError.getMessage());
            }
        }

        return "redirect:/";
    }

    @PostMapping("/vehicles/{id}/orders")
    public String createOrder(@PathVariable("id") Long vehicleId, @ModelAttribute("newOrder") ServiceOrder order) {
        order.setId(null);
        orderService.createOrder(vehicleId, order);
        return "redirect:/";
    }

    @PostMapping("/orders/{id}/complete")
    public String completeOrder(@PathVariable("id") Long orderId) {

        orderService.updateOrderStatus(orderId, "Замовлення завершено");
        return "redirect:/";
    }

}
