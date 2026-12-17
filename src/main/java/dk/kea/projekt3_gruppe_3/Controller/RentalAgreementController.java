package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Model.*;
import dk.kea.projekt3_gruppe_3.Repository.CarRepository;
import dk.kea.projekt3_gruppe_3.Repository.CustomerRepository;
import dk.kea.projekt3_gruppe_3.Service.RentalAgreementService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import dk.kea.projekt3_gruppe_3.Model.Role;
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

    // Ansvarlig Philip
    public RentalAgreementController(
            CarRepository carRepository,
            CustomerRepository customerRepository,
            RentalAgreementService rentalAgreementService) {
        this.carRepository = carRepository;
        this.customerRepository = customerRepository;
        this.rentalAgreementService = rentalAgreementService;
    }

    // Ansvarlig: Johan
    // Ansvarlig Philip
    @GetMapping("/rental-agreements/new")
    public String showCreateForm(Model model, HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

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

    // Ansvarlig: Johan
    // Ansvarlig Philip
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
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

        // Den indloggede medarbejder bliver gemt som created_by
        User employee = (User) session.getAttribute("loggedInUser");
        if (employee == null) {
            return "redirect:/";
        }

        Car car = carRepository.findById(vehicleNumber);
        Customer customer = customerRepository.findById(customerId);

        if (car == null || customer == null) {
            model.addAttribute("error", "Bil eller kunde findes ikke");
            return showCreateForm(model, session);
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
            return showCreateForm(model, session);
        }

        return "redirect:/data-registration?success";
    }

    // Ansvarlig Philip
    @PostMapping("/rental-agreements/return")
    public String returnCar(@RequestParam int agreementId, HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

        rentalAgreementService.toggleReturn(agreementId);

        return "redirect:/data-registration";
    }

    // Marcus
    @PostMapping("/rental-agreements/{id}/toggle-return")
    public String toggleReturn(@PathVariable int id, HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

        rentalAgreementService.toggleReturn(id);
        return "redirect:/rental-agreements/" + id + "/edit";
    }

    // Marcus
    @GetMapping("/show-rental-agreements")
    public String showAllAgreements(Model model, HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

        model.addAttribute("activeAgreements", rentalAgreementService.getActiveAgreements());
        model.addAttribute("upcomingAgreements", rentalAgreementService.getUpcomingAgreements());
        model.addAttribute("endedAgreements", rentalAgreementService.getEndedAgreements());
        return "show-rental-agreements";
    }

    // Marcus
    @GetMapping("/rental-agreements/{id}/edit")
    public String updateAgreement(@PathVariable int id, Model model, HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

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
                                  @RequestParam SubscriptionType subscriptionType,
                                  HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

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
    public String deleteAgreeement(@PathVariable int id, HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

        rentalAgreementService.deleteAgreement(id);

        return "redirect:/show-rental-agreements";
    }
}
