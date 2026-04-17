package com.fuelaccounting.demoenternamespring.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name; // Наприклад: Офіс-Порт-Офіс
}