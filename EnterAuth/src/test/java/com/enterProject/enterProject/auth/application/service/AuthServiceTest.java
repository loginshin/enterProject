package com.enterProject.enterProject.auth.application.service;

import com.enterProject.enterProject.auth.application.command.LoginCommand;
import com.enterProject.enterProject.auth.application.command.SignUpCommand;
import com.enterProject.enterProject.auth.application.port.out.IdGeneratorPort;
import com.enterProject.enterProject.auth.application.port.out.IssueTokenPort;
import com.enterProject.enterProject.auth.application.port.out.LoadUserPort;
import com.enterProject.enterProject.auth.application.port.out.PasswordPort;
import com.enterProject.enterProject.auth.application.port.out.SaveUserPort;
import com.enterProject.enterProject.auth.application.result.TokenResult;
import com.enterProject.enterProject.auth.domain.User;
import com.enterProject.enterProject.auth.domain.exception.DuplicateEmailException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private SaveUserPort saveUserPort;
    @Mock
    private LoadUserPort loadUserPort;
    @Mock
    private PasswordPort passwordPort;
    @Mock
    private IssueTokenPort issueTokenPort;
    @Mock
    private IdGeneratorPort idGeneratorPort;

    @InjectMocks
    private AuthService authService;

    @Test
    void signUpSavesUserWithGeneratedIdAndEncodedPassword() {
        SignUpCommand command = new SignUpCommand("user@example.com", "raw-password", "user");
        when(loadUserPort.existsByEmail(command.email())).thenReturn(false);
        when(idGeneratorPort.nextId()).thenReturn(101L);
        when(passwordPort.encode(command.password())).thenReturn("encoded-password");

        authService.signUp(command);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(saveUserPort).saveUser(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getId()).isEqualTo(101L);
        assertThat(savedUser.getEmail()).isEqualTo(command.email());
        assertThat(savedUser.getPassword()).isEqualTo("encoded-password");
        assertThat(savedUser.getName()).isEqualTo(command.name());
    }

    @Test
    void signUpRejectsDuplicateEmail() {
        SignUpCommand command = new SignUpCommand("duplicate@example.com", "password", "user");
        when(loadUserPort.existsByEmail(command.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.signUp(command))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessage("EMAIL_ALREADY_EXISTS");

        verify(saveUserPort, never()).saveUser(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void loginIssuesTokenWhenPasswordMatches() {
        LoginCommand command = new LoginCommand("user@example.com", "raw-password");
        User user = User.create(101L, command.email(), "encoded-password", "user");
        TokenResult token = TokenResult.bearer("access-token", 3600L);
        when(loadUserPort.findByEmail(command.email())).thenReturn(Optional.of(user));
        when(passwordPort.matches(command.password(), user.getPassword())).thenReturn(true);
        when(issueTokenPort.issue(user)).thenReturn(token);

        TokenResult result = authService.login(command);

        assertThat(result).isEqualTo(token);
    }

    @Test
    void loginRejectsInvalidPassword() {
        LoginCommand command = new LoginCommand("user@example.com", "wrong-password");
        User user = User.create(101L, command.email(), "encoded-password", "user");
        when(loadUserPort.findByEmail(command.email())).thenReturn(Optional.of(user));
        when(passwordPort.matches(command.password(), user.getPassword())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(command))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("INVALID_EMAIL_OR_PASSWORD");

        verify(issueTokenPort, never()).issue(org.mockito.ArgumentMatchers.any());
    }
}
