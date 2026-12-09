package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Model.Role;
import dk.kea.projekt3_gruppe_3.Service.DashboardService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Map;

// Ansvarlig: Owen
@Controller
@RequestMapping("/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dataregistration")
    public String showDataRegistration() {
        return "dataEmployee";
    }

    @GetMapping("/business-developer")
    public String showDashboard(
            Model model,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpSession session) {

        // Ansvarlig Philip
        if (session.getAttribute("role") != Role.BUSINESS_DEVELOPER && session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        Map<CarStatus, Integer> carCountByStatus = dashboardService.countCarsByStatus();
        model.addAttribute("carCountByStatus", carCountByStatus);

        int totalCars = dashboardService.countTotalCars();
        model.addAttribute("totalCars", totalCars);

        int rentedCars = dashboardService.countRentedCars();
        model.addAttribute("rentedCars", rentedCars);

        double monthlyRevenue = dashboardService.sumMonthlyPriceOfRentedCars();
        model.addAttribute("monthlyRevenue", monthlyRevenue);

        // Hvis der ikke er valgt en dato, så brug dags dato
        if (date == null) {
            date = LocalDate.now();
        }

        // Tæl de forventede tilbageleveringer på datoen, og læg tallet i modellen
        int expectedReturns = dashboardService.countExpectedReturns(date);
        model.addAttribute("expectedReturns", expectedReturns);

        // Læg den valgte dato i modellen, så datovælgeren kan vise den
        model.addAttribute("selectedDate", date);

        return "businessEmployee";
    }
}
