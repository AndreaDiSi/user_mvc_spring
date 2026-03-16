package andrea.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import andrea.dto.UserRequestDTO;
import andrea.exception.DuplicateUsernameException;
import andrea.model.User;
import andrea.model.UserRole;
import andrea.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserRequestDTO dto;

    @BeforeEach
    void setUp() {
        user = new User(1L, "mario.rossi", "3331234567", "mario@gmail.com", "encodedPass", LocalDate.of(1995, 5, 20), UserRole.USER);
        dto  = new UserRequestDTO("mario.rossi", "3331234567", "mario@gmail.com", "password123", LocalDate.of(1995, 5, 20), UserRole.USER);
    }

    // --- getUserById ---

    @Test
    void getUserById_trovato() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertThat(result.getUsername()).isEqualTo("mario.rossi");
    }

    @Test
    void getUserById_nonTrovato_lanciaEccezione() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    // --- registerUser ---

    @Test
    void registerUser_successo() {
        when(userRepository.existsByUsername("mario.rossi")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenReturn(user);

        User result = userService.registerUser(new User(null, "mario.rossi", "3331234567", "mario@gmail.com", "password123", LocalDate.of(1995, 5, 20), UserRole.USER));

        assertThat(result.getId()).isEqualTo(1L);
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_usernameDuplicato_lanciaEccezione() {
        when(userRepository.existsByUsername("mario.rossi")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerUser(user))
                .isInstanceOf(DuplicateUsernameException.class)
                .hasMessageContaining("mario.rossi");

        verify(userRepository, never()).save(any());
    }

    // --- updateUser ---

    @Test
    void updateUser_successo() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsername("mario.rossi")).thenReturn(true); // stesso username → nessun conflitto
        when(passwordEncoder.encode("password123")).thenReturn("newEncodedPass");
        when(userRepository.save(any(User.class))).thenReturn(user);

        User result = userService.updateUser(1L, dto);

        assertThat(result).isNotNull();
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateUser_usernameDuplicatoAltroUtente_lanciaEccezione() {
        User altroUtente = new User(1L, "vecchioUsername", "3331234567", "mario@gmail.com", "pass", LocalDate.of(1995, 5, 20), UserRole.USER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(altroUtente));
        when(userRepository.existsByUsername("mario.rossi")).thenReturn(true); // username già usato da qualcun altro

        assertThatThrownBy(() -> userService.updateUser(1L, dto))
                .isInstanceOf(DuplicateUsernameException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_nonTrovato_lanciaEccezione() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(99L, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    // --- deleteUser ---

    @Test
    void deleteUser_successo() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUser_nonTrovato_lanciaEccezione() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> userService.deleteUser(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");

        verify(userRepository, never()).deleteById(any());
    }
}
