package com.yidong.manager.controller;

import com.yidong.manager.dto.user.UserCreateRequest;
import com.yidong.manager.dto.user.UserSummaryResponse;
import com.yidong.manager.dto.user.UserUpdateRequest;
import com.yidong.manager.model.Role;
import com.yidong.manager.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    @GetMapping
    public Page<UserSummaryResponse> list(@RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Role role,
                                          @RequestParam(required = false) Boolean enabled,
                                          @PageableDefault(size = 20) Pageable pageable) {
        return userService.search(keyword, role, enabled, pageable);
    }

    @GetMapping("/{id}")
    public UserSummaryResponse detail(@PathVariable Integer id) {
        return userService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserSummaryResponse create(@Valid @RequestBody UserCreateRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")
    public UserSummaryResponse update(@PathVariable Integer id, 
                                      @Valid @RequestBody UserUpdateRequest request) {
        return userService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        userService.delete(id);
    }
}
