package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Service.DamageReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import dk.kea.projekt3_gruppe_3.Model.Car;
import org.springframework.web.bind.annotation.PathVariable;
import dk.kea.projekt3_gruppe_3.Model.Role;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/damage-reports")
public class DamageReportController {

    private final DamageReportService damageReportService;

    public DamageReportController(DamageReportService damageReportService) {
        this.damageReportService = damageReportService;
    }

    // henter biler gennem DamageReportService og sender dem til Thymeleaf
    @GetMapping("/returned-cars")
    public String showReturnedCars(Model model) {
        model.addAttribute("returnedCars", damageReportService.getReturnedCars());
        model.addAttribute("damagedCars", damageReportService.getDamagedCars());
        return "returned-cars";
    }

    //åbner skadesformularen for en bestemt bil
    @GetMapping("/review/{vehicleNumber}")
    public String showDamageReportForm(@PathVariable("vehicleNumber") int vehicleNumber, Model model) {
        Car car = damageReportService.findCar(vehicleNumber);

        if (car == null) {
            return "redirect:/damage-reports/returned-cars";
        }

        model.addAttribute("car", car);
        model.addAttribute("agreements", damageReportService.getAgreementsForCar(vehicleNumber));

        return "damageReportForm";
    }

    @GetMapping("/new")
    public String startDamageReport(Model model) {
        model.addAttribute("returnedCars", damageReportService.getReturnedCars());
        return "damageReportForm";

    }
    @PostMapping("/review/{vehicleNumber}")
    public String saveDamageReport(
            @PathVariable("vehicleNumber") int vehicleNumber,
            @RequestParam("agreementId") int agreementId,
            @RequestParam("description1") String description1,
            @RequestParam("price1") double price1,
            @RequestParam(value = "description2", defaultValue = "") String description2,
            @RequestParam(value = "price2", required = false) Double price2,
            HttpSession session,
            Model model) {

        if (session.getAttribute("role") != Role.DAMAGE_AND_REPAIR) {
            return "redirect:/";
        }

        try {
            damageReportService.registerDamageReport(
                    vehicleNumber, agreementId, description1, price1,
                    description2, price2);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return showDamageReportForm(vehicleNumber, model);
        }

        return "redirect:/damage-reports/returned-cars";
    }
}