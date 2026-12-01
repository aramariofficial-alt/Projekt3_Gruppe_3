package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Model.Role;
import dk.kea.projekt3_gruppe_3.Model.User;
import dk.kea.projekt3_gruppe_3.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String getRole(@RequestParam String username,
                        @RequestParam String password) {

        Role role = userRepository.getUserRole(username, password);

        if (role == null) {
            return "redirect:/?error";
        }

        if (role == Role.DATA_REGISTRATION) {
            return "data-registration";
        }

        if (role == Role.DAMAGE_AND_REPAIR) {
            return "damage-and-repair";
        }

        if (role == Role.BUSINESS_DEVELOPER) {
            return "business-developer";
        }

        return "redirect:/";
    }

    @GetMapping("/data-registration")
    public String dataRegistration() {
        return "data-registration";
    }

    @GetMapping("/damage-and-repair")
    public String damageAndRepair() {
        return "damage-and-repair";
    }

    @GetMapping("/business-developer")
    public String businessDeveloper() {
        return "business-developer";
    }
}