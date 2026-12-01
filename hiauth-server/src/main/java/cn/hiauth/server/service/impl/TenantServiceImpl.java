package cn.hiauth.server.service.impl;

import cn.hiauth.server.api.dto.RegisterDto;
import cn.hiauth.server.api.vo.IndexTenantAppVo;
import cn.hiauth.server.api.vo.TenantResourceTreeNodeVo;
import cn.hiauth.server.entity.*;
import cn.hiauth.server.entity.bo.TenantAppInfo;
import cn.hiauth.server.handler.EntityFieldHandler;
import cn.hiauth.server.mapper.*;
import cn.hiauth.server.service.TenantService;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.RandomUtil;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.SysCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 租户
 */
@Service
public class TenantServiceImpl extends ServiceImpl<TenantMapper, Tenant> implements TenantService {

    @Autowired
    private Snowflake idGenerator;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ResourceMapper resourceMapper;

    @Autowired
    private AppMapper appMapper;

    @Autowired
    private TenantMapper tenantMapper;

    @Autowired
    private TenantAppMapper tenantAppMapper;

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private UserMapper userMapper;

    private static void buildTree(TenantResourceTreeNodeVo parent, List<Resource> list, int depth) {
        for (Resource o : list) {
            if (o.getPid() == null && o.getAppId() != null && o.getAppId().equals(parent.getAppId())) {
                TenantResourceTreeNodeVo vo = TenantResourceTreeNodeVo.convertToVo(o);
                buildChild(vo, list, 1);
                parent.getChildren().add(vo);
            }
        }
    }

    private static void buildChild(TenantResourceTreeNodeVo parent, List<Resource> list, int depth) {
        if (depth > 10) {
            return;
        }
        if (parent != null && list != null && !list.isEmpty()) {
            list.forEach(o -> {
                if (o.getPid() != null && o.getPid().equals(parent.getRid())) {
                    TenantResourceTreeNodeVo child = TenantResourceTreeNodeVo.convertToVo(o);
                    buildChild(child, list, depth + 1);
                    parent.getChildren().add(child);
                }
            });
        }
    }

    @Override
    public List<TenantResourceTreeNodeVo> findTenantResourceTree(Long tid) {

        // 查询应用
        List<App> apps = appMapper.findByTid(tid);
        Set<Long> appIds = apps.stream().map(App::getId).collect(Collectors.toSet());

        // 查询应用资源
        LambdaQueryWrapper<Resource> qw2 = new LambdaQueryWrapper<>();
        qw2.in(Resource::getAppId, appIds);
        List<Resource> resources = resourceMapper.selectList(qw2);
        resources.sort(Comparator.comparing(Resource::getSort));

        // 构建树
        List<TenantResourceTreeNodeVo> vos = new ArrayList<>();
        apps.forEach(o -> {
            TenantResourceTreeNodeVo vo = TenantResourceTreeNodeVo.convertToVo(o);
            buildTree(vo, resources, 1);
            vos.add(vo);
        });

        return vos;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(Tenant tenant) {
        if (tenant.getId() == null) {
            tenant.setId(idGenerator.nextId());
        }
        if (tenant.getCode() == null) {
            String code = RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789", 5);
            tenant.setCode(code);
        }
        save(tenant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDto dto) {

        LambdaQueryWrapper<Tenant> tenantQw = new LambdaQueryWrapper<>();
        tenantQw.eq(Tenant::getName, dto.getTenantName());
        boolean tenantExists = tenantMapper.exists(tenantQw);
        Assert.isTrue(!tenantExists, SysCode.ERROR.getCode(), "租户已存在");

        LambdaQueryWrapper<Account> accountQw = new LambdaQueryWrapper<>();
        accountQw.eq(Account::getUsername, dto.getUsername()).or().eq(Account::getPhoneNum, dto.getPhoneNum());
        boolean accountExists = accountMapper.exists(accountQw);
        Assert.isTrue(!accountExists, SysCode.ERROR.getCode(), "用户已存在");

        dto.setPassword(passwordEncoder.encode(dto.getPassword()));

        Tenant tenant = dto.toTenant();
        create(tenant);

        Account account = dto.toAccount();
        account.setId(idGenerator.nextId());
        accountMapper.insert(account);

        User user = new User();
        user.setId(idGenerator.nextId());
        user.setTid(tenant.getId());
        user.setName(account.getName());
        user.setAccountId(account.getId());
        user.setIsTenantAdmin(true);
        userMapper.insert(user);
    }

    @Override
    public boolean softDelete(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return lambdaUpdate().in(Tenant::getId, ids)
                .set(Tenant::getDeleted, true)
                .set(Tenant::getDeletedBy, EntityFieldHandler.currentUserId())
                .set(Tenant::getDeletedAt, OffsetDateTime.now())
                .update();
    }

    @Override
    public List<IndexTenantAppVo> findIndexTenantAppByAccountId(Long accountId, Long appId) {
        List<TenantAppInfo> cpis = tenantAppMapper.limitTenantAppInfoByAccountId(accountId, appId);
        return IndexTenantAppVo.convert(cpis);
    }

    @Override
    public void saveTenantAppBatch(Long tid, Set<Long> appIds) {

    }

}
