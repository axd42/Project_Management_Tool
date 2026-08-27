package iscod.project_management_tool.service;

import iscod.project_management_tool.dto.request.CreateUserRequest;
import iscod.project_management_tool.dto.request.LoginRequest;
import iscod.project_management_tool.dto.response.UserResponse;
import iscod.project_management_tool.exception.ResourceNotFoundException;
import iscod.project_management_tool.model.AppUser;
import iscod.project_management_tool.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Inscription : verifie que l'email n'existe pas, hash le mot de passe, sauvegarde
    public UserResponse register(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email deja utilise : " + request.getEmail());
        }

        AppUser user = new AppUser();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(hashPassword(request.getPassword()));

        AppUser saved = userRepository.save(user);
        return toResponse(saved);
    }

    // Connexion : verifie email + mot de passe
    public UserResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Aucun compte avec cet email"));

        if (!user.getPasswordHash().equals(hashPassword(request.getPassword()))) {
            throw new IllegalArgumentException("Mot de passe incorrect");
        }

        return toResponse(user);
    }

    // Recuperer un user par id
    public UserResponse getUserById(Long id) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouve : " + id));
        return toResponse(user);
    }

    // Hash SHA-256 simple (pas de Spring Security requis dans ce projet)
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erreur de hachage", e);
        }
    }

    // Convertir entite en DTO (sans passwordHash)
    private UserResponse toResponse(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
