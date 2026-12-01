package cn.hiauth.server.controller.adminspace;

import cn.hiauth.server.api.dto.account.AccountCreateDto;
import cn.hiauth.server.api.dto.account.AccountPageDto;
import cn.hiauth.server.api.dto.account.AccountUpdateDto;
import cn.hiauth.server.api.vo.AccountVo;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.Account;
import cn.hiauth.server.service.AccountService;
import cn.webestar.scms.commons.R;
import cn.webestar.scms.commons.api.PageVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@Slf4j
@Validated
@ResourceApi
@RestController
@RequestMapping("/api/adminSpace/accountMgr")
public class AccountMgrController {

    private static String DEFAULT_PWD = "123456";

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountService accountService;

    @PostMapping("/page")
    public R<PageVo<AccountVo>> page(@RequestBody @Valid AccountPageDto dto) {
        Page<Account> p = new Page<>(dto.getPageNum(), dto.getPageSize(), true);
        LambdaQueryWrapper<Account> qw = dto.toQueryWapper();
        qw.orderByDesc(Account::getCreatedAt);
        IPage<Account> page = accountService.page(p, qw);
        PageVo<AccountVo> pageVo = AccountVo.toPageVo(page);
        return R.ok(pageVo);
    }

    @PostMapping("/findById")
    public R<AccountVo> findById(@RequestParam("id") Long id) {
        Account o = accountService.getById(id);
        return R.ok(AccountVo.convert(o));
    }

    @PostMapping("/create")
    public R<AccountVo> create(@RequestBody @Valid AccountCreateDto body) {
        Account o = body.toDo();
        o.setPwd(passwordEncoder.encode(DEFAULT_PWD));
        accountService.save(o);
        return R.ok(AccountVo.convert(o));
    }

    @PostMapping("/update")
    public R<AccountVo> update(@RequestBody @Valid AccountUpdateDto body) {
        Account o = body.toDo();
        accountService.updateById(o);
        return R.ok(AccountVo.convert(o));
    }

    @PostMapping("/delete")
    public R<Boolean> delete(@RequestBody Map<String, Set<Long>> map) {
        Set<Long> ids = map.get("ids");
        boolean b = accountService.removeByIds(ids);
        return R.ok(b);
    }

}
