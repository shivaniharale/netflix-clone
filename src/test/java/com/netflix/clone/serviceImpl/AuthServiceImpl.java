package com.netflix.clone.serviceImpl;

import com.netflix.clone.dao.UserRepository;
import com.netflix.clone.entities.User;
import com.netflix.clone.enums.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.springframework.test.util.AssertionErrors.assertEquals;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImpl {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthServiceImpl authServiceImpl;

    @Test
    public void createUserTest(){
        User user = new User();
        user.setEmail("sh@gmail.com");
        user.setRole(Role.USER);
        user.setFullName("sf fsf");
        user.setCreatedAt(Instant.now());
        user.setActive(true);
        user.setPassword("rsdgh");

        Mockito.when(userRepository.save(Mockito.any())).thenReturn(user);



        User saved = userRepository.save(user);

        assertEquals("Success","sh@gmail.com",saved.getEmail());




    }



}
