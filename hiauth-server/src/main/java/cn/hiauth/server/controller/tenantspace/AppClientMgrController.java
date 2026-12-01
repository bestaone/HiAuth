package cn.hiauth.server.controller.tenantspace;

import cn.hiauth.server.api.dto.appClient.AppClientCreateDto;
import cn.hiauth.server.api.dto.appClient.AppClientLimitDto;
import cn.hiauth.server.api.dto.appClient.AppClientPageDto;
import cn.hiauth.server.api.dto.appClient.AppClientUpdateDto;
import cn.hiauth.server.api.vo.TenantAppVo;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.App;
import cn.hiauth.server.entity.TenantApp;
import cn.hiauth.server.entity.Oauth2RegisteredClient;
import cn.hiauth.server.service.AppService;
import cn.hiauth.server.service.TenantAppService;
import cn.hiauth.server.service.Oauth2RegisteredClientService;
import cn.hiauth.server.utils.Oauth2RegisteredClientUtils;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@Validated
@ResourceApi
@RestController
@RequestMapping("/api/tenantSpace/appClientMgr")
public class AppClientMgrController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Oauth2RegisteredClientService oauth2RegisteredClientService;

    @Autowired
    private AppService appService;

    @Autowired
    private TenantAppService tenantAppService;

    @PostMapping("/page")
    public R<PageVo<TenantAppVo>> page(@RequestBody @Valid AppClientPageDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Page<Oauth2RegisteredClient> p = new Page<>(dto.getPageNum(), dto.getPageSize(), true);
        IPage<Oauth2RegisteredClient> page = oauth2RegisteredClientService.pageByTenantId(p, dto.toQueryWapper(), tid);
        Set<Long> appIds = new HashSet<>();
        page.getRecords().forEach(i -> appIds.add(i.getAppId()));
        Map<Long, App> apps = new HashMap<>();
        if (!appIds.isEmpty()) {
            apps = appService.findByIds(appIds);
        }

        return R.ok(TenantAppVo.toPageVo(page, apps));
    }

    @PostMapping("/findById")
    public R<TenantAppVo> findById(@RequestParam("id") String id) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Oauth2RegisteredClient o = oauth2RegisteredClientService.getById(id);
        App app = appService.getById(o.getAppId());
        return R.ok(TenantAppVo.convert(o, app));
    }

    @PostMapping("/add")
    public R<Boolean> add(@RequestBody @Valid AppClientCreateDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTenantId(tid);
        List<Oauth2RegisteredClient> list = new ArrayList<>();
        List<TenantApp> tenantApps = new ArrayList<>();
        for (Long appId : dto.getAppIds()) {
            App app = appService.getById(appId);
            String clientSecret = passwordEncoder.encode("123456");
            Oauth2RegisteredClient o = Oauth2RegisteredClientUtils.getDefaultClient(dto.getTenantId(), appId, app.getName(), clientSecret);
            list.add(o);
            TenantApp tenantApp = new TenantApp();
            tenantApp.setTenantId(dto.getTenantId());
            tenantApp.setAppId(appId);
            tenantApps.add(tenantApp);
        }
        Boolean b = oauth2RegisteredClientService.saveBatch(list);
        tenantAppService.saveBatch(tenantApps);
        return R.ok(b);
    }

    @PostMapping("/update")
    public R<Oauth2RegisteredClient> update(@RequestBody @Valid AppClientUpdateDto body) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Oauth2RegisteredClient o = body.toDo();
        if (StringUtils.isNotBlank(o.getClientSecret())) {
            o.setClientSecret(passwordEncoder.encode(o.getClientSecret()));
        }
        oauth2RegisteredClientService.updateById(o);
        return R.ok(o);
    }

    @PostMapping("/delete")
    public R<Boolean> delete(@RequestBody Map<String, Set<String>> map) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Set<Long> appIds = new HashSet<>();
        Set<String> ids = map.get("ids");
        List<Oauth2RegisteredClient> list = oauth2RegisteredClientService.listByIds(ids);
        list.forEach(i -> appIds.add(i.getAppId()));
        boolean b = oauth2RegisteredClientService.removeByIds(ids);
        LambdaQueryWrapper<TenantApp> qw = new LambdaQueryWrapper<>();
        qw.eq(TenantApp::getTenantId, tid);
        qw.in(TenantApp::getAppId, appIds);
        tenantAppService.remove(qw);
        return R.ok(b);
    }

    @PostMapping("/limitNotHaveApp")
    public R<List<App>> limitNotHaveApp(@RequestBody @Valid AppClientLimitDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        List<App> list = appService.limitNotHaveApp(dto);
        return R.ok(list);
    }

    @PostMapping("/limitHaveApp")
    public R<List<App>> limitHaveApp(@RequestBody @Valid AppClientLimitDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        List<App> list = appService.limitHaveApp(dto);
        return R.ok(list);
    }

}
