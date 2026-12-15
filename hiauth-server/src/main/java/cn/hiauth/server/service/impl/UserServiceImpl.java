package cn.hiauth.server.service.impl;

import cn.hiauth.server.api.dto.user.UserCreateDto;
import cn.hiauth.server.api.dto.user.UserUpdateDto;
import cn.hiauth.server.api.vo.UserVo;
import cn.hiauth.server.entity.Org;
import cn.hiauth.server.entity.User;
import cn.hiauth.server.mapper.OrgMapper;
import cn.hiauth.server.mapper.UserMapper;
import cn.hiauth.server.service.UserService;
import cn.hutool.core.lang.Snowflake;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.SysCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

/**
 * 租户用户
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private OrgMapper orgMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private Snowflake idGenerator;

    @Override
    public IPage<User> pageByOrgId(Page<User> p, LambdaQueryWrapper<User> queryWapper, Set<Long> orgIds) {
        return baseMapper.pageByOrgId(p, queryWapper, orgIds);
    }

    @Override
    public User lastEnteredTenantAdminByAccountId(Long accountId) {
        Assert.notNull(accountId, SysCode.biz(1), "accountId不能为空");
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getAccountId, accountId);
        queryWrapper.eq(User::getIsTenantAdmin, true);
        queryWrapper.last("ORDER BY last_entered_at DESC NULLS LAST, id LIMIT 1");
        List<User> users = this.list(queryWrapper);
        return users != null && !users.isEmpty() ? users.get(0) : null;
    }

    @Override
    @Transactional
    public UserVo create(UserCreateDto dto) {
        // 保存租户用户信息
        User o = dto.toDo();
        this.save(o);
        if (dto.getOrgIds() != null && !dto.getOrgIds().isEmpty()) {
            orgMapper.addOrgUser(orgLinks(dto.getTid(), o.getId(), dto.getOrgIds(), null));
        }
        return UserVo.convert(o, dto.getOrgIds(), null);
    }

    @Override
    @Transactional
    public UserVo modify(Long tid, UserUpdateDto dto) {
        User o = dto.toDo();
        boolean updated = update(o, new LambdaQueryWrapper<User>().eq(User::getTid, tid).eq(User::getId, o.getId()));
        Assert.isTrue(updated, SysCode.biz(1), "当前租户中不存在该用户");
        if (dto.getOrgIds() != null) {
            Long primary = orgMapper.primaryOrg(o.getId());
            orgMapper.del(tid, Set.of(o.getId()));
            if (!dto.getOrgIds().isEmpty()) {
                orgMapper.addOrgUser(orgLinks(tid, o.getId(), dto.getOrgIds(), primary));
            }
        }
        return UserVo.convert(o, dto.getOrgIds(), null);
    }

    private List<Map<String, Object>> orgLinks(Long tid, Long userId, Set<Long> orgIds, Long previousPrimary) {
        long count = orgMapper.selectCount(new LambdaQueryWrapper<Org>().eq(Org::getTid, tid).in(Org::getId, orgIds));
        Assert.isTrue(count == orgIds.size(), SysCode.biz(1), "组织不属于当前租户");
        Long primary = previousPrimary != null && orgIds.contains(previousPrimary) ? previousPrimary : Collections.min(orgIds);
        List<Map<String, Object>> links = new ArrayList<>();
        for (Long orgId : orgIds) {
            links.add(Map.of("id", idGenerator.nextId(), "userId", userId, "orgId", orgId, "primary", orgId.equals(primary)));
        }
        return links;
    }

    @Override
    @Transactional
    public boolean del(Long tid, Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return false;
        orgMapper.del(tid, ids);
        return remove(new LambdaQueryWrapper<User>().eq(User::getTid, tid).in(User::getId, ids));
    }

    @Override
    public void switchTenant(Long accountId, Long tid) {
        lambdaUpdate().eq(User::getAccountId, accountId).eq(User::getTid, tid).set(User::getLastEnteredAt, OffsetDateTime.now()).update();
    }

}
