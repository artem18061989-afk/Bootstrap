package ru.kata.spring.boot_security.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    // Инжект через интерфейсы
    public AdminController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    // Главная страница админки
    @GetMapping
    public String adminDashboard(Model model, @AuthenticationPrincipal User user) {
        model.addAttribute("currentUser", user);
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("allRoles", roleService.getAllRoles());
        model.addAttribute("newUser", new User());
        return "admin-dashboard";
    }

    // Управление пользователями
    @GetMapping("/users")
    public String usersManagement(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin-users";
    }

    // Просмотр всех пользователей
    @GetMapping("/users/list")
    public String usersList(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "users-list";
    }

    // CREATE - Показать форму создания пользователя
    @GetMapping("/users/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("allRoles", roleService.getAllRoles());
        return "user-create-form";
    }

    // CREATE - Сохранить нового пользователя
    @PostMapping("/users/create")
    public String createUser(@ModelAttribute User user,
                             @RequestParam(value = "selectedRoles", required = false) List<Long> roleIds) {
        setUserRoles(user, roleIds);
        userService.saveUser(user);
        return "redirect:/admin/users";
    }

    // READ - Получить пользователя по ID
    @GetMapping("/users/{id}")
    public String getUserDetails(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", user);
        return "user-details";
    }

    // UPDATE - Показать форму редактирования
    @GetMapping("/users/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", user);
        model.addAttribute("allRoles", roleService.getAllRoles());
        return "user-edit-form";
    }

    // UPDATE - Обновить пользователя
    @PostMapping("/users/update/{id}")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute User user,
                             @RequestParam(value = "selectedRoles", required = false) List<Long> roleIds) {
        user.setId(id);
        setUserRoles(user, roleIds);
        userService.updateUser(user);
        return "redirect:/admin/users";
    }

    // DELETE - Удалить пользователя
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }

    // Управление ролями
    @GetMapping("/roles")
    public String rolesManagement(Model model) {
        model.addAttribute("roles", roleService.getAllRoles());
        return "admin-roles";
    }

    // Статистика
    @GetMapping("/stats")
    public String adminStats(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("totalUsers", users.size());
        model.addAttribute("users", users);
        return "admin-stats";
    }

    // Вспомогательный метод для установки ролей
    private void setUserRoles(User user, List<Long> roleIds) {
        if (roleIds != null && !roleIds.isEmpty()) {
            Set<Role> roles = new HashSet<>();
            for (Long roleId : roleIds) {
                Role role = roleService.getRoleById(roleId);
                if (role != null) {
                    roles.add(role);
                }
            }
            user.setRoles(roles);
        }
    }
}
