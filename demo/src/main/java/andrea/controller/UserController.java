package andrea.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import andrea.dto.UserRequestDTO;
import andrea.dto.UserResponseDTO;
import andrea.model.User;
import andrea.model.UserRole;
import andrea.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final int maxSize = 10;
    // GET /users?page=0&size=10&sort=username,asc
    @GetMapping
    public Page<UserResponseDTO> getAllUsers(
            @PageableDefault(size = 10, sort = "username") Pageable pageable) {
        log.info("GET /users - page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        
        if (pageable.getPageSize() > maxSize){
            pageable = Pageable.ofSize(maxSize).withPage(pageable.getPageNumber());
        }

        return userService.getAllUsers(pageable)
                .map(this::toResponse);
    }

    // GET /users/{id}
    @GetMapping("/{id}")
    public UserResponseDTO getUserById(@PathVariable Long id) {
        log.info("GET /users/{}", id);
        return toResponse(userService.getUserById(id));
    }

    // GET /users/role/ADMIN
    @GetMapping("/role/{role}")
    public Page<UserResponseDTO> getUsersByRole(
            @PathVariable UserRole role,
            @PageableDefault(size = 10) Pageable pageable) {
        log.info("GET /users/role/{}", role);

        if (pageable.getPageSize() > maxSize){
            pageable = Pageable.ofSize(maxSize).withPage(pageable.getPageNumber());
        }

        return userService.getUsersByRole(role, pageable)
                .map(this::toResponse);
    }

    // POST /users
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO createUser(@Valid @RequestBody UserRequestDTO dto) {
        log.info("POST /users - username: {}", dto.username());
        User user = toEntity(dto);
        return toResponse(userService.registerUser(user));
    }

    // PATCH /users/{id}
    @PatchMapping("/{id}")
    public UserResponseDTO updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequestDTO dto) {
        log.info("PATCH /users/{}", id);
        return toResponse(userService.updateUser(id, dto));
    }

    // DELETE /users/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        log.info("DELETE /users/{}", id);
        userService.deleteUser(id);
    }

    // --- Mapping ---

    private UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getTel(),
                user.getEmail(),
                user.getBirthDate(),
                user.getRole()
        );
    }

    private User toEntity(UserRequestDTO dto) {
        return new User(
                null,
                dto.username(),
                dto.tel(),
                dto.email(),
                dto.password(),
                dto.birthDate(),
                dto.role()
        );
    }
}
