package com.example.authservice.controller;

import com.example.authservice.model.User;
import com.example.authservice.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador REST con endpoints de registro y login.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    /**
     * Endpoint para registrar usuarios.
     */

     @PostMapping("/registro")
    
    public ResponseEntity<Map<String, String>> register(@RequestBody User user) {
        Map<String, String> response = new HashMap<>();

        // 👇 Línea de depuración para ver los datos recibidos desde Postman
    System.out.println("Recibido: " + user.getUsuario() + " / " + user.getPassword());

        if (user.getUsuario() == null || user.getPassword() == null) {
            response.put("mensaje", "Faltan datos");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        boolean added = service.addUser(user);
        if (!added) {
            response.put("mensaje", "El usuario ya existe");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        response.put("mensaje", "Usuario registrado correctamente");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Endpoint para autenticar usuarios.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody User user) {
        Map<String, String> response = new HashMap<>();

        if (service.authenticate(user.getUsuario(), user.getPassword())) {
            response.put("mensaje", "Autenticación satisfactoria");
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            response.put("mensaje", "Error en la autenticación");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }
    }
}
