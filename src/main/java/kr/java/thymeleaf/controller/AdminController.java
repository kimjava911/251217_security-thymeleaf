package kr.java.thymeleaf.controller;

import kr.java.thymeleaf.model.entity.UserAccount;
import kr.java.thymeleaf.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping
    // import org.springframework.ui.Model;
    public String dashboard(Model model) {
        List<UserAccount> users = adminService.getAllUsers();
        model.addAttribute("users", users);
        return "admin/dashboard";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUserStatus(@PathVariable Long id, @RequestParam boolean enabled) {
        if (enabled) {
            adminService.disableUser(id);
        } else {
            adminService.enableUser(id);
        }
        return "redirect:/admin";
    }
}
