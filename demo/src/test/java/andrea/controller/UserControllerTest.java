package andrea.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import andrea.model.User;
import andrea.model.UserRole;
import andrea.service.UserService;
import jakarta.persistence.EntityNotFoundException;

@WebMvcTest(UserController.class)
@org.springframework.security.test.context.support.WithMockUser
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @MockitoBean
    private UserService userService;

    private User user;
    private String userJson;

    @BeforeEach
    void setUp() throws Exception {
        user = new User(1L, "mario.rossi", "3331234567", "mario@gmail.com", "encodedPass", LocalDate.of(1995, 5, 20), UserRole.USER);
        userJson = objectMapper.writeValueAsString(
            new andrea.dto.UserRequestDTO("mario.rossi", "3331234567", "mario@gmail.com", "password123", LocalDate.of(1995, 5, 20), UserRole.USER)
        );
    }

    // --- GET /users ---

    @Test
    void getAllUsers_restituisce200() throws Exception {
        when(userService.getAllUsers(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("mario.rossi"));
    }

    // --- GET /users/{id} ---

    @Test
    void getUserById_trovato_restituisce200() throws Exception {
        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("mario.rossi"))
                .andExpect(jsonPath("$.password").doesNotExist()); // password non esposta
    }

    @Test
    void getUserById_nonTrovato_restituisce404() throws Exception {
        when(userService.getUserById(99L)).thenThrow(new EntityNotFoundException("Utente non trovato con id: 99"));

        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // --- POST /users ---

    @Test
    void createUser_valido_restituisce201() throws Exception {
        when(userService.registerUser(any(User.class))).thenReturn(user);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createUser_usernameVuoto_restituisce400() throws Exception {
        String bodyNonValido = objectMapper.writeValueAsString(
            new andrea.dto.UserRequestDTO("", "3331234567", "mario@gmail.com", "password123", LocalDate.of(1995, 5, 20), UserRole.USER)
        );

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyNonValido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").exists());
    }

    // --- PATCH /users/{id} ---

    @Test
    void updateUser_valido_restituisce200() throws Exception {
        when(userService.updateUser(eq(1L), any())).thenReturn(user);

        mockMvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("mario.rossi"));
    }

    @Test
    void updateUser_nonTrovato_restituisce404() throws Exception {
        when(userService.updateUser(eq(99L), any()))
                .thenThrow(new EntityNotFoundException("Utente non trovato con id: 99"));

        mockMvc.perform(patch("/users/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isNotFound());
    }

    // --- DELETE /users/{id} ---

    @Test
    void deleteUser_trovato_restituisce204() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteUser_nonTrovato_restituisce404() throws Exception {
        doThrow(new EntityNotFoundException("Utente non trovato con id: 99"))
                .when(userService).deleteUser(99L);

        mockMvc.perform(delete("/users/99"))
                .andExpect(status().isNotFound());
    }
}
