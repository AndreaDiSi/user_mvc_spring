package andrea.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import andrea.model.User;
import andrea.model.UserRole;
import andrea.service.UserService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DataLoader implements CommandLineRunner{

    private final UserService userService;
    
    public DataLoader(UserService userService){
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        

        var users = List.of(
                createUser("mario.rossi", "+39 3891283821" ,"mario@example.com", "password123", LocalDate.now() , UserRole.USER),
                createUser("anna.verdi", "+39 3891283822", "anna@example.com", "password123", LocalDate.now()  , UserRole.ADMIN),
                createUser("luca.bianchi", "+39 3891283823", "luca@example.com", "password123", LocalDate.now()  , UserRole.USER),
                createUser("giulia.neri", "+39 3891283824", "giulia@example.com", "password123", LocalDate.now()  , UserRole.MODERATOR),
                createUser("paolo.russo", "+39 3891283825", "paolo@example.com", "password123", LocalDate.now()  , UserRole.USER),
                createUser("elena.ferrari", "+39 3891283826", "elena@example.com", "password123", LocalDate.now()  , UserRole.USER),
                createUser("marco.colombo", "+39 3891283827" ,"marco@example.com", "password123", LocalDate.now() , UserRole.ADMIN)
        ); 

        for(User user : users){
            userService.registerUser(user);
        }
        log.info("Caricati {} utenti di demo", users.size());
    }

    private User createUser(String username, String tel, String email, String password, LocalDate birthDate, UserRole role) {
        User user = new User();
        user.setUsername(username);
        user.setTel(tel);
        user.setEmail(email);
        user.setPassword(password);
        user.setBirthDate(birthDate);
        user.setRole(role);
        return user;
    }
    


    
}
