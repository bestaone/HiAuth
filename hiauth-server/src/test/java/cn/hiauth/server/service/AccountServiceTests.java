package cn.hiauth.server.service;

import cn.hiauth.server.ServerStarter;
import cn.hiauth.server.entity.Account;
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
import java.util.HashMap;
import java.util.Map;

/**
 * 用户
 */
@Slf4j
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = ServerStarter.class)
class AccountServiceTests {

    private static final String txt = RandomUtil.randomString("abcdefghigklmn", 5);

    private static final String txtNew = txt + "new";

    @Resource
    private AccountService service;

    @Test
    public void CRUDTest() {

        Map<String, Object> map = new HashMap<>();
        map.put("pwdStatus", 0);

        //add
        Account o = new Account();
        o.setName(txt);
        o.setGender(1);
        o.setAvatarUrl(txt);
        o.setPhoneNum(txt);
        o.setUsername(txt);
        o.setPwd(txt);
        o.setStatus(1);
        o.setRegisteredAt(OffsetDateTime.now());
        o.setLastLoginAt(OffsetDateTime.now());
        o.setCreatedBy(10001L);
        o.setUpdatedBy(10001L);
        o.setCreatedAt(OffsetDateTime.now());
        o.setUpdatedAt(OffsetDateTime.now());
        o.setIsSysAdmin(false);
        o.setExtend(map);
        service.save(o);
        Assert.notNull(o.getId(), "添加失败");

        //update
        o.setName(txtNew);
        service.updateById(o);

        //get
        o = service.getById(o.getId());
        Assert.notNull(o.getId(), "主键查询失败");
        Assert.isTrue(txtNew.equals(o.getName()), "更新失败");

        OffsetDateTime auditTime = o.getUpdatedAt();
        String loginIp = "2001:db8::1";
        service.recordLogin(o.getId(), loginIp);
        Account afterLogin = service.getById(o.getId());
        Assert.isTrue(loginIp.equals(afterLogin.getLastLoginIp()), "登录 IP 未记录");
        Assert.isTrue(afterLogin.getLastLoginAt().isAfter(o.getLastLoginAt()), "登录时间未更新");
        Assert.isTrue(auditTime.equals(afterLogin.getUpdatedAt()), "登录不应覆盖业务更新时间");

        //page
        Page<Account> page = new Page<>(1, 2, true);
        IPage<Account> oPage = service.page(page);
        Assert.isTrue(oPage.getTotal() > 0, "分页查询失败");

        //delete
        service.removeById(o.getId());
        o = service.getById(o.getId());
        Assert.isNull(o, "删除失败");

    }

}
