package realest8.web.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import realest8.exception.DomainException;
import realest8.user.model.User;
import realest8.user.service.UserService;
import realest8.web.dto.LoginRequest;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(LoginRequest request, HttpSession session, Model model) {
        try {
            User user = userService.login(request);
            session.setAttribute("user", user);
            return "redirect:/dashboard";
        } catch (DomainException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("loginRequest", request);
            return "login";
        }
    }
}



