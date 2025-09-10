package realest8.web.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import realest8.property.model.Property;
import realest8.property.model.Type;
import realest8.property.service.PropertyService;
import realest8.user.model.User;
import realest8.user.service.UserService;
import realest8.web.dto.CreatePropertyRequest;
import realest8.web.dto.UpdatePropertyRequest;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
public class PropertyController {

    private final PropertyService propertyService;
    private final UserService userService;

    public PropertyController(PropertyService propertyService, UserService userService) {
        this.propertyService = propertyService;
        this.userService = userService;
    }

    @GetMapping("/sell")
    public String showAddPropertyForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("createPropertyRequest", new CreatePropertyRequest());
        model.addAttribute("types", Type.values());
        return "add-property";
    }

    @PostMapping("/sell")
    public String addProperty(@Valid @ModelAttribute("createPropertyRequest") CreatePropertyRequest request,
                              BindingResult bindingResult,
                              HttpSession session,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("types", Type.values());
            return "add-property";
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        propertyService.createProperty(request, user.getId());
        return "redirect:/dashboard";
    }

    @GetMapping("/buy")
    public String showAllPropertiesToBuy(Model model, HttpSession session,
                                         @RequestParam(value = "budgetMax", required = false) BigDecimal budgetMax) {
        User currentUser = (User) session.getAttribute("user");
        List<Property> properties = propertyService.filterActiveForBuy(currentUser, budgetMax);
        model.addAttribute("properties", properties);
        model.addAttribute("budgetMax", budgetMax);
        return "buy";
    }

    @GetMapping("/property/{id}")
    public String showPropertyDetails(@PathVariable UUID id, Model model) {
        Property property = propertyService.getPropertyById(id);
        if (property == null) {
            return "redirect:/buy";
        }
        model.addAttribute("property", property);
        return "property-details";
    }

    @GetMapping("/property/{id}/edit")
    public String editPropertyForm(@PathVariable UUID id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        Property property = propertyService.getPropertyByIdAny(id);
        if (property == null || !property.getSeller().getId().equals(user.getId())) {
            return "redirect:/dashboard";
        }
        UpdatePropertyRequest update = new UpdatePropertyRequest();
        update.setTitle(property.getTitle());
        update.setDescription(property.getDescription());
        update.setPrice(property.getPrice());
        update.setLocation(property.getLocation());
        update.setSize(property.getSize());
        update.setRooms(property.getRooms());
        update.setYearBuild(property.getYearBuild());
        update.setType(property.getType());

        model.addAttribute("updatePropertyRequest", update);
        model.addAttribute("types", Type.values());
        model.addAttribute("propertyId", id);
        return "edit-property";
    }

    @PostMapping("/property/{id}/edit")
    public String updateProperty(@PathVariable UUID id,
                                 @ModelAttribute("updatePropertyRequest") UpdatePropertyRequest request,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        propertyService.updateProperty(id, request, user.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Имотът е актуализиран успешно.");
        return "redirect:/dashboard";
    }
}

