package com.fuelaccounting.demoenternamespring.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String personName;
    private String carInfo;
    private String routeName;
    private LocalDate date;
    private Double distance;
}