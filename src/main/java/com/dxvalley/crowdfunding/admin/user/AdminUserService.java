package com.dxvalley.crowdfunding.admin.user;

import com.dxvalley.crowdfunding.campaign.campaign.dto.CampaignDTO;
import com.dxvalley.crowdfunding.exception.customException.ResourceNotFoundException;
import com.dxvalley.crowdfunding.userManager.user.UserRepository;
import com.dxvalley.crowdfunding.userManager.user.UserStatus;
import com.dxvalley.crowdfunding.userManager.user.UserUtils;
import com.dxvalley.crowdfunding.userManager.user.Users;
import com.dxvalley.crowdfunding.userManager.userDTO.UserMapper;
import com.dxvalley.crowdfunding.userManager.userDTO.UserResponse;
import com.dxvalley.crowdfunding.utils.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserService {
    private final UserRepository userRepository;
    private final UserUtils userUtils;

    public ResponseEntity<List<UserResponse>> getUsers(Pageable pageable) {
        Page<Users> users = userRepository.findAll(pageable);

        List<UserResponse> userResponseList = users.stream()
                .map(UserMapper::toUserResponse)
                .toList();

        HttpHeaders responseHeaders = PaginationUtils.setPaginationHeaders(users);
        return ResponseEntity.ok()
                .headers(responseHeaders)
                .body(userResponseList);
    }

    public List<UserResponse> searchUsers(String searchParam) {
        String[] searchParamArray = searchParam.trim().split("\\W+");
        String searchPattern = String.join("|", searchParamArray);

        List<Users> users = userRepository.searchForUsers(searchPattern);
        if (users.isEmpty())
            throw new ResourceNotFoundException("No users found with this search parameter.");

        return users.stream().map(UserMapper::toUserResponse).toList();

    }

    public UserResponse activateBanUser(Long userId) {
        Users user = userUtils.utilGetUserByUserId(userId);
        if (user.getUserStatus().equals(UserStatus.ACTIVE))
            user.setUserStatus(UserStatus.BANNED);
        else
            user.setUserStatus(UserStatus.ACTIVE);

        return UserMapper.toUserResponse(userRepository.save(user));
    }
}
