package cn.hiauth.server.service;

import cn.hiauth.server.ServerStarter;
import cn.hiauth.server.entity.Resource;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

/**
 * 系统资源
 */
@Slf4j
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = ServerStarter.class)
class ResourceServiceTests {

    private static final String txt = RandomUtil.randomString("abcdefghigklmn", 5);

    private static final String txtNew = txt + "new";

    @jakarta.annotation.Resource
    private ResourceService service;

    @jakarta.annotation.Resource
    private AppService appService;

    @Test
    public void CRUDTest() {

        //add
        Resource o = new Resource();
        o.setPid(12110000L);
        o.setAppId(10012L);
        o.setPermission(txt);
        o.setPath(txt);
        o.setName(txt);
        o.setType("MENU");
        o.setRemark(txt);
        service.save(o);
        Assert.notNull(o.getId(), "添加失败");

        var createdAt = service.getById(o.getId()).getCreatedAt();

        //update
        o.setPermission(txtNew);
        service.updateById(o);

        //get
        o = service.getById(o.getId());
        Assert.notNull(o.getId(), "主键查询失败");
        Assert.isTrue(o.getTid() == 0 && o.getUpdatedAt().isAfter(createdAt), "资源归属和更新时间");
        Assert.isTrue(txtNew.equals(o.getPermission()), "更新失败");

        var app = appService.getById(10012L);
        app.setTid(987L);
        appService.updateById(app);
        Assert.isTrue(service.getById(o.getId()).getTid() == 987L, "应用变更租户后同步资源归属");

        //page
        Page<Resource> page = new Page<>(1, 2, true);
        IPage<Resource> oPage = service.page(page);
        Assert.isTrue(oPage.getTotal() > 0, "分页查询失败");

        //delete
        service.removeById(o.getId());
        o = service.getById(o.getId());
        Assert.isNull(o, "删除失败");
    }

   /* @Test
    public void findTreeTest() {
        ResourceWithKeywordDto dto = new ResourceWithKeywordDto();
        dto.setTenantId(10001L);
        List<ResourceVo> list = service.findListWithKeyword(dto);
        Assert.isTrue(list.size() > 0,"查询失败");
    }*/

}
