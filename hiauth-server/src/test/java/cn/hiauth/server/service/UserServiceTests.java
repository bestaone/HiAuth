package cn.hiauth.server.service;

import cn.hiauth.server.ServerStarter;
import cn.hiauth.server.entity.User;
import cn.hiauth.server.api.dto.user.UserCreateDto;
import cn.hiauth.server.api.dto.user.UserUpdateDto;
import org.springframework.jdbc.core.JdbcTemplate;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.OffsetDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 租户用户
 */
@Slf4j
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = ServerStarter.class)
class UserServiceTests {

    private static final String txt = RandomUtil.randomString("abcdefghigklmn", 5);

    private static final String txtNew = txt + "new";

    @Resource
    private UserService service;

    @Resource
    private OrgService orgService;

    @Resource
    private JdbcTemplate jdbc;

    @Test
    void maintainsOrgMembershipWithinTenant() {
        UserCreateDto create = new UserCreateDto();
        create.setTid(10001L);
        create.setAccountId(2131L);
        create.setNo(txt);
        create.setName(txt);
        create.setIsTenantAdmin(false);
        create.setOrgIds(Set.of(10021L));
        Long id = service.create(create).getId();
        assertEquals(Set.of(10021L), orgService.findOrgIdsByUserId(10001L, id));
        assertTrue(orgService.findOrgIdsByUserId(10002L, id).isEmpty());

        UserUpdateDto update = new UserUpdateDto();
        update.setId(id);
        update.setName(txtNew);
        update.setOrgIds(Set.of(10021L, 10022L));
        service.modify(10001L, update);
        assertEquals(10021L, jdbc.queryForObject("SELECT org_id FROM t_org_user WHERE user_id=? AND is_primary", Long.class, id));

        update.setOrgIds(Set.of(10022L));
        service.modify(10001L, update);
        assertFalse(service.del(10002L, Set.of(id)));
        assertEquals(Set.of(10022L), orgService.findOrgIdsByUserId(10001L, id));
        update.setOrgIds(null);
        service.modify(10001L, update);
        assertEquals(10022L, jdbc.queryForObject("SELECT org_id FROM t_org_user WHERE user_id=? AND is_primary", Long.class, id));
        update.setOrgIds(Set.of());
        service.modify(10001L, update);
        assertTrue(orgService.findOrgIdsByUserId(10001L, id).isEmpty());
        assertTrue(service.del(10001L, Set.of(id)));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM t_org_user WHERE user_id = ?", Integer.class, id));
    }

    @Test
    public void CRUDTest() {

        //add
        User o = new User();
        o.setTid(1342L);
        o.setAccountId(2131L);
        o.setNo(txt);
        o.setName(txt);
        o.setEmail(txt);
        o.setCreatedBy(10001L);
        o.setUpdatedBy(10001L);
        o.setCreatedAt(OffsetDateTime.now());
        o.setUpdatedAt(OffsetDateTime.now());
        o.setIsTenantAdmin(false);
        service.save(o);
        Assert.notNull(o.getId(), "添加失败");

        //update
        o.setNo(txtNew);
        service.updateById(o);

        //get
        o = service.getById(o.getId());
        Assert.notNull(o.getId(), "主键查询失败");
        Assert.isTrue(txtNew.equals(o.getNo()), "更新失败");

        //page
        Page<User> page = new Page<>(1, 2, true);
        IPage<User> oPage = service.page(page);
        Assert.isTrue(oPage.getTotal() > 0, "分页查询失败");

        //delete
        service.removeById(o.getId());
        o = service.getById(o.getId());
        Assert.isNull(o, "删除失败");

    }

}
