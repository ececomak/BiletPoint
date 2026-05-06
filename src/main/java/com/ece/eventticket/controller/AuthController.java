package com.ece.eventticket.controller;

import com.ece.eventticket.entity.User;
import com.ece.eventticket.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {
        if (userService.usernameExists(user.getUsername())) {
            model.addAttribute("error", "Bu kullanıcı adı zaten kullanılıyor.");
            model.addAttribute("user", user);
            return "register";
        }

        userService.registerUser(user);
        return "redirect:/login?registered";
    }
}