package dk.kea.projekt3_gruppe_3.Controller;


import dk.kea.projekt3_gruppe_3.Model.*;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.CustomerRepository;
import dk.kea.projekt3_gruppe_3.Service.RentalAgreementService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;


@Controller

public class RentalAgreementController {
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;

    private final RentalAgreementService rentalAgreementService;

    public RentalAgreementController(CarRepository carRepository, CustomerRepository customerRepository, RentalAgreementService rentalAgreementService) {
        this.carRepository = carRepository;
        this.customerRepository = customerRepository;
        this.rentalAgreementService = rentalAgreementService;
    }

@GetMapping("/rental-agreements/new")
public String showCreateForm(Model model) {
    model.addAttribute("availableCars", carRepository.findByStatus(CarStatus.AVAILABLE));
    model.addAttribute("customers", customerRepository.findAllCustomers());
    model.addAttribute("subscriptionTypes", SubscriptionType.values());

    return "rentalForm";
}


    @PostMapping("/rental-agreements")
    public String createAgreement(
            @RequestParam("vehicleNumber") int vehicleNumber,
            @RequestParam("customerId") int customerId,
            @RequestParam("pickupLocation") String pickupLocation,
            @RequestParam("startDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam("monthlyPrice") double monthlyPrice,
            @RequestParam("subscriptionType") SubscriptionType subscriptionType,
            Model model) {

        Car car = carRepository.findById(vehicleNumber);
        Customer customer = customerRepository.findById(customerId);

        if (car == null || customer == null) {
            model.addAttribute("error", "Den valgte bil, kunde eller medarbejder findes ikke.");
            return showCreateForm(model);
        }

        RentalAgreement agreement = new RentalAgreement(
                0, car, customer, pickupLocation, startDate, endDate,
                monthlyPrice, subscriptionType);

        try {
            rentalAgreementService.createRentalAgreement(agreement);
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return showCreateForm(model);
        }

        return "redirect:/data-registration";
    }
}
