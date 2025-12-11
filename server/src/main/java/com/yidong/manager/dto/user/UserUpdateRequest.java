package com.yidong.manager.dto.user;

import com.yidong.manager.model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserUpdateRequest {
    @NotBlank(message = "真实姓名不能为空")
    private String fullName;
    
    @NotNull(message = "角色不能为空")
    private Role role;
    
    private String phone;
    
    private Boolean enabled;
    
    private String password; // 可选，为空则不修改密码
}
