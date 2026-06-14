package dentist.dentalhub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    // Add this to match your login.html template file!
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}