package cn.hiauth.server.service;

import cn.hiauth.server.ServerStarter;
import cn.hiauth.server.api.dto.RegisterDto;
import cn.hiauth.server.entity.Tenant;
import cn.hutool.core.util.RandomUtil;
import cn.webestar.scms.security.SessionContextHolder;
import cn.webestar.scms.security.SessionPrincipal;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.OffsetDateTime;
import java.util.Set;

/**
 * 租户
 */
@Slf4j
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = ServerStarter.class)
class TenantServiceTests {

    private static final String txt = RandomUtil.randomString("abcdefghigklmn", 5);

    private static final String txtNew = txt + "new";

    @Resource
    private TenantService service;

    @Resource
    private JdbcTemplate jdbc;

    @Test
    void shouldPreserveCodeProvidedAtCreation() {
        Tenant tenant = new Tenant();
        tenant.setName(txt);
        tenant.setCode(txt);
        service.create(tenant);

        org.junit.jupiter.api.Assertions.assertEquals(txt, service.getById(tenant.getId()).getCode());
    }

    @Test
    void shouldGenerateCodeDuringRegistration() {
        RegisterDto dto = new RegisterDto();
        dto.setTenantName(txt);
        dto.setUsername("register-" + txt);
        dto.setPhoneNum("139" + RandomUtil.randomNumbers(8));
        dto.setPassword("test-password");
        service.register(dto);

        Tenant tenant = service.lambdaQuery().eq(Tenant::getName, txt).one();
        Assert.isTrue(tenant.getCode().matches("[A-Z0-9]{5}"), "注册应生成五位编码");
    }

    @Test
    public void CRUDTest() {

        //add
        Tenant o = new Tenant();
        o.setName(txt);
        o.setStatus("ACTIVE");
        o.setCreatedBy(10001L);
        o.setUpdatedBy(10001L);
        o.setCreatedAt(OffsetDateTime.now());
        o.setUpdatedAt(OffsetDateTime.now());
        o.setDeleted(false);
        o.setAppCount(1);
        o.setOrgCount(1);
        o.setUserCount(1);
        o.setIcon(txt);
        service.create(o);
        Assert.notNull(o.getId(), "添加失败");

        String originalCode = o.getCode();
        Assert.isTrue(originalCode.matches("[A-Z0-9]{5}"), "创建应生成五位编码");

        //update
        o.setName(txtNew);
        o.setCode("EDIT0");
        service.updateById(o);

        //get
        o = service.getById(o.getId());
        Assert.notNull(o.getId(), "主键查询失败");
        Assert.isTrue(txtNew.equals(o.getName()), "更新失败");
        Assert.isTrue(originalCode.equals(o.getCode()), "租户编码应在创建时生成且保持稳定");

        //page
        Page<Tenant> page = new Page<>(1, 2, true);
        IPage<Tenant> oPage = service.page(page);
        Assert.isTrue(oPage.getTotal() > 0, "分页查询失败");

        //delete
        SessionContextHolder.bind(new SessionPrincipal(10001L, 101L, "operator", 11L, null, null, null, "{}"));
        try {
            Assert.isTrue(service.softDelete(Set.of(o.getId())), "软删除失败");
            Assert.isTrue(!service.softDelete(Set.of(o.getId())), "重复删除应保留首次删除信息");
        } finally {
            SessionContextHolder.clear();
        }
        Long deletedBy = jdbc.queryForObject(
                "SELECT deleted_by FROM t_tenant WHERE id = ? AND deleted AND deleted_at IS NOT NULL",
                Long.class, o.getId());
        org.junit.jupiter.api.Assertions.assertEquals(11L, deletedBy);
        o = service.getById(o.getId());
        Assert.isNull(o, "删除失败");

    }

}
