package cn.hiauth.server.service;

import cn.hiauth.server.ServerStarter;
import cn.hiauth.server.api.dto.dict.DictPageDto;
import cn.hiauth.server.entity.Dict;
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

import cn.webestar.scms.security.SessionContextHolder;
import cn.webestar.scms.security.SessionPrincipal;
import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 字典
 */
@Slf4j
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = ServerStarter.class)
class DictServiceTests {

    private static final String txt = RandomUtil.randomString("abcdefghigklmn", 5);

    private static final String txtNew = txt + "new";

    @Resource
    private DictService service;

    @AfterEach
    void clearSession() {
        SessionContextHolder.clear();
    }

    @Test
    public void CRUDTest() {

        //add
        Dict o = new Dict();
        o.setTid(10001L);
        o.setSort(1);
        o.setCode(txt);
        o.setPid(0L);
        o.setName(txt);
        o.setValue(txt);
        o.setEnabled(false);
        SessionContextHolder.bind(new SessionPrincipal(10001L, 101L, "creator", 11L, null, null, null, "{}"));
        service.save(o);
        Assert.notNull(o.getId(), "添加失败");

        //update
        var createdAt = service.getById(o.getId()).getCreatedAt();
        SessionContextHolder.bind(new SessionPrincipal(10001L, 102L, "editor", 12L, null, null, null, "{}"));
        o.setCode(txtNew);
        service.updateById(o);

        //get
        o = service.getById(o.getId());
        Assert.notNull(o.getId(), "主键查询失败");
        Assert.isTrue(txtNew.equals(o.getCode()), "更新失败");

        //page
        Page<Dict> page = new Page<>(1, 2, true);
        IPage<Dict> oPage = service.page(page);
        Assert.isTrue(oPage.getTotal() > 0, "分页查询失败");

        //find root
        DictPageDto dto = new DictPageDto();
        dto.setTid(10001L);
        dto.setCode(txtNew);
        oPage = service.pageByPid(page, dto.toQueryWapper());
        Assert.isTrue(oPage.getTotal() > 0, "分页查询失败");

        Dict record = oPage.getRecords().getFirst();
        assertEquals(11L, record.getCreatedBy());
        assertEquals(12L, record.getUpdatedBy());
        assertEquals(createdAt, record.getCreatedAt());
        assertNotNull(record.getUpdatedAt());

        //delete
        service.removeById(o.getId());
        o = service.getById(o.getId());
        Assert.isNull(o, "删除失败");

    }

}
