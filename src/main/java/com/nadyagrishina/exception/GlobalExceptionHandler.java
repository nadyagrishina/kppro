package com.nadyagrishina.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.*;
import java.util.*;

@ControllerAdvice(annotations = Controller.class)
public class GlobalExceptionHandler {
    private static final Set<String> SECTIONS = Set.of("products", "categories", "customers",
            "warehouses", "movements", "orders", "report");

    @ExceptionHandler({IllegalArgumentException.class, DataIntegrityViolationException.class,
            org.springframework.validation.BindException.class, DateTimeException.class})
    public String invalid(Exception error, jakarta.servlet.http.HttpServletRequest request,
                          RedirectAttributes redirect) {
        String[] path = request.getRequestURI().split("/", 3);
        String section = path.length > 1 ? path[1] : "";
        String message = error instanceof IllegalArgumentException ? error.getMessage()
                : "Zkontrolujte hodnoty a jedinečnost údajů.";
        redirect.addFlashAttribute("error", message);
        return "redirect:/" + (SECTIONS.contains(section) && !request.getMethod().equals("GET") ? section : "");
    }
}
