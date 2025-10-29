package ru.kata.spring.boot_security.demo.configs;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.impl.UserServiceImpl;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserService userService;
    private final RoleService roleService;


    public DataInitializer(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;

    }

    @Override
    public void run(String... args) throws Exception {

        if (roleService.getRoleByName("ROLE_ADMIN") == null) {
            Role adminRole = new Role("ROLE_ADMIN");
            roleService.saveRole(adminRole);
        }

        if (roleService.getRoleByName("ROLE_USER") == null) {
            Role userRole = new Role("ROLE_USER");
            roleService.saveRole(userRole);
        }

        // Создаем админа, если его нет
        if (userService.getUserByUsername("admin") == null) {
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(roleService.getRoleByName("ROLE_ADMIN"));
            adminRoles.add(roleService.getRoleByName("ROLE_USER"));

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin"); // Пароль зашифруется в сервисе
            admin.setEmail("admin@mail.ru");
            admin.setRoles(adminRoles);

            userService.saveUser(admin);
        }

        // Создаем пользователя, если его нет
        if (userService.getUserByUsername("user") == null) {
            Set<Role> userRoles = new HashSet<>();
            userRoles.add(roleService.getRoleByName("ROLE_USER"));

            User user = new User();
            user.setUsername("user");
            user.setPassword("user"); // Пароль зашифруется в сервисе
            user.setEmail("user@mail.ru");
            user.setRoles(userRoles);

            userService.saveUser(user);
        }
    }
}