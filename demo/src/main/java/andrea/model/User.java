package andrea.model;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users", uniqueConstraints= {
    @UniqueConstraint(columnNames= "username"),
    @UniqueConstraint(columnNames = "email")
})
public class User {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message= "Lo username è obbligatorio")
    @Size(min = 3, max = 20, message= "Lo username deve essere lungo tra 3 e 20 caratteri")
    @Column(nullable= false, unique= true)
    private String username;

    @NotBlank(message= "Il tel è obbligatorio")
    @Size(min = 9, max = 15, message= "Inserisci un numero di tel valido")
    @Column(nullable= false, unique= true)
    private String tel;

    @NotBlank(message= "L'email è obbligatoria")
    @Email(message= "Inserisci una email valida")
    @Column(nullable= false, unique= true)
    private String email;

    @NotBlank(message= "La password è obbligatoria")
    @Size(min = 6, message= "La password deve essere lunga almeno 6 caratteri")
    @Column(nullable= false)
    private String password;

    @DateTimeFormat 
    @Column(nullable= false)
    private LocalDate birthDate;

    @NotNull(message= "Il ruolo è obbligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable= false)
    private UserRole role;
}
