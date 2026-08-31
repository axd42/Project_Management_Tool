package iscod.project_management_tool.service;

import iscod.project_management_tool.dto.request.CreateUserRequest;
import iscod.project_management_tool.dto.request.LoginRequest;
import iscod.project_management_tool.dto.response.UserResponse;
import iscod.project_management_tool.exception.ResourceNotFoundException;
import iscod.project_management_tool.model.AppUser;
import iscod.project_management_tool.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private AppUser mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new AppUser("alice", "alice@test.com", "hashedpassword");
        mockUser.setId(1L);
    }

    @Test
    void register_shouldCreateUser_whenEmailNotUsed() {
        when(userRepository.existsByEmail("alice@test.com")).thenReturn(false);
        when(userRepository.save(any(AppUser.class))).thenReturn(mockUser);

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("alice");
        request.setEmail("alice@test.com");
        request.setPassword("password123");

        UserResponse response = userService.register(request);

        assertNotNull(response);
        assertEquals("alice", response.getUsername());
        assertEquals("alice@test.com", response.getEmail());
        verify(userRepository).save(any(AppUser.class));
    }

    @Test
    void register_shouldThrow_whenEmailAlreadyUsed() {
        when(userRepository.existsByEmail("alice@test.com")).thenReturn(true);

        CreateUserRequest request = new CreateUserRequest();
        request.setEmail("alice@test.com");
        request.setPassword("password123");
        request.setUsername("alice");

        assertThrows(IllegalArgumentException.class, () -> userService.register(request));
        verify(userRepository, never()).save(any());
    }
    

    @Test
    void login_shouldReturnUser_whenCredentialsCorrect() {
        // !! hash sha256 de "password123"
        String hash = "ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f";
        mockUser.setPasswordHash(hash);
        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(mockUser));

        LoginRequest request = new LoginRequest();
        request.setEmail("alice@test.com");
        request.setPassword("password123");

        UserResponse response = userService.login(request);

        assertNotNull(response);
        assertEquals("alice", response.getUsername());
    }

    @Test
    void login_shouldThrow_whenUserNotFound() {
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@test.com");
        request.setPassword("password123");

        assertThrows(ResourceNotFoundException.class, () -> userService.login(request));
    }

    @Test
    void login_shouldThrow_whenPasswordIncorrect() {
        mockUser.setPasswordHash("wronghash");
        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(mockUser));

        LoginRequest request = new LoginRequest();
        request.setEmail("alice@test.com");
        request.setPassword("password123");

        assertThrows(IllegalArgumentException.class, () -> userService.login(request));
    }

    @Test
    void getUserById_shouldReturnUser_whenExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));

        UserResponse response = userService.getUserById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    void getUserById_shouldThrow_whenNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(99L));
    }
}
