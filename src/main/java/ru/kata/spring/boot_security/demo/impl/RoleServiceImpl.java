package ru.kata.spring.boot_security.demo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.service.RoleService;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

public class RoleServiceImpl implements RoleService {
    @Autowired
    private RoleRepository roleRepository;


public void saveRole(Role role) {
    roleRepository.save(role);
}

public List<Role> getAllRoles() {
    return roleRepository.findAll();
}

public Role getRoleByName(String name) {
    return roleRepository.findByName(name);
}

// Добавленный метод для получения роли по ID
public Role getRoleById(Long id) {
    Optional<Role> role = roleRepository.findById(id);
    return role.orElse(null);
}
}


