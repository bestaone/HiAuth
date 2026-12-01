package cn.hiauth.server.controller.tenantspace;

import cn.hiauth.server.api.dto.role.*;
import cn.hiauth.server.api.dto.resource.FindResourceIdsByRoleAndAppDto;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.Role;
import cn.hiauth.server.service.RoleService;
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

@Slf4j
@Validated
@ResourceApi
@RestController
@RequestMapping("/api/tenantSpace/roleMgr")
public class RoleMgrController {

    @Autowired
    private RoleService roleService;

    @PostMapping("/page")
    public R<PageVo<Role>> page(@RequestBody @Valid RolePageDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        Page<Role> p = new Page<>(dto.getPageNum(), dto.getPageSize(), true);
        LambdaQueryWrapper<Role> qw = dto.toQueryWapper();
        qw.orderByDesc(Role::getCreatedAt);
        IPage<Role> page = roleService.page(p, qw);
        return R.ok(new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @PostMapping("/limit")
    public R<List<Role>> page(@RequestBody @Valid RoleLimitDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        List<Role> list = roleService.list(dto.toQueryWapper());
        return R.ok(list);
    }

    @PostMapping("/findById")
    public R<Role> findById(@RequestParam("id") Long id) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Role o = roleService.getById(id);
        return R.ok(o);
    }

    @PostMapping("/create")
    public R<Role> create(@RequestBody @Valid RoleCreateDto body) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Role o = body.toDo();
        o.setTid(tid);
        roleService.save(o);
        return R.ok(o);
    }

    @PostMapping("/update")
    public R<Role> update(@RequestBody @Valid RoleUpdateDto body) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Role o = body.toDo();
        roleService.updateById(o);
        return R.ok(o);
    }

    @PostMapping("/delete")
    public R<Boolean> delete(@RequestBody Map<String, Set<Long>> map) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Set<Long> ids = map.get("ids");
        boolean b = roleService.removeByIds(ids);
        return R.ok(b);
    }

    @PostMapping("/findActions")
    public R<Map<Long, List<String>>> findActions(@RequestBody @Valid FindResourceIdsByRoleAndAppDto dto) {
        return R.ok(roleService.findActions(dto.getRoleId(), dto.getAppId()));
    }

    @PostMapping("/auth")
    public R<Boolean> auth(@RequestBody @Valid RoleAuthDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        roleService.auth(dto);
        return R.ok(true);
    }

}
