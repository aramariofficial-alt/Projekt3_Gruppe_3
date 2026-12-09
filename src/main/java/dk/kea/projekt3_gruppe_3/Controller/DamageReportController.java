package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Service.DamageReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import dk.kea.projekt3_gruppe_3.Model.Car;
import org.springframework.web.bind.annotation.PathVariable;
import dk.kea.projekt3_gruppe_3.Model.Role;
import dk.kea.projekt3_gruppe_3.Model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller

// Samler ruterne til skadesrapporter.
@RequestMapping("/damage-reports")
public class DamageReportController {

    private final DamageReportService damageReportService;

    // Ansvarlig: Nico
    // Modtager servicen til skadesrapporter.
    public DamageReportController(DamageReportService damageReportService) {
        this.damageReportService = damageReportService;
    }

    // Ansvarlig Nico:
    // Viser returnerede og skadede biler.
    @GetMapping("/returned-cars")
    public String showReturnedCars(HttpSession session, Model model) {

        // Ansvarlig Philip
        if (session.getAttribute("role") != Role.DAMAGE_AND_REPAIR && session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        model.addAttribute("returnedCars", damageReportService.getReturnedCars());
        model.addAttribute("damagedCars", damageReportService.getDamagedCars());

        return "returned-cars";
    }

    // Ansvarlig: Owen
    // Markerer en skadet bil som udbedret (DAMAGED -> READY_FOR_TRANSPORT).
    @PostMapping("/repair/{vehicleNumber}")
    public String markAsRepaired(@PathVariable int vehicleNumber, HttpSession session) {

        if (session.getAttribute("role") != Role.DAMAGE_AND_REPAIR && session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        damageReportService.markAsRepaired(vehicleNumber);

        return "redirect:/damage-reports/returned-cars";
    }

    // Søger efter bilens skadesrapporter.
    // Ansvarlig: Johan
    @GetMapping("/search")
    public String searchDamageReports(
            @RequestParam(value = "vehicleNumber", required = false) Integer vehicleNumber,
            HttpSession session,
            Model model) {

        // Ansvarlig Philip
        if (session.getAttribute("role") != Role.DAMAGE_AND_REPAIR && session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        if (vehicleNumber == null) {
            return "damageReportSearch";
        }

        model.addAttribute("vehicleNumber", vehicleNumber);
        Car car = damageReportService.findCar(vehicleNumber);

        if (car == null) {
            model.addAttribute("error", "Der blev ikke fundet en bil med det vognnummer.");
            return "damageReportSearch";
        }

        model.addAttribute("car", car);
        model.addAttribute("reports", damageReportService.getReportsForCar(vehicleNumber));

        return "damageReportSearch";
    }

    // Åbner skadesformularen for den valgte bil.
    // Ansvarlig: Johan
    // Ansvarlig: Nico
    @GetMapping("/review/{vehicleNumber}")
    public String showDamageReportForm(
            @PathVariable int vehicleNumber,
            HttpSession session,
            Model model) {

        // Ansvarlig Philip
        if (session.getAttribute("role") != Role.DAMAGE_AND_REPAIR && session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        Car car = damageReportService.findCar(vehicleNumber);

        if (car == null) {
            return "redirect:/damage-reports/returned-cars";
        }

        if (!model.containsAttribute("damageRowCount")) {
            model.addAttribute("damageRowCount", 2);
        }

        model.addAttribute("car", car);
        model.addAttribute("agreements", damageReportService.getAgreementsForCar(vehicleNumber));

        return "damageReportForm";
    }

    // Tilføjer en formularrække eller gemmer rapporten.
    // Ansvarlig: Johan
    @PostMapping("/review/{vehicleNumber}")
    public String saveDamageReport(
            @PathVariable int vehicleNumber,
            @RequestParam(value = "agreementId", required = false) Integer agreementId,
            @RequestParam MultiValueMap<String, String> fields,
            HttpSession session,
            Model model) {

        User employee = (User) session.getAttribute("loggedInUser");
        // Ansvarlig Philip
        if (employee == null || employee.getRole() != Role.DAMAGE_AND_REPAIR && session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        if (fields.containsKey("addDamage")) {
            keepDamageFields(model, agreementId, fields, 1);
            return showDamageReportForm(vehicleNumber, session, model);
        }

        try {
            if (agreementId == null) {
                throw new IllegalArgumentException("Vælg en lejeaftale for denne bil.");
            }
            List<String> descriptions = fields.get("description");
            List<String> prices = fields.get("price");
            damageReportService.registerDamageReport(vehicleNumber, agreementId, descriptions, prices, employee);
        } catch (IllegalArgumentException e) {
            keepDamageFields(model, agreementId, fields, 0);
            model.addAttribute("error", e.getMessage());
            return showDamageReportForm(vehicleNumber, session, model);
        }

        return "redirect:/damage-reports/returned-cars";
    }

    // Bevarer indtastningerne, når formularen vises igen.
    // Ansvarlig: Johan
    private void keepDamageFields(Model model, Integer agreementId,
                                  MultiValueMap<String, String> fields, int extraRows) {

        List<String> descriptions = fields.getOrDefault("description", List.of());
        List<String> prices = fields.getOrDefault("price", List.of());

        model.addAttribute("selectedAgreementId", agreementId);
        model.addAttribute("descriptions", descriptions);
        model.addAttribute("prices", prices);
        model.addAttribute("damageRowCount",
                Math.max(2, Math.max(descriptions.size(), prices.size())) + extraRows);
    }

}