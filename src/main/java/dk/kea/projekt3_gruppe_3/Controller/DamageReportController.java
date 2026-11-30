package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Service.DamageReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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
}