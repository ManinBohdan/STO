package com.sto.manager.model;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor


public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 17, unique = true) // VIN всегда 17 символов
    private String vin;

    private String make;  // Марка (например, BMW)
    private String model; // Модель (например, X5)
    private Integer year; // Год выпуска

    private Integer mileage; // Текущий пробег (нужен для нашей инновационной фичи)

    // Много машин могут принадлежать одному клиенту
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false) // Внешний ключ в таблице БД
    private Client client;
}
