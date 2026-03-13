package com.netflix.clone.service;

import com.netflix.clone.dtos.request.UserRequest;
import com.netflix.clone.dtos.response.MessageResponse;
import com.netflix.clone.dtos.response.PageResponse;
import com.netflix.clone.dtos.response.UserResponse;

public interface UserService {
    MessageResponse createUser(UserRequest userRequest);

    MessageResponse updateUser(int id, UserRequest userRequest);

    PageResponse<UserResponse> getUsers(int page, int size, String search);

    MessageResponse deleteUser(long id, String currentUserEmail);

    MessageResponse toggleUserStatus(long id, String currentUserEmail);

    MessageResponse changeUserRole(long id, UserRequest userRequest);
}
