package cn.hiauth.server.controller.tenantspace;

import cn.hiauth.server.api.dto.user.UserCreateDto;
import cn.hiauth.server.api.dto.user.UserPageDto;
import cn.hiauth.server.api.dto.user.UserUpdateDto;
import cn.hiauth.server.api.dto.account.AccountLimitDto;
import cn.hiauth.server.api.vo.UserVo;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.User;
import cn.hiauth.server.entity.Role;
import cn.hiauth.server.entity.Account;
import cn.hiauth.server.service.OrgService;
import cn.hiauth.server.service.UserService;
import cn.hiauth.server.service.RoleService;
import cn.hiauth.server.service.AccountService;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.R;
import cn.webestar.scms.commons.SysCode;
import cn.webestar.scms.commons.api.PageVo;
import cn.webestar.scms.security.SessionContextHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Validated
@ResourceApi
@RestController
@RequestMapping("/api/tenantSpace/userMgr")
public class UserMgrController {

    @Autowired
    private UserService userService;

    @Autowired
    private OrgService orgService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private AccountService accountService;

    @PostMapping("/page")
    public R<PageVo<UserVo>> page(@RequestBody @Valid UserPageDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        Page<User> p = new Page<>(dto.getPageNum(), dto.getPageSize(), true);
        LambdaQueryWrapper<User> qw = dto.toQueryWapper();
        qw.orderByDesc(User::getCreatedAt);
        IPage<User> page = userService.pageByOrgId(p, qw, dto.getOrgIds());
        return R.ok(UserVo.toPageVo(page));
    }

    @PostMapping("/findById")
    public R<UserVo> findById(@RequestParam("id") Long id) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        User o = userService.getById(id);
        Set<Long> orgIds = orgService.findOrgIdsByUserId(tid, o.getId());
        List<Role> roles = roleService.findByUserId(o.getId());
        Set<Long> roleIds = roles.stream().map(Role::getId).collect(Collectors.toSet());
        return R.ok(UserVo.convert(o, orgIds, roleIds));
    }

    @PostMapping("/create")
    public R<UserVo> create(@RequestBody @Valid UserCreateDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        UserVo vo = userService.create(dto);
        roleService.setUserRole(vo.getId(), dto.getRoleIds());
        return R.ok(vo);
    }

    @PostMapping("/update")
    public R<UserVo> update(@RequestBody @Valid UserUpdateDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        UserVo vo = userService.modify(tid, dto);
        if (dto.getRoleIds() != null) {
            roleService.setUserRole(vo.getId(), dto.getRoleIds());
        }
        return R.ok(vo);
    }

    @PostMapping("/delete")
    public R<Boolean> delete(@RequestBody Map<String, Set<Long>> map) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Set<Long> ids = map.get("ids");
        boolean b = userService.del(tid, ids);
        return R.ok(b);
    }

    @PostMapping("/findAccount")
    public R<List<Account>> findAccount(@RequestBody @Valid AccountLimitDto dto) {
        List<Account> list = accountService.list(dto.toQueryWapper());
        return R.ok(list);
    }

}
