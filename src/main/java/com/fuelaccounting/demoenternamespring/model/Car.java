package com.fuelaccounting.demoenternamespring.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String brand;         // має збігатися з th:field="*{brand}"
    private String plateNumber;   // має збігатися з th:field="*{plateNumber}"
    private Double engineVolume;  // має збігатися з th:field="*{engineVolume}"
    private Double totalMileage = 0.0; // Поточний показник одометра
}