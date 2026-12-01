package cn.hiauth.client.session;

import cn.hiauth.client.*;
import cn.webestar.scms.commons.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/")
public class HiAuthClientSessionController {

    @Autowired(required = false)
    private SecurityService securityService;

    @ResponseBody
    @GetMapping(value = "/api/common/user/info")
    public R<UserinfoVo> userInfo() {
        Authentication auth = SessionContextHolder.getContext().getAuth();
        return R.ok(UserinfoVo.toVo(auth));
    }

    @ResponseBody
    @PostMapping(value = "/api/common/myTenants")
    public R<List<SecurityTenant>> myTenants() {
        Authentication auth = SessionContextHolder.getContext().getAuth();
        List<SecurityTenant> tenants = securityService.loadTenants(auth.getAccountId());
        return R.ok(tenants);
    }

    @ResponseBody
    @PostMapping(value = "/api/common/switchTenant")
    public R<Boolean> switchTenant(@RequestParam(name = "tid", required = false) Long tid) {
        return R.ok(securityService.switchTenant(tid));
    }

}
