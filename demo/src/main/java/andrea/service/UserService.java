package andrea.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.crypto.password.PasswordEncoder;

import andrea.dto.UserRequestDTO;
import andrea.exception.DuplicateUsernameException;
import andrea.model.User;
import andrea.model.UserRole;
import andrea.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utente non trovato con id: " + id));
    }

    public Page<User> getUsersByRole(UserRole role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }

    @Transactional
    public User registerUser(User user) {
        log.info("registrazione user: {}", user.getUsername());
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new DuplicateUsernameException(user.getUsername());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User saved = userRepository.save(user);
        log.info("registrazione user: {} avvenuta con successo! ", user.getUsername());
        return saved;
    }

    @Transactional
    public User updateUser(Long id, UserRequestDTO dto) {
        User user = getUserById(id);

        if (userRepository.existsByUsername(dto.username()) && !dto.username().equals(user.getUsername())) {
            throw new DuplicateUsernameException(dto.username());
        }
        user.setUsername(dto.username());
        user.setTel(dto.tel());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setBirthDate(dto.birthDate());
        user.setRole(dto.role());
        log.info("update user: {} avvenuta con successo", user.getUsername());
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("Utente non trovato con id: " + id);
        }
        log.info("cancellazione utente con id: {} avvenuta con successo", id);
        userRepository.deleteById(id);
    }
}
