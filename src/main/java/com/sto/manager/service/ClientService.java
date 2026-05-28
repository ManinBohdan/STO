package com.sto.manager.service;


import com.sto.manager.model.Client;
import com.sto.manager.model.Vehicle;
import com.sto.manager.repository.ClientRepository;
import com.sto.manager.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor

public class ClientService {

    private final ClientRepository clientRepository;
    private final VehicleRepository vehicleRepository;

    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }
@Transactional
    public Client registerClient(Client client) {
        if (clientRepository.findByPhone(client.getPhone()).isPresent()) {
            throw new RuntimeException("Клієнт з таким номером телефону вже існує");
        }
        return clientRepository.save(client);
    }
@Transactional
    public Vehicle addVehicleToClient(Long clientId, Vehicle vehicle) {
    Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Клиент с ID " + clientId + " не найден"));

    vehicle.setClient(client);
    return vehicleRepository.save(vehicle);
}
}
