package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Model.Car;
import dk.kea.projekt3_gruppe_3.Model.CarStatus;
import dk.kea.projekt3_gruppe_3.Model.Role;
import dk.kea.projekt3_gruppe_3.Service.CarService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cars")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    // Ansvarlig: Owen
    @GetMapping("/new")
    public String showCreateCarForm(HttpSession httpSession) {
        // Ansvarlig Philip
        if (httpSession.getAttribute("role") != Role.DATA_REGISTRATION && httpSession.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }
        return "carForm";
    }

    // Marcus
    @GetMapping
    public String showAllCars(Model model, @RequestParam(required = false) String status,
                              @RequestParam(required = false) String sort,
                              HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

        model.addAttribute("cars", carService.getFilteredCars(status, sort));
        model.addAttribute("statuses", CarStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedSort", sort);
        return "show-cars";
    }

    // Marcus
    @PostMapping("/{id}/delete")
    public String deleteCar(@PathVariable int id, HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

        carService.deleteCar(id);
        return "redirect:/cars";
    }

    // Ansvarlig: Owen
    // Opretter en ny bil ud fra formularen
    @PostMapping
    public String createCar(@RequestParam("chassisNumber") String chassisNumber,
                            @RequestParam("brand") String brand,
                            @RequestParam("model") String model,
                            @RequestParam("color") String color,
                            HttpSession httpSession,
                            Model modelAttributes,
                            RedirectAttributes redirectAttributes) {
        // Ansvarlig Philip
        if (httpSession.getAttribute("role") != Role.DATA_REGISTRATION && httpSession.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        // Vognnummer 0: databasen laver det rigtige (AUTO_INCREMENT)
        Car car = new Car(0, chassisNumber, brand, model, color, CarStatus.AVAILABLE);

        try {
            carService.createCar(car);
        } catch (IllegalArgumentException e) {
            modelAttributes.addAttribute("error", e.getMessage());
            return "carForm";
        }
        redirectAttributes.addFlashAttribute("successCar", "Bilen er oprettet.");
        return "redirect:/data-registration";
    }
}
