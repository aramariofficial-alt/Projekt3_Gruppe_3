package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Model.Role;
import dk.kea.projekt3_gruppe_3.Model.User;
import dk.kea.projekt3_gruppe_3.Repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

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
                          @RequestParam String password,
                          HttpSession session) {

        session.removeAttribute("role");
        session.removeAttribute("loggedInUser");
        User user = userRepository.findByUsernameAndPassword(username, password);

        if (user == null) {
            return "redirect:/?error";
        }

        Role role = user.getRole();
        session.setAttribute("role", role);
        session.setAttribute("loggedInUser", user);

        if (role == Role.DATA_REGISTRATION) {
            return "redirect:/data-registration";
        }

        if (role == Role.DAMAGE_AND_REPAIR) {
            return "redirect:/damage-and-repair";
        }

        if (role == Role.BUSINESS_DEVELOPER) {
            return "redirect:/business-developer";
        }

        if (role == Role.DEMO) {
            return "redirect:/demo";
        }

        return "redirect:/";
    }

    @GetMapping("/data-registration")
    public String dataRegistration(
            @RequestParam(required = false) String success,
            @RequestParam(required = false) String updated,
            Model model,
            HttpSession session) {

        if (session.getAttribute("role") != Role.DATA_REGISTRATION  && session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        if (success != null) {
            model.addAttribute("success", true);
        }

        if (updated != null) {
            model.addAttribute("updated", true);
        }
        return "dataEmployee";
    }

    @GetMapping("/damage-and-repair")
    public String damageAndRepair(HttpSession session) {

        if (session.getAttribute("role") != Role.DAMAGE_AND_REPAIR  && session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        return "damageEmployee";
    }

    @GetMapping("/business-developer")
    public String businessDeveloper() {
        return "redirect:/dashboard/business-developer";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/demo")
    public String demo(HttpSession session) {

        if (session.getAttribute("role") != Role.DEMO) {
            return "redirect:/";
        }

        return "demologin";
    }

}