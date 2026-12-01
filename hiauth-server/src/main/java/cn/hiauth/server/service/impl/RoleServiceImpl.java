package cn.hiauth.server.service.impl;

import cn.hiauth.server.api.dto.role.RoleAuthDto;
import cn.hiauth.server.entity.Role;
import cn.hiauth.server.entity.Resource;
import cn.hiauth.server.mapper.ResourceMapper;
import cn.hiauth.server.entity.RoleResource;
import cn.hiauth.server.mapper.RoleResourceMapper;
import cn.hiauth.server.mapper.RoleMapper;
import cn.hiauth.server.service.RoleService;
import cn.hutool.core.lang.Snowflake;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.SysCode;
import cn.webestar.scms.security.SessionContextHolder;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 角色
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    private ResourceMapper resourceMapper;

    @Autowired
    private RoleResourceMapper roleResourceMapper;

    @Autowired
    private Snowflake snowflake;
    @Autowired
    private Snowflake idGenerator;

    @Override
    public List<Role> findByUserId(Long userId) {
        return this.baseMapper.findByUserId(userId);
    }

    @Override
    public void setUserRole(Long userId, Set<Long> roleIds) {
        this.baseMapper.removeUserRole(userId, roleIds);
        if (roleIds != null && !roleIds.isEmpty()) {
            List<Map<String, Object>> userRoles = new ArrayList<>();
            roleIds.forEach(roleId -> {
                Map<String, Object> userRole = new java.util.HashMap<>();
                userRole.put("id", idGenerator.nextId());
                userRole.put("userId", userId);
                userRole.put("roleId", roleId);
                userRoles.add(userRole);
            });
            this.baseMapper.createUserRole(userRoles);
        }
    }

    @Override
    @Transactional
    public Boolean auth(RoleAuthDto dto) {

        Role role = lambdaQuery().eq(Role::getId, dto.getRoleId())
                .eq(Role::getTid, SessionContextHolder.getTenantId()).last("FOR UPDATE").one();
        Assert.notNull(role, SysCode.biz(1), "角色不存在");
        Map<Long, List<String>> actions = dto.getActions() == null ? Map.of() : dto.getActions();
        Set<Long> resourceIds = dto.getResourceIds() == null ? Set.of() : dto.getResourceIds();
        Assert.isTrue(resourceIds.containsAll(actions.keySet()), SysCode.biz(1), "操作编码必须属于本次授权的资源");
        List<RoleResource> withActions = new ArrayList<>();
        List<RoleResource> list = new ArrayList<>();
        // 写入新权限
        if (!resourceIds.isEmpty()) {
            long matched = resourceMapper.selectCount(new LambdaQueryWrapper<Resource>()
                    .eq(Resource::getAppId, dto.getAppId()).in(Resource::getId, resourceIds));
            Assert.isTrue(matched == resourceIds.size(), SysCode.biz(1), "资源不属于当前应用");
            for (Long resourceId : resourceIds) {
                RoleResource o = new RoleResource();
                o.setId(snowflake.nextId());
                o.setTid(role.getTid());
                o.setAppId(dto.getAppId());
                o.setRoleId(dto.getRoleId());
                o.setResourceId(resourceId);
                o.setActions(actions.getOrDefault(resourceId, List.of()));
                if (actions.containsKey(resourceId)) {
                    withActions.add(o);
                } else {
                    list.add(o);
                }
            }
            if (!list.isEmpty()) {
                roleResourceMapper.auth(list, false);
            }
            if (!withActions.isEmpty()) {
                roleResourceMapper.auth(withActions, true);
            }
        }

        // 删除旧权限
        LambdaQueryWrapper<RoleResource> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RoleResource::getRoleId, dto.getRoleId());
        queryWrapper.eq(RoleResource::getAppId, dto.getAppId());
        if (dto.getResourceIds() != null && !dto.getResourceIds().isEmpty()) {
            queryWrapper.notIn(RoleResource::getResourceId, dto.getResourceIds());
        }
        roleResourceMapper.delete(queryWrapper);

        return Boolean.TRUE;
    }

    @Override
    public Map<Long, List<String>> findActions(Long roleId, Long appId) {
        List<RoleResource> grants = roleResourceMapper.selectList(new LambdaQueryWrapper<RoleResource>()
                .eq(RoleResource::getTid, SessionContextHolder.getTenantId())
                .eq(RoleResource::getRoleId, roleId).eq(RoleResource::getAppId, appId));
        Map<Long, List<String>> actions = new java.util.LinkedHashMap<>();
        for (RoleResource grant : grants) {
            actions.put(grant.getResourceId(), grant.getActions());
        }
        return actions;
    }

}
