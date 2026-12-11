package mk.ukim.finki.wp.eimt_lab.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;
import mk.ukim.finki.wp.eimt_lab.model.domain.User;
import mk.ukim.finki.wp.eimt_lab.model.enums.Role;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.IncorrectPasswordException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.UsernameAlreadyExistsException;
import mk.ukim.finki.wp.eimt_lab.repository.UserRepository;
import mk.ukim.finki.wp.eimt_lab.service.domain.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserServiceImpl userService;

    private final User user = new User("A", "B", "a@example.com", "ab", "secret");

    @Test
    void registerEncodesPasswordAndAssignsUserRole() {
        when(passwordEncoder.encode("secret")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.register(user);

        assertThat(saved.getPassword()).isEqualTo("hashed");
        assertThat(saved.getRole()).isEqualTo(Role.ROLE_USER);
    }

    @Test
    void registerRejectsTakenUsername() {
        when(userRepository.existsByUsername("ab")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(user)).isInstanceOf(UsernameAlreadyExistsException.class);
    }

    @Test
    void loginRejectsWrongPassword() {
        when(userRepository.findByUsername("ab")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "secret")).thenReturn(false);

        assertThatThrownBy(() -> userService.login("ab", "wrong")).isInstanceOf(IncorrectPasswordException.class);
    }

    @Test
    void updateChangesProfileFields() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        User updated = userService.update(1L, new User("N", "S", "n@example.com")).orElseThrow();

        assertThat(updated.getName()).isEqualTo("N");
        assertThat(updated.getSurname()).isEqualTo("S");
        assertThat(updated.getEmail()).isEqualTo("n@example.com");
    }
}
