package com.ridgeway.ops.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardController implements ErrorController {

    @GetMapping("/error")
    public String handleError(HttpServletRequest request) {
        return "forward:/index.html";
    }
}
