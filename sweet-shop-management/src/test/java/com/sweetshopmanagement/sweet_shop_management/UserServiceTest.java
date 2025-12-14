package com.sweetshopmanagement.sweet_shop_management;

import com.sweetshopmanagement.sweet_shop_management.model.User;
import com.sweetshopmanagement.sweet_shop_management.repository.UserRepository;
import com.sweetshopmanagement.sweet_shop_management.service.UserService;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;

public class UserServiceTest {
    
    @Test
    void registerUser_shouldCreateUser_whenValidData() {
        UserRepository repo = Mockito.mock(UserRepository.class);
        PasswordEncoder encoder = Mockito.mock(PasswordEncoder.class);
        UserService service = new UserService(repo, encoder);

        User user = new User("john@example.com", "encodedPassword", "USER");
        Mockito.when(encoder.encode("password123")).thenReturn("encodedPassword");
        Mockito.when(repo.save(Mockito.any(User.class))).thenReturn(user);

        User result = service.registerUser("john@example.com", "password123");

        Assertions.assertEquals("john@example.com", result.getEmail());
        Assertions.assertEquals("USER", result.getRole());
        Mockito.verify(encoder).encode("password123");
    }

    @Test
    void registerUser_shouldThrow_whenEmailExists() {
        UserRepository repo = Mockito.mock(UserRepository.class);
        PasswordEncoder encoder = Mockito.mock(PasswordEncoder.class);
        UserService service = new UserService(repo, encoder);

        User existingUser = new User("john@example.com", "password123", "USER");
        Mockito.when(repo.findByEmail("john@example.com")).thenReturn(Optional.of(existingUser));

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> service.registerUser("john@example.com", "password123"));
    }

    @Test
    void authenticateUser_shouldReturnUser_whenValidCredentials() {
        UserRepository repo = Mockito.mock(UserRepository.class);
        PasswordEncoder encoder = Mockito.mock(PasswordEncoder.class);
        UserService service = new UserService(repo, encoder);

        User user = new User("john@example.com", "encodedPassword", "USER");
        Mockito.when(repo.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        Mockito.when(encoder.matches("password123", "encodedPassword")).thenReturn(true);

        User result = service.authenticateUser("john@example.com", "password123");

        Assertions.assertEquals("john@example.com", result.getEmail());
    }

    @Test
    void authenticateUser_shouldThrow_whenInvalidCredentials() {
        UserRepository repo = Mockito.mock(UserRepository.class);
        PasswordEncoder encoder = Mockito.mock(PasswordEncoder.class);
        UserService service = new UserService(repo, encoder);

        User user = new User("john@example.com", "encodedPassword", "USER");
        Mockito.when(repo.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        Mockito.when(encoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> service.authenticateUser("john@example.com", "wrongPassword"));
    }
}