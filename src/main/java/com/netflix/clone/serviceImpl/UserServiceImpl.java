package com.netflix.clone.serviceImpl;

import com.netflix.clone.dao.UserRepository;
import com.netflix.clone.dtos.request.UserRequest;
import com.netflix.clone.dtos.response.MessageResponse;
import com.netflix.clone.dtos.response.PageResponse;
import com.netflix.clone.dtos.response.UserResponse;
import com.netflix.clone.entities.User;
import com.netflix.clone.enums.Role;
import com.netflix.clone.exceptions.EmailAlreadyExistsException;
import com.netflix.clone.exceptions.InvalidRoleException;
import com.netflix.clone.service.EmailService;
import com.netflix.clone.service.UserService;
import com.netflix.clone.util.PaginationUtils;
import com.netflix.clone.util.ServiceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ServiceUtil serviceUtil;

    @Autowired
    private EmailService emailService;

    @Override
    public MessageResponse createUser(UserRequest userRequest) {
        if(userRepository.findByEmail(userRequest.getEmail()).isPresent()){
            throw new EmailAlreadyExistsException("Email alreadyexists");
        }

        validateRole(userRequest.getRole());

        User user = new User();
        user.setEmail(userRequest.getEmail());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setFullName(userRequest.getFullName());
        user.setRole(Role.valueOf(userRequest.getRole().toUpperCase()));
        user.setActive(true);

        String verificationToken = UUID.randomUUID().toString();
        user.setVerificationToken(verificationToken);
        user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));
        userRepository.save(user);
        emailService.sendVerificationEmail(user.getEmail(),verificationToken);

        return new MessageResponse("User created successfully");
    }

    @Override
    public MessageResponse updateUser(int id, UserRequest userRequest) {
        User user = serviceUtil.getUserByIdOrThrow((long) id);

        ensureNotLastActiveAdmin(user);
        validateRole(userRequest.getRole());
        user.setFullName(userRequest.getFullName());
        user.setRole(Role.valueOf(userRequest.getRole().toUpperCase()));
        userRepository.save(user);
        return new MessageResponse("User updated successfully");

    }

    @Override
    public PageResponse<UserResponse> getUsers(int page, int size, String search) {
        Pageable pageable = PaginationUtils.createPageRequest(page,size,"id");

        Page<User> userPage;

        if (search != null && !search.trim().isEmpty()){
            userPage = userRepository.searchUsers(search.trim(),pageable);
        }else {
            userPage = userRepository.findAll(pageable);
        }

        return PaginationUtils.toPageResponse(userPage,UserResponse::fromEntity);

    }

    @Override
    public MessageResponse deleteUser(long id, String currentUserEmail) {
        User user = serviceUtil.getUserByEmailOrThrow(currentUserEmail);
        if(user.getEmail().equals(currentUserEmail)){
            throw new RuntimeException("You cannot delete ypur own account");
        }
        ensureNotLastActiveAdmin(user,"delete");
        userRepository.deleteById(id);
        return new MessageResponse("User deleted successfully");
    }

    @Override
    public MessageResponse toggleUserStatus(long id, String currentUserEmail) {
        User user = serviceUtil.getUserByIdOrThrow(id);

        if(user.getEmail().equals(currentUserEmail)){
            throw new RuntimeException("You cannot deactivate your own account");
        }

        ensureNotLastActiveAdmin(user);
        user.setActive(!user.isActive());
        userRepository.save(user);
        return new MessageResponse("User status updated successfully");
    }

    @Override
    public MessageResponse changeUserRole(long id, UserRequest userRequest) {
        User user = serviceUtil.getUserByIdOrThrow(id);
        validateRole(user.getRole ().name());

        Role newRole = Role.valueOf(userRequest.getRole().toUpperCase());
        if (user.getRole() == Role.ADMIN && newRole == Role.USER){
            ensureNotLastActiveAdmin(user,"change the role of");
        }

        user.setRole(newRole);
        userRepository.save(user);
        return new MessageResponse("User Role changed successfully");
    }

    private void ensureNotLastActiveAdmin(User user) {
        if(user.isActive() && user.getRole() == Role.ADMIN){
            long activeAdminAccount = userRepository.countByRoleAndActive(Role.ADMIN,true);
            if(activeAdminAccount <=1){
                throw new RuntimeException("Cannot deactivate last active admin user");
            }
        }

    }
    private void ensureNotLastActiveAdmin(User user,String operation) {
        if(user.getRole() == Role.ADMIN){
            long adminAccount = userRepository.countByRole(Role.ADMIN);
            if(adminAccount <=1){
                throw new RuntimeException("Cannot "+operation +" last admin user");
            }
        }
    }

    private void validateRole(String role) {
        if(Arrays.stream(Role.values()).noneMatch(r-> r.name().equalsIgnoreCase(role))){
            throw new InvalidRoleException("Invalid Role: "+role);
        }
    }


}
