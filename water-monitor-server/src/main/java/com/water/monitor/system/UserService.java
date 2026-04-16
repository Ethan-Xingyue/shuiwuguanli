package com.water.monitor.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.common.ApiException;
import com.water.monitor.common.PageResult;
import com.water.monitor.entity.SysRole;
import com.water.monitor.entity.SysUser;
import com.water.monitor.system.dto.ChangePasswordRequest;
import com.water.monitor.system.dto.ResetPasswordRequest;
import com.water.monitor.system.dto.UserPageQuery;
import com.water.monitor.system.dto.UserSaveRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class UserService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysLogMapper sysLogMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(SysUserMapper sysUserMapper,
                       SysRoleMapper sysRoleMapper,
                       SysLogMapper sysLogMapper,
                       PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysLogMapper = sysLogMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResult<Map<String, Object>> page(UserPageQuery query) {
        Page<Map<String, Object>> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<Map<String, Object>> result = sysUserMapper.selectUserPage(page, query);
        return PageResult.from(result);
    }

    public Map<String, Object> profile(String username) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .last("LIMIT 1"));
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        SysRole role = sysRoleMapper.selectById(user.getRoleId());
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("name", user.getRealName());
        data.put("role", role == null ? "unknown" : role.getRoleCode());
        data.put("roleLabel", role == null ? "未知角色" : role.getRoleName());
        data.put("createTime", user.getCreateTime());
        return data;
    }

    public Long add(UserSaveRequest request) {
        checkRole(request.getRoleId());
        ensureUsernameUnique(request.getUsername(), null);

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setRealName(request.getName());
        user.setRoleId(request.getRoleId());
        user.setStatus(request.getStatus());
        user.setPassword(passwordEncoder.encode(request.getPassword() == null || request.getPassword().isBlank()
                ? "admin123"
                : request.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        sysUserMapper.insert(user);
        return user.getId();
    }

    public void update(UserSaveRequest request) {
        if (request.getId() == null) {
            throw new ApiException("用户ID不能为空");
        }
        SysUser current = requireUser(request.getId());
        checkRole(request.getRoleId());
        ensureUsernameUnique(request.getUsername(), request.getId());

        current.setUsername(request.getUsername());
        current.setRealName(request.getName());
        current.setRoleId(request.getRoleId());
        current.setStatus(request.getStatus());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            current.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        sysUserMapper.updateById(current);
    }

    public void delete(Long id) {
        SysUser user = requireUser(id);
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new ApiException("默认管理员不允许删除");
        }
        sysUserMapper.deleteById(id);
    }

    public void resetPassword(ResetPasswordRequest request) {
        SysUser user = requireUser(request.getId());
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        sysUserMapper.updateById(user);
    }

    public void changePassword(String username, ChangePasswordRequest request) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .last("LIMIT 1"));
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new ApiException("原密码错误");
        }
        if (Objects.equals(request.getOldPassword(), request.getNewPassword())) {
            throw new ApiException("新密码不能与原密码相同");
        }
        if (request.getNewPassword().length() < 6) {
            throw new ApiException("新密码长度不能少于6位");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        sysUserMapper.updateById(user);
    }

    public List<Map<String, Object>> roleOptions() {
        QueryWrapper<SysRole> wrapper = new QueryWrapper<>();
        wrapper.select("id AS value", "role_name AS label").orderByAsc("id");
        return sysRoleMapper.selectMaps(wrapper);
    }

    public PageResult<Map<String, Object>> logPage(long pageNum, long pageSize, String username, String type) {
        Page<Map<String, Object>> page = new Page<>(pageNum, pageSize);
        IPage<Map<String, Object>> result = sysLogMapper.selectLogPage(page, username, type);
        return PageResult.from(result);
    }

    public List<Map<String, Object>> userOptions() {
        List<SysUser> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getStatus, 1)
                .orderByAsc(SysUser::getId));
        return users.stream().map(user -> {
            Map<String, Object> item = new HashMap<>();
            item.put("value", user.getId());
            item.put("label", user.getRealName() == null || user.getRealName().isBlank() ? user.getUsername() : user.getRealName());
            return item;
        }).toList();
    }

    private void checkRole(Long roleId) {
        if (roleId == null || sysRoleMapper.selectById(roleId) == null) {
            throw new ApiException("角色不存在");
        }
    }

    private SysUser requireUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        return user;
    }

    private void ensureUsernameUnique(String username, Long currentId) {
        SysUser existing = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .last("LIMIT 1"));
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new ApiException("用户名已存在");
        }
    }
}
