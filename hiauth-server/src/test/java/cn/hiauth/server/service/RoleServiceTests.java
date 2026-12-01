package cn.hiauth.server.service;

import cn.hiauth.server.ServerStarter;
import cn.hiauth.server.api.dto.role.RoleAuthDto;
import java.util.List;
import java.util.Map;
import java.util.Set;
import cn.hiauth.server.entity.Role;
import cn.hiauth.server.entity.bo.ResourceAction;
import cn.hutool.core.util.RandomUtil;
import cn.webestar.scms.commons.CommonException;
import cn.webestar.scms.security.SessionContextHolder;
import cn.webestar.scms.security.SessionPrincipal;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 角色
 */
@Slf4j
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = ServerStarter.class)
class RoleServiceTests {

    private static final String txt = RandomUtil.randomString("abcdefghigklmn", 5);

    private static final String txtNew = txt + "new";

    @Resource
    private RoleService service;

    @Resource
    private ResourceService resourceService;

    @Test
    void replacesAndClearsUserRoles() {
        service.setUserRole(10001L, Set.of(10002L));
        assertEquals(List.of(10002L), service.findByUserId(10001L).stream().map(Role::getId).toList());
        service.setUserRole(10001L, Set.of());
        assertEquals(List.of(), service.findByUserId(10001L));
    }

    @Test
    void savesPreservesAndClearsResourceActions() {
        SessionContextHolder.bind(new SessionPrincipal(10001L, 101L, "admin", 11L, null, null, null, "{}"));
        try {
            var resource = resourceService.getById(12110000L);
            resource.setExtend(Map.of("label", "系统管理"));
            resource.setActions(List.of(new ResourceAction("创建", "create"), new ResourceAction("列表", "list")));
            resourceService.updateById(resource);
            RoleAuthDto dto = new RoleAuthDto();
            dto.setRoleId(10001L);
            dto.setAppId(10012L);
            dto.setResourceIds(Set.of(12110000L));
            dto.setActions(Map.of(12110000L, List.of("create", "list")));
            service.auth(dto);
            var granted = resourceService.findByAppIdAndRoleIds(10012L, Set.of(10001L)).getFirst();
            assertEquals(Map.of("label", "系统管理"), granted.getExtend());
            assertEquals("xtgl", granted.getPermission());
            assertEquals("/xtgl", granted.getPath());
            assertEquals("/api/xtgl/*", granted.getApi());
            assertEquals("create", granted.getActions().getFirst().code());
            resource.setActions(List.of());
            assertThrows(CommonException.class, () -> resourceService.updateById(resource));
            dto.setActions(Map.of(12110000L, List.of("unknown")));
            service.auth(dto);
            resourceService.updateById(resource);
            dto.setActions(null);
            service.auth(dto);
            assertEquals(Map.of(12110000L, List.of("unknown")), service.findActions(10001L, 10012L));
            dto.setActions(Map.of(12110000L, List.of()));
            service.auth(dto);
            assertEquals(List.of(), service.findActions(10001L, 10012L).get(12110000L));
        } finally {
            SessionContextHolder.clear();
        }
    }

    @Test
    void recordsMemberAndPreservesCreationAcrossUpdates() {
        Role role = new Role();
        role.setTid(10001L);
        role.setName(txt);
        try {
            SessionContextHolder.bind(new SessionPrincipal(10001L, 101L, "creator", 11L, null, null, null, "{}"));
            service.save(role);
            Role created = service.getById(role.getId());
            assertEquals(11L, created.getCreatedBy());
            assertEquals(11L, created.getUpdatedBy());
            assertEquals(created.getCreatedAt(), created.getUpdatedAt());

            SessionContextHolder.bind(new SessionPrincipal(10001L, 102L, "editor", 12L, null, null, null, "{}"));
            role.setCreatedBy(99L);
            role.setCreatedAt(OffsetDateTime.now().minusYears(1));
            role.setName(txtNew);
            service.updateById(role);
            Role edited = service.getById(role.getId());
            assertEquals(11L, edited.getCreatedBy());
            assertEquals(created.getCreatedAt(), edited.getCreatedAt());
            assertEquals(12L, edited.getUpdatedBy());

            SessionContextHolder.bind(new SessionPrincipal(null, 103L, "platform", null, null, null, null, "{}"));
            service.updateById(role);
            assertNull(service.getById(role.getId()).getUpdatedBy());
        } finally {
            SessionContextHolder.clear();
        }
    }

    @Test
    public void CRUDTest() {

        //add
        Role o = new Role();
        o.setTid(10001L);
        o.setName(txt);
        o.setDescription(txt);
        o.setCreatedBy(10001L);
        o.setUpdatedBy(10001L);
        o.setCreatedAt(OffsetDateTime.now());
        o.setUpdatedAt(OffsetDateTime.now());
        o.setEnabled(false);
        service.save(o);
        Assert.notNull(o.getId(), "添加失败");

        //update
        o.setName(txtNew);
        service.updateById(o);

        //get
        o = service.getById(o.getId());
        Assert.notNull(o.getId(), "主键查询失败");
        Assert.isTrue(txtNew.equals(o.getName()), "更新失败");

        //page
        Page<Role> page = new Page<>(1, 2, true);
        IPage<Role> oPage = service.page(page);
        Assert.isTrue(oPage.getTotal() > 0, "分页查询失败");

        //delete
        service.removeById(o.getId());
        o = service.getById(o.getId());
        Assert.isNull(o, "删除失败");

    }

}
