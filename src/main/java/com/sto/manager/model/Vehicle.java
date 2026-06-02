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

    @Column(nullable = false, length = 17, unique = true)
    private String vin;

    private String make;  // Марка
    private String model; // Модель
    private Integer year; // Рік випуску

   // private Integer mileage;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;
}
