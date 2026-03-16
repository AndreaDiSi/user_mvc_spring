package andrea.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import andrea.model.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


//record si usa per i data carrier, non serve neanche lombok
public record UserRequestDTO(
    
    @NotBlank(message= "Lo username è obbligatorio")
    @Size(min = 3, max = 20, message= "Lo username deve essere lungo tra 3 e 20 caratteri")
    String username,

    @NotBlank(message= "Il tel è obbligatorio")
    @Size(min = 9, max = 15, message= "Inserisci un numero di tel valido")
    String tel,

    @NotBlank(message= "L'email è obbligatoria")
    @Email(message= "Inserisci una email valida")
    String email,

    @NotBlank(message= "La password è obbligatoria")
    @Size(min = 6, message= "La password deve essere lunga almeno 6 caratteri")
    String password,

    @DateTimeFormat
    @Column(nullable= false)
    LocalDate birthDate,

    @NotNull(message= "Il ruolo è obbligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable= false)
    UserRole role
){}
