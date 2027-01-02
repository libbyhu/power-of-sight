package com.powerofsight;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.powerofsight.config.LocaleConfig;
import com.powerofsight.dto.RegisterRequest;
import com.powerofsight.entity.Room;
import com.powerofsight.entity.User;
import com.powerofsight.repository.RoomRepository;
import com.powerofsight.repository.UserRepository;
import com.powerofsight.service.AuthService;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.LocaleResolver;

class AuthServiceLocaleTest {

    private UserRepository users;
    private RoomRepository rooms;
    private PasswordEncoder passwordEncoder;
    private LocaleResolver localeResolver;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        rooms = mock(RoomRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);

        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setFallbackToSystemLocale(false);

        localeResolver = new LocaleConfig().localeResolver();
        authService = new AuthService(users, rooms, passwordEncoder, messageSource);

        when(users.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encoded-password");
        when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @AfterEach
    void tearDown() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void registerCreatesEnglishRoomName() {
        setRequestLocale("en-US");

        authService.register(new RegisterRequest("alex@example.com", "secret123", " Alex "));

        ArgumentCaptor<Room> roomCaptor = ArgumentCaptor.forClass(Room.class);
        verify(rooms).save(roomCaptor.capture());
        assertThat(roomCaptor.getValue().getName()).isEqualTo("Alex's Room");
    }

    @Test
    void registerCreatesTraditionalChineseRoomName() {
        setRequestLocale("zh-TW,zh;q=0.9");

        authService.register(new RegisterRequest("alex@example.com", "secret123", " Alex "));

        ArgumentCaptor<Room> roomCaptor = ArgumentCaptor.forClass(Room.class);
        verify(rooms).save(roomCaptor.capture());
        assertThat(roomCaptor.getValue().getName()).isEqualTo("Alex的書房");
    }

    @Test
    void registerFallsBackToEnglishForUnsupportedLocale() {
        setRequestLocale("fr-FR");

        authService.register(new RegisterRequest("alex@example.com", "secret123", "Alex"));

        ArgumentCaptor<Room> roomCaptor = ArgumentCaptor.forClass(Room.class);
        verify(rooms).save(roomCaptor.capture());
        assertThat(roomCaptor.getValue().getName()).isEqualTo("Alex's Room");
    }

    private void setRequestLocale(String acceptLanguageHeader) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Accept-Language", acceptLanguageHeader);
        Locale resolved = localeResolver.resolveLocale(request);
        LocaleContextHolder.setLocale(resolved);
    }
}
