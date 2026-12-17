package dk.kea.projekt3_gruppe_3.Controller;

import dk.kea.projekt3_gruppe_3.Model.Customer;
import dk.kea.projekt3_gruppe_3.Repository.CustomerRepository;
import dk.kea.projekt3_gruppe_3.Model.Role;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Ansvarlig: Johan
@Controller
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping("/customers/new")
    public String showCustomerForm(HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

        return "customerForm";
    }

    @PostMapping("/customers")
    public String createCustomer(@RequestParam("firstName") String firstName,
                                 @RequestParam("lastName") String lastName,
                                 @RequestParam("email") String email,
                                 @RequestParam("phone") String phone,
                                 @RequestParam("address") String address,
                                 RedirectAttributes redirectAttributes,
                                 HttpSession session) {
        Object role = session.getAttribute("role");
        if (role != Role.DATA_REGISTRATION && role != Role.DEMO) {
            return "redirect:/";
        }

        Customer customer = new Customer(0, firstName, lastName, email, phone, address);
        customerRepository.saveCustomer(customer);

        redirectAttributes.addFlashAttribute("successCustomer", "Kunden er oprettet.");
        return "redirect:/data-registration";
    }
}
