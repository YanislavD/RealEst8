package realest8.web.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import realest8.exception.DomainException;
import realest8.property.model.Property;
import realest8.property.service.PropertyService;
import realest8.user.model.Country;
import realest8.user.model.Gender;
import realest8.user.model.User;
import realest8.user.repository.UserRepository;
import realest8.user.service.UserService;
import realest8.web.dto.ProfileEdit;
import realest8.web.dto.RegisterRequest;

import java.util.List;
import java.util.UUID;

@Controller
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PropertyService propertyService;




    public UserController(UserService userService, UserRepository userRepository, PropertyService propertyService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.propertyService = propertyService;
    }

    @GetMapping("/")
    public String indexPage(Model model) {
        List<Property> featured = propertyService.getFeaturedActiveProperties(3);
        model.addAttribute("featured", featured);
        long totalActive = propertyService.countActiveProperties();
        long totalUsers = userRepository.count();
        model.addAttribute("statsActive", totalActive);
        model.addAttribute("statsUsers", totalUsers);
        return "index";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        model.addAttribute("countries", Country.values());
        model.addAttribute("genders", Gender.values());
        return "register";
    }


    @GetMapping("/dashboard")
    public String showDashboard(Model model, HttpSession session) {
        User sessionUser = (User) session.getAttribute("user");
        model.addAttribute("user", sessionUser);
        model.addAttribute("gender", sessionUser.getGender());



        User user = userRepository.findById(sessionUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Property> allProperties = propertyService.getAllActivePropertiesExceptCurrentUser(user);

        model.addAttribute("user", user);
        model.addAttribute("gender", user.getGender());
        model.addAttribute("properties", allProperties);

        return "dashboard";
    }


    @PostMapping("/register")
    public String registerUser(@ModelAttribute("registerRequest") RegisterRequest registerRequest, Model model) {
        try {
            userService.register(registerRequest);
            return "redirect:/login";
        } catch (DomainException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("countries", Country.values());
            model.addAttribute("genders", Gender.values());
            return "register";
        } catch (Exception e) {
            model.addAttribute("error", "Unexpected error: " + e.getMessage());
            model.addAttribute("countries", Country.values());
            model.addAttribute("genders", Gender.values());
            return "register";
        }
    }






}



