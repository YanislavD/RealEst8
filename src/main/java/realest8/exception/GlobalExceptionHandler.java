package realest8.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import realest8.web.dto.LoginRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public String handleDomainException(DomainException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }
}