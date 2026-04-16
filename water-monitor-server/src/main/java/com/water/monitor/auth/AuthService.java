package com.water.monitor.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.water.monitor.auth.dto.LoginRequest;
import com.water.monitor.auth.dto.LoginResponse;
import com.water.monitor.common.ApiException;
import com.water.monitor.entity.SysRole;
import com.water.monitor.entity.SysUser;
import com.water.monitor.system.SysRoleMapper;
import com.water.monitor.system.SysUserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(SysUserMapper sysUserMapper,
                       SysRoleMapper sysRoleMapper,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername())
                .last("LIMIT 1"));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ApiException(401, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new ApiException(403, "账号已禁用");
        }

        SysRole role = sysRoleMapper.selectById(user.getRoleId());
        String roleCode = role == null ? "unknown" : role.getRoleCode();
        String roleLabel = role == null ? "未知角色" : role.getRoleName();

        Map<String, Object> claims = new HashMap<>();
        claims.put("username", user.getUsername());
        claims.put("role", roleCode);
        claims.put("roleLabel", roleLabel);

        String token = jwtUtil.generateToken(claims);
        LoginResponse.UserProfile profile = new LoginResponse.UserProfile(
                user.getUsername(),
                user.getRealName() == null || user.getRealName().isBlank() ? user.getUsername() : user.getRealName(),
                roleCode,
                roleLabel
        );
        return new LoginResponse(token, profile);
    }
}
