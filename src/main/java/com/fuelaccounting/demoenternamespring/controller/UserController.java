package com.fuelaccounting.demoenternamespring.controller;

import com.fuelaccounting.demoenternamespring.Repository.*;
import com.fuelaccounting.demoenternamespring.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
public class UserController {

    @Autowired private PersonRepository personRepository;
    @Autowired private CarRepository carRepository;
    @Autowired private RouteRepository routeRepository;
    @Autowired private TripRepository tripRepository;

    // 1. ГОЛОВНА СТОРІНКА
    @GetMapping("/")
    public String showForm(Model model) {
        prepareModel(model);
        return "index";
    }

    // 2. ВИБІР ДАНИХ (SYNC)
    @GetMapping("/select-work/{pId}/{cId}/{rId}")
    public String selectWork(@PathVariable Long pId, @PathVariable Long cId, @PathVariable Long rId, Model model) {
        prepareModel(model);
        if (pId > 0) model.addAttribute("selectedPerson", personRepository.findById(pId).orElse(null));
        if (cId > 0) model.addAttribute("selectedCar", carRepository.findById(cId).orElse(null));
        if (rId > 0) model.addAttribute("selectedRoute", routeRepository.findById(rId).orElse(null));
        return "index";
    }

    // 3. ДОДАВАННЯ НОВИХ (Швидкі форми)
    @PostMapping("/greet")
    public String addPerson(@ModelAttribute Person person) {
        personRepository.save(person);
        return "redirect:/";
    }

    @PostMapping("/add-car")
    public String addCar(@ModelAttribute Car car) {
        if (car.getTotalMileage() == null) car.setTotalMileage(0.0);
        carRepository.save(car);
        return "redirect:/";
    }

    @PostMapping("/add-route")
    public String addRoute(@ModelAttribute Route route) {
        routeRepository.save(route);
        return "redirect:/";
    }

    // --- 4. МИТТЄВЕ ОНОВЛЕННЯ ДАНИХ (БЕЗ ПЕРЕЗАВАНТАЖЕННЯ СТОРІНКИ) ---

    @PostMapping("/update-route")
    @ResponseBody // Повертає статус "ОК" замість перезавантаження всієї сторінки
    public String updateRoute(@ModelAttribute Route route) {
        routeRepository.save(route);
        return "success";
    }

    @PostMapping("/update-person")
    @ResponseBody
    public String updatePerson(@ModelAttribute Person person) {
        personRepository.save(person);
        return "success";
    }

    @PostMapping("/update-car")
    @ResponseBody
    public String updateCar(@ModelAttribute Car car) {
        Car existingCar = carRepository.findById(car.getId()).orElse(null);
        if (existingCar != null) {
            existingCar.setBrand(car.getBrand());
            existingCar.setPlateNumber(car.getPlateNumber());
            // Пробіг не чіпаємо, щоб не скинути його до 0 при редагуванні назви
            carRepository.save(existingCar);
        }
        return "success";
    }

    // --- 5. ВИДАЛЕННЯ (Тут редірект залишаємо, щоб список оновився) ---

    @GetMapping("/delete-route/{id}")
    public String deleteRoute(@PathVariable Long id) {
        routeRepository.deleteById(id);
        return "redirect:/?settings=true";
    }

    @GetMapping("/delete-car/{id}")
    public String deleteCar(@PathVariable Long id) {
        carRepository.deleteById(id);
        return "redirect:/?settings=true";
    }

    @GetMapping("/delete-person/{id}")
    public String deletePerson(@PathVariable Long id) {
        personRepository.deleteById(id);
        return "redirect:/?settings=true";
    }

    // 6. ФІКСАЦІЯ ПОЇЗДКИ
    @PostMapping("/update-mileage")
    public String updateMileage(@RequestParam Long carId, @RequestParam Double newOdometer,
                                @RequestParam(required = false) Long pId, @RequestParam(required = false) Long rId) {
        Car car = carRepository.findById(carId).orElse(null);
        if (car != null && newOdometer != null) {
            double oldOdo = (car.getTotalMileage() != null) ? car.getTotalMileage() : 0.0;
            if (newOdometer >= oldOdo) {
                Trip trip = new Trip();
                Person p = (pId != null && pId > 0) ? personRepository.findById(pId).orElse(null) : null;
                Route r = (rId != null && rId > 0) ? routeRepository.findById(rId).orElse(null) : null;

                trip.setPersonName(p != null ? p.getFullName() : "---");
                trip.setCarInfo(car.getBrand() + " [" + car.getPlateNumber() + "]");
                trip.setRouteName(r != null ? r.getName() : "---");
                trip.setDate(LocalDate.now());
                trip.setDistance(newOdometer - oldOdo);

                tripRepository.save(trip);
                car.setTotalMileage(newOdometer);
                carRepository.save(car);
            }
        }
        return "redirect:/";
    }

    private void prepareModel(Model model) {
        model.addAttribute("person", new Person());
        model.addAttribute("car", new Car());
        model.addAttribute("route", new Route());
        model.addAttribute("allPeople", personRepository.findAll());
        model.addAttribute("allCars", carRepository.findAll());
        model.addAttribute("allRoutes", routeRepository.findAll());
        model.addAttribute("trips", tripRepository.findAllByOrderByIdDesc());
        model.addAttribute("currentDate", LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
    }
}