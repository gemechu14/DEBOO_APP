package com.dxvalley.crowdfunding.admin.user;

import com.dxvalley.crowdfunding.userManager.userDTO.UserResponse;
import com.dxvalley.crowdfunding.utils.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    private final AdminUserService adminUserService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        Pageable pageable = PaginationUtils.createPageableWithSorting(page, size, sortBy, sortDirection);
        return adminUserService.getUsers(pageable);
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserResponse>> searchUsers(@RequestParam String searchParam) {
        return ResponseEntity.ok(adminUserService.searchUsers(searchParam));
    }

    @PutMapping("activate-ban/{id}")
    public ResponseEntity<UserResponse> activateBanUser(@PathVariable Long id) {
        return ResponseEntity.ok(adminUserService.activateBanUser(id));
    }
}

