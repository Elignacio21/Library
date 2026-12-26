package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.Mapper;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.Entity.Role;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.ConflictException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RepositoryUser repositoryUser;

    @Mock
    private RepositoryLoan repositoryLoan;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private UserService underTest;

    @Captor
    private ArgumentCaptor<User> captor;

    private User user;
    private UserPublicResponse publicResponse;
    private UserRequest request;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .name("agustin")
                .email("agustin@gmail.com")
                .password("encodedPassword123")
                .roles(List.of(Role.ROLE_USER))
                .isPenalized(false)
                .penalityDate(null)
                .build();

        publicResponse = UserPublicResponse.builder()
                .id(user.getId())
                .username(user.getName())
                .roles(user.getRoles())
                .isPenalized(user.isPenalized())
                .penalityDate(user.getPenalityDate())
                .build();

        request = UserRequest.builder()
                .username("agustin")
                .email("agustin@example.com")
                .password("secret123")
                .build();
    }

    @Test
    void getUserById() {
        //given
        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));
        when(mapper.toUserPublicResponse(user)).thenReturn(publicResponse);

        //when
        UserPublicResponse result = underTest.getUserById(1L);

        //then
        verify(repositoryUser).findById(1L);
        verify(mapper).toUserPublicResponse(captor.capture());
        assertThat(captor.getValue()).isEqualTo(user);
        assertThat(result).usingRecursiveComparison().isEqualTo(publicResponse);
    }

    @Test
    void getUserById_shouldReturnException_whenUserIdNotExist() {
        //given
        when(repositoryUser.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.getUserById(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User with id 1 not found");
        verify(mapper, never()).toUserPublicResponse(any());
    }

    @Test
    void getAllUsers() {
        //given
        User user2 = User.builder()
                .id(2L)
                .name("maria")
                .email("maria@gmail.com")
                .password("encodedPassword456")
                .roles(List.of(Role.ROLE_USER))
                .isPenalized(true)
                .penalityDate(LocalDateTime.of(2026, 12, 10, 12, 0))
                .build();

        UserPublicResponse publicResponse2 = UserPublicResponse.builder()
                .id(user2.getId())
                .username(user2.getName())
                .roles(user2.getRoles())
                .isPenalized(user2.isPenalized())
                .penalityDate(user2.getPenalityDate())
                .build();

        List<User> users = List.of(user, user2);

        when(repositoryUser.findAll()).thenReturn(users);
        when(mapper.toUserPublicResponse(user)).thenReturn(publicResponse);
        when(mapper.toUserPublicResponse(user2)).thenReturn(publicResponse2);

        //when
        List<UserPublicResponse> result = underTest.getAllUsers();

        //then
        assertEquals(users.size(), result.size());
        assertThat(publicResponse).usingRecursiveComparison().isEqualTo(result.get(0));
        assertThat(publicResponse2).usingRecursiveComparison().isEqualTo(result.get(1));
        verify(repositoryUser).findAll();
    }

    @Test
    void getAllUsers_shouldReturnException_whenListIsEmpty() {
        //given
        when(repositoryUser.findAll()).thenReturn(List.of());

        //when + then
        assertThatThrownBy(() -> underTest.getAllUsers())
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("List of users is empty");
        verify(mapper, never()).toUserPublicResponse(any());
    }

    @Test
    void post() {
        //given
        when(repositoryUser.findUserByName(request.getUsername())).thenReturn(Optional.empty());
        when(repositoryUser.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(request.getPassword())).thenReturn("hashedSecret123");
        when(repositoryUser.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toUserPublicResponse(any(User.class))).thenReturn(publicResponse);

        //when
        UserPublicResponse result = underTest.post(request);

        //then
        verify(repositoryUser).findUserByName("agustin");
        verify(repositoryUser).findByEmail("agustin@example.com");
        verify(passwordEncoder).encode("secret123");
        verify(repositoryUser).save(captor.capture());
        verify(mapper).toUserPublicResponse(any(User.class));

        User savedUser = captor.getValue();
        assertEquals("agustin", savedUser.getName());
        assertEquals("agustin@example.com", savedUser.getEmail());
        assertEquals("hashedSecret123", savedUser.getPassword());
        assertEquals(List.of(Role.ROLE_USER), savedUser.getRoles());
        assertFalse(savedUser.isPenalized());
        assertNull(savedUser.getPenalityDate());
        assertThat(result).usingRecursiveComparison().isEqualTo(publicResponse);
    }

    @Test
    void post_shouldThrowException_whenUsernameAlreadyExists() {
        //given
        when(repositoryUser.findUserByName(request.getUsername())).thenReturn(Optional.of(user));

        //when + then
        assertThatThrownBy(() -> underTest.post(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Username 'agustin' is already in use");
        verify(passwordEncoder, never()).encode(any());
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void post_shouldThrowException_whenEmailAlreadyExists() {
        when(repositoryUser.findUserByName(request.getUsername())).thenReturn(Optional.empty());
        when(repositoryUser.findByEmail(request.getEmail())).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> underTest.post(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Email 'agustin@example.com' is already in use");
        verify(passwordEncoder, never()).encode(any());
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void deleteUserById() {
        //given
        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));

        //when
        boolean result = underTest.deleteUserById(1L);

        //then
        verify(repositoryUser).findById(1L);
        verify(repositoryUser).delete(captor.capture());
        verifyNoMoreInteractions(repositoryUser);

        assertTrue(result);
        assertThat(captor.getValue()).isEqualTo(user);
    }

    @Test
    void deleteUserById_shouldReturnException_whenUserIdNotExist() {
        //given
        when(repositoryUser.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.deleteUserById(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User not exist");
        verify(repositoryUser, never()).delete(any());
    }

    @Test
    void deleteUserById_shouldThrowConflict_whenUserHasLoans() {
        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));
        when(repositoryLoan.existsByUserId(1L)).thenReturn(true);

        assertThatThrownBy(() -> underTest.deleteUserById(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("has associated loans and cannot be deleted");

        verify(repositoryUser, never()).delete(any());
    }

    @Test
    void putUserById() {
        //given
        UserRequest updateRequest = UserRequest.builder()
                .username("agustin_updated")
                .email("agustin_updated@example.com")
                .password("newPassword123")
                .build();

        when(repositoryUser.findUserByName("agustin_updated")).thenReturn(Optional.empty());
        when(repositoryUser.findByEmail("agustin_updated@example.com")).thenReturn(Optional.empty());
        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPassword123")).thenReturn("encodedNewPassword123");
        when(repositoryUser.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toUserPublicResponse(any(User.class))).thenReturn(publicResponse);

        //when
        UserPublicResponse result = underTest.putUserById(1L, updateRequest);

        //then
        verify(repositoryUser).findUserByName("agustin_updated");
        verify(repositoryUser).findByEmail("agustin_updated@example.com");
        verify(repositoryUser).findById(1L);
        verify(passwordEncoder).encode("newPassword123");
        verify(repositoryUser).save(captor.capture());
        verify(mapper).toUserPublicResponse(any(User.class));

        User updatedUser = captor.getValue();
        assertEquals("agustin_updated", updatedUser.getName());
        assertEquals("agustin_updated@example.com", updatedUser.getEmail());
        assertEquals("encodedNewPassword123", updatedUser.getPassword());
        assertNotNull(result);
    }

    @Test
    void putUserById_shouldThrowException_whenUsernameAlreadyInUseByAnotherUser() {
        //given
        User otherUser = User.builder()
                .id(2L)
                .name("takenName")
                .build();

        UserRequest updateRequest = UserRequest.builder()
                .username("takenName")
                .email("taken@example.com")
                .password("newPassword123")
                .build();

        when(repositoryUser.findUserByName("takenName")).thenReturn(Optional.of(otherUser));

        //when + then
        assertThatThrownBy(() -> underTest.putUserById(1L, updateRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Username 'takenName' is already in use");
        verify(repositoryUser, never()).findById(any());
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void putUserById_shouldReturnException_whenUserIdNotExist() {
        //given
        when(repositoryUser.findUserByName(request.getUsername())).thenReturn(Optional.empty());
        when(repositoryUser.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(repositoryUser.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.putUserById(1L, request))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User not exist with id 1");
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void patchUserById() {
        //given
        Map<String, Object> updates = new HashMap<>();
        updates.put("username", "patchedUser");
        updates.put("password", "patchedPass123");

        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));
        when(repositoryUser.findUserByName("patchedUser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("patchedPass123")).thenReturn("encodedPatchedPass123");
        when(repositoryUser.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toUserPublicResponse(any(User.class))).thenReturn(publicResponse);

        //when
        UserPublicResponse result = underTest.patchUserById(1L, updates);

        //then
        verify(repositoryUser).findById(1L);
        verify(repositoryUser).findUserByName("patchedUser");
        verify(passwordEncoder).encode("patchedPass123");
        verify(repositoryUser).save(captor.capture());

        User patchedUser = captor.getValue();
        assertEquals("patchedUser", patchedUser.getName());
        assertEquals("encodedPatchedPass123", patchedUser.getPassword());
        assertThat(result).usingRecursiveComparison().isEqualTo(publicResponse);
    }

    @Test
    void patchUserById_shouldReturnException_whenUserIdNotExist() {
        //given
        Map<String, Object> updates = Map.of("username", "patchedUser");
        when(repositoryUser.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.patchUserById(1L, updates))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User with id: 1 not found");
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void patchUserById_shouldThrowException_whenPasswordTooShort() {
        //given
        Map<String, Object> updates = Map.of("password", "1234");
        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));

        //when + then
        assertThatThrownBy(() -> underTest.patchUserById(1L, updates))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Password must be at least 5 characters long");
        verify(passwordEncoder, never()).encode(any());
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void patchUserById_shouldThrowException_whenFieldIsInvalid() {
        //given
        Map<String, Object> updates = Map.of("email", "new@gmail.com");
        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));

        //when + then
        assertThatThrownBy(() -> underTest.patchUserById(1L, updates))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Field email not found");
        verify(repositoryUser, never()).save(any());
    }

    @Test
    void getUsersPenalized() {
        //given
        user.setPenalized(true);
        when(repositoryUser.findUserByIsPenalized()).thenReturn(List.of(user));
        when(mapper.toUserPublicResponse(user)).thenReturn(publicResponse);

        //when
        List<UserPublicResponse> result = underTest.getUsersPenalized();

        //then
        assertEquals(1, result.size());
        assertThat(publicResponse).usingRecursiveComparison().isEqualTo(result.get(0));
        verify(repositoryUser).findUserByIsPenalized();
    }

    @Test
    void getUsersPenalized_shouldReturnException_whenListIsEmpty() {
        //given
        when(repositoryUser.findUserByIsPenalized()).thenReturn(List.of());

        //when + then
        assertThatThrownBy(() -> underTest.getUsersPenalized())
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Not found Users with field 'isPenalized' = TRUE");
    }

    @Test
    void getUsersIsNotPenalized() {
        //given
        when(repositoryUser.findUserByIsNotPenalized()).thenReturn(List.of(user));
        when(mapper.toUserPublicResponse(user)).thenReturn(publicResponse);

        //when
        List<UserPublicResponse> result = underTest.getUsersIsNotPenalized();

        //then
        assertEquals(1, result.size());
        assertThat(publicResponse).usingRecursiveComparison().isEqualTo(result.get(0));
        verify(repositoryUser).findUserByIsNotPenalized();
    }

    @Test
    void getUsersIsNotPenalized_shouldReturnException_whenListIsEmpty() {
        //given
        when(repositoryUser.findUserByIsNotPenalized()).thenReturn(List.of());

        //when + then
        assertThatThrownBy(() -> underTest.getUsersIsNotPenalized())
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Not found Users with field 'isPenalized' = FALSE");
    }
}