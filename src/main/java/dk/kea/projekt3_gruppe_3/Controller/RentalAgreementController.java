package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Model.*;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.CustomerRepository;
import dk.kea.projekt3_gruppe_3.Service.RentalAgreementService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class RentalAgreementController {

    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final RentalAgreementService rentalAgreementService;

    public RentalAgreementController(
            CarRepository carRepository,
            CustomerRepository customerRepository,
            RentalAgreementService rentalAgreementService) {

        this.carRepository = carRepository;
        this.customerRepository = customerRepository;
        this.rentalAgreementService = rentalAgreementService;
    }

    // Ansvarlig: Johan
    @GetMapping("/rental-agreements/new")
    public String showCreateForm(Model model) {

        model.addAttribute(
                "availableCars",
                carRepository.findByStatus(CarStatus.AVAILABLE)
        );

        model.addAttribute(
                "customers",
                customerRepository.findAllCustomers()
        );

        model.addAttribute(
                "subscriptionTypes",
                SubscriptionType.values()
        );

        return "rentalForm";
    }

    // Ansvarlig: Owen
    @PostMapping("/rental-agreements/update-statuses")
    public String updateStatuses(HttpSession session) {
        if (session.getAttribute("role") != Role.DATA_REGISTRATION && session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }
        rentalAgreementService.updateRentedCarStatuses();
        return "redirect:/data-registration?updated";
    }

    // Ansvarlig: Johan
    @PostMapping("/rental-agreements")
    public String createAgreement(
            @RequestParam int vehicleNumber,
            @RequestParam int customerId,
            @RequestParam String pickupLocation,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @RequestParam double monthlyPrice,
            @RequestParam SubscriptionType subscriptionType,
            HttpSession session,
            Model model) {

        // Den indloggede medarbejder bliver gemt som created_by
        User employee = (User) session.getAttribute("loggedInUser");
        if (employee == null) {
            return "redirect:/";
        }

        Car car = carRepository.findById(vehicleNumber);
        Customer customer = customerRepository.findById(customerId);

        if (car == null || customer == null) {
            model.addAttribute("error", "Bil eller kunde findes ikke");
            return showCreateForm(model);
        }

        RentalAgreement agreement = new RentalAgreement(
                0,
                car,
                customer,
                pickupLocation,
                startDate,
                endDate,
                monthlyPrice,
                subscriptionType,
                employee
        );

        try {
            rentalAgreementService.createRentalAgreement(agreement);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return showCreateForm(model);
        }

        return "redirect:/data-registration?success";
    }

    @PostMapping("/rental-agreements/return")
    public String returnCar(@RequestParam int agreementId) {

        rentalAgreementService.toggleReturn(agreementId);

        return "redirect:/data-registration";
    }
    // Marcus
    @PostMapping("/rental-agreements/{id}/toggle-return")
    public String toggleReturn(@PathVariable int id) {
        rentalAgreementService.toggleReturn(id);
        return "redirect:/rental-agreements/" + id + "/edit";
    }

    // Marcus
    @GetMapping("/show-rental-agreements")
    public String showAllAgreements(Model model) {
        model.addAttribute("activeAgreements", rentalAgreementService.getActiveAgreements());
        model.addAttribute("endedAgreements", rentalAgreementService.getEndedAgreements());
        return "show-rental-agreements";
    }

    // Marcus
    @GetMapping("/rental-agreements/{id}/edit")
    public String updateAgreement(@PathVariable int id, Model model) {
        model.addAttribute("agreement", rentalAgreementService.getAgreementById(id));
        model.addAttribute("subscriptionTypes", SubscriptionType.values());
        return "edit-agreement";
    }

    // Marcus
    @PostMapping("/rental-agreements/{id}/edit")
    public String updateAgreement(@PathVariable int id,
                                  @RequestParam String pickupLocation,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                  @RequestParam double monthlyPrice,
                                  @RequestParam SubscriptionType subscriptionType) {

        RentalAgreement agreement = rentalAgreementService.getAgreementById(id);
        agreement.setPickupLocation(pickupLocation);
        agreement.setStartDate(startDate);
        agreement.setEndDate(endDate);
        agreement.setMonthlyPrice(monthlyPrice);
        agreement.setSubscriptionType(subscriptionType);
        rentalAgreementService.updateAgreement(agreement);
        return "redirect:/show-rental-agreements";
    }

    // Marcus
    @PostMapping("/rental-agreements/{id}/delete")
    public String deleteAgreeement(@PathVariable int id) {
        rentalAgreementService.deleteAgreement(id);

        return "redirect:/show-rental-agreements";
    }
}