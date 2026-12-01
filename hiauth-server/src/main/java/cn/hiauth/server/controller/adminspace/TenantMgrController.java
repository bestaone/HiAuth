package cn.hiauth.server.controller.adminspace;

import cn.hiauth.server.api.dto.tenant.TenantCreateDto;
import cn.hiauth.server.api.dto.tenant.TenantPageDto;
import cn.hiauth.server.api.dto.tenant.TenantUpdateDto;
import cn.hiauth.server.api.vo.TenantVo;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.Tenant;
import cn.hiauth.server.entity.Org;
import cn.hiauth.server.service.TenantService;
import cn.hiauth.server.service.OrgService;
import cn.hiauth.server.service.SimpleSecurityService;
import cn.hiauth.server.service.AccountService;
import cn.webestar.scms.commons.R;
import cn.webestar.scms.commons.api.PageVo;
import cn.webestar.scms.security.SessionContextHolder;
import cn.webestar.scms.security.TokenPair;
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
@RequestMapping("/api/adminSpace/tenantMgr")
public class TenantMgrController {

    @Autowired
    private SimpleSecurityService securityService;

    @Autowired
    private TenantService tenantService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private OrgService orgService;

    @PostMapping("/page")
    public R<PageVo<TenantVo>> page(@RequestBody @Valid TenantPageDto dto) {
        Page<Tenant> p = new Page<>(dto.getPageNum(), dto.getPageSize(), true);
        IPage<Tenant> page = tenantService.page(p, dto.toQueryWapper());
        PageVo<TenantVo> pageVo = TenantVo.toPageVo(page);
        return R.ok(pageVo);
    }

    @PostMapping("/findById")
    public R<TenantVo> findById(@RequestParam("id") Long id) {
        Tenant o = tenantService.getById(id);
        return R.ok(TenantVo.convert(o));
    }

    @PostMapping("/create")
    public R<TenantVo> create(@RequestBody @Valid TenantCreateDto body) {
        Tenant o = body.toDo();
        tenantService.create(o);
        Org org = new Org();
        org.setTid(o.getId());
        org.setName(o.getName());
        orgService.save(org);
        return R.ok(TenantVo.convert(o));
    }

    @PostMapping("/update")
    public R<TenantVo> update(@RequestBody @Valid TenantUpdateDto body) {
        Tenant o = body.toDo();
        tenantService.updateById(o);
        Tenant updated = tenantService.getById(o.getId());
        return R.ok(TenantVo.convert(updated == null ? o : updated));
    }

    @PostMapping("/delete")
    public R<Boolean> delete(@RequestBody Map<String, Set<Long>> map) {
        Set<Long> ids = map.get("ids");
        boolean b = tenantService.softDelete(ids);
        return R.ok(b);
    }

    @PostMapping("/listTenant")
    public R<List<TenantVo>> listTenant() {
        return R.ok(TenantVo.convert(securityService.accessibleTenants(SessionContextHolder.require().accountId())));
    }

    @PostMapping("/intoAdminSpace")
    public R<TokenPair> intoAdminSpace() {
        return R.ok(securityService.enterAdminSpace());
    }

    @PostMapping("/switchTenant")
    public R<TokenPair> switchTenant(@RequestParam("tid") Long tid) {
        return R.ok(securityService.enterTenant(tid));
    }

}
