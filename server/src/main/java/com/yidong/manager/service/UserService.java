package com.yidong.manager.service;

import com.yidong.manager.dto.user.UserCreateRequest;
import com.yidong.manager.dto.user.UserSummaryResponse;
import com.yidong.manager.dto.user.UserUpdateRequest;
import com.yidong.manager.entity.User;
import com.yidong.manager.mapper.UserMapper;
import com.yidong.manager.model.Role;
import com.yidong.manager.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public Page<UserSummaryResponse> search(String keyword, Role role, Boolean enabled, Pageable pageable) {
        Specification<User> spec = buildSpec(keyword, role, enabled);
        return userRepository.findAll(spec, pageable).map(userMapper::toSummary);
    }

    public UserSummaryResponse findOne(Integer id) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return userMapper.toSummary(user);
    }

    @Transactional
    public UserSummaryResponse create(UserCreateRequest request) {
        // 检查用户名是否已存在
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        User user = User.builder()
                .username(request.getUsername())
                .password(request.getPassword()) // 明文密码
                .fullName(request.getFullName())
                .role(request.getRole())
                .phone(request.getPhone())
                .enabled(request.getEnabled() != null ? request.getEnabled() : true)
                .build();
        
        user = userRepository.save(user);
        return userMapper.toSummary(user);
    }

    @Transactional
    public UserSummaryResponse update(Integer id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        user.setFullName(request.getFullName());
        user.setRole(request.getRole());
        user.setPhone(request.getPhone());
        
        if (request.getEnabled() != null) {
            user.setEnabled(request.getEnabled());
        }
        
        // 如果提供了新密码，则更新密码
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(request.getPassword());
        }
        
        user = userRepository.save(user);
        return userMapper.toSummary(user);
    }

    @Transactional
    public void delete(Integer id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found");
        }
        userRepository.deleteById(id);
    }

    private Specification<User> buildSpec(String keyword, Role role, Boolean enabled) {
        Specification<User> spec = Specification.where(null);
        if (keyword != null && !keyword.isBlank()) {
            spec = spec.and((root, query, cb) -> {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                return cb.or(
                        cb.like(cb.lower(root.get("username")), like),
                        cb.like(cb.lower(root.get("fullName")), like),
                        cb.like(cb.lower(root.get("phone")), like)
                );
            });
        }
        if (role != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("role"), role));
        }
        if (enabled != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("enabled"), enabled));
        }
        return spec;
    }
}
