package realest8.user.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import realest8.exception.DomainException;
import realest8.user.model.Role;
import realest8.user.model.User;
import realest8.user.repository.UserRepository;
import realest8.web.dto.LoginRequest;
import realest8.web.dto.ProfileEdit;
import realest8.web.dto.RegisterRequest;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User findById(UUID userId) {
        return userRepository.findById(userId).orElse(null);
    }

    @Transactional
    public User register(RegisterRequest registerRequest) {

        Optional<User> optionalUsername = userRepository.findByUsername(registerRequest.getUsername());

        if (optionalUsername.isPresent()) {
            throw new DomainException("Username [%s] already exists".formatted(registerRequest.getUsername()));
        }

        User user = initializeUser(registerRequest);
        if (user.getUsername().length() < 6) {
            throw new DomainException("Username must be at least 6 characters");
        }

        if (registerRequest.getPassword().length() < 6) {
            throw new DomainException("Password must be at least 6 characters");
        }
        userRepository.save(user);
        return  user;
    }

    private User initializeUser (RegisterRequest registerRequest) {
        return User.builder()
                .username(registerRequest.getUsername())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .isActive(true)
                .country(registerRequest.getCountry())
                .role(Role.USER)
                .gender(registerRequest.getGender())
                .createdOn(LocalDateTime.now())
                .updatedOn(LocalDateTime.now())
                .build();
    }

    @Transactional
    public User login(LoginRequest loginRequest) {
        Optional<User> optionalUser = userRepository.findByUsername(loginRequest.getUsername());

        if(optionalUser.isEmpty()) {
            throw new DomainException("Username or password is incorrect");
        }

        User user = optionalUser.get();

        if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new DomainException("Username or password is incorrect");
        }
        return  user;
    }

    public User editProfile(UUID userId, ProfileEdit  profileEdit) {
         Optional<User> user = userRepository.findById(userId);

         if(user.isPresent()) {
             user.get().setFirstName(profileEdit.getFirstName());
             user.get().setLastName(profileEdit.getLastName());
             user.get().setEmail(profileEdit.getEmail());
             user.get().setUpdatedOn(LocalDateTime.now());
            // user.get().setProfilePicture(profileEdit.getProfilePicture());
             return  userRepository.save(user.get());
         } else {
             throw new DomainException("User is not found");
         }

    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
}
