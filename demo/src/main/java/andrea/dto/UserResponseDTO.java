package andrea.dto;

import java.time.LocalDate;

import andrea.model.UserRole;

public record UserResponseDTO(
        Long id,
        String username,
        String tel,
        String email,
        LocalDate birthDate,
        UserRole role
) {}