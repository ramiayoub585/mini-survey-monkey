package org.minisurveymonkey;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Controller
public class LoginController {

    static final String SESSION_KEY = "surveyorLoggedIn";

    private final String surveyorPassword;

    public LoginController(@Value("${surveyor.password:}") String surveyorPassword) {
        this.surveyorPassword = surveyorPassword;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam(defaultValue = "") String password, HttpSession session, Model model) {
        if (surveyorPassword.isEmpty() || !MessageDigest.isEqual(
                password.getBytes(StandardCharsets.UTF_8), surveyorPassword.getBytes(StandardCharsets.UTF_8))) {
            model.addAttribute("error", "Wrong password. Please try again.");
            return "login";
        }
        session.setAttribute(SESSION_KEY, true);
        return "redirect:/surveyor";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
