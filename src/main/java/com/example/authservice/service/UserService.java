package com.example.authservice.service;

import com.example.authservice.model.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio encargado de manejar la lógica de usuarios.
 */
@Service
public class UserService {

    private final ObjectMapper mapper = new ObjectMapper();
    private final File file = Paths.get("usuarios.json").toFile();

    public synchronized List<User> loadUsers() {
        try {
            if (!file.exists()) {
                mapper.writeValue(file, new ArrayList<User>());
                return new ArrayList<>();
            }
            return mapper.readValue(file, new TypeReference<List<User>>() {});
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public synchronized void saveUsers(List<User> users) {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, users);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public synchronized boolean addUser(User newUser) {
        List<User> users = loadUsers();
        boolean exists = users.stream().anyMatch(u -> u.getUsuario().equalsIgnoreCase(newUser.getUsuario()));
        if (exists) return false;
        users.add(newUser);
        saveUsers(users);
        return true;
    }

    public synchronized boolean authenticate(String usuario, String password) {
        List<User> users = loadUsers();
        return users.stream().anyMatch(u -> u.getUsuario().equalsIgnoreCase(usuario)
                && u.getPassword().equals(password));
    }
}
