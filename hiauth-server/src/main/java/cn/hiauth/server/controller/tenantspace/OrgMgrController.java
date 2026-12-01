package cn.hiauth.server.controller.tenantspace;

import cn.hiauth.server.api.dto.org.OrgCreateDto;
import cn.hiauth.server.api.dto.org.OrgLimitDto;
import cn.hiauth.server.api.dto.org.OrgPageDto;
import cn.hiauth.server.api.dto.org.OrgUpdateDto;
import cn.hiauth.server.api.vo.CommonTreeNodeVo;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.Org;
import cn.hiauth.server.service.OrgService;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.R;
import cn.webestar.scms.commons.SysCode;
import cn.webestar.scms.commons.api.PageVo;
import cn.webestar.scms.security.SessionContextHolder;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Validated
@ResourceApi
@RestController
@RequestMapping("/api/tenantSpace/orgMgr")
public class OrgMgrController {

    @Autowired
    private OrgService orgService;

    @PostMapping("/page")
    public R<PageVo<Org>> page(@RequestBody @Valid OrgPageDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        Page<Org> p = new Page<>(dto.getPageNum(), dto.getPageSize(), true);
        IPage<Org> page = orgService.page(p, dto.toQueryWapper());
        page.getRecords().sort(Comparator.comparing(Org::getSort));
        return R.ok(new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @PostMapping("/limit")
    public R<List<Org>> limit(@RequestBody @Valid OrgLimitDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        List<Org> list = orgService.list(dto.toQueryWapper());
        return R.ok(list);
    }

    @PostMapping("/findById")
    public R<Org> findById(@RequestParam("id") Long id) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Org o = orgService.getById(id);
        return R.ok(o);
    }

    @PostMapping("/create")
    public R<Org> create(@RequestBody @Valid OrgCreateDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        Org o = dto.toDo();
        orgService.save(o);
        return R.ok(o);
    }

    @PostMapping("/update")
    public R<Org> update(@RequestBody @Valid OrgUpdateDto body) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Org o = body.toDo();
        orgService.updateById(o);
        return R.ok(o);
    }

    @PostMapping("/delete")
    public R<Boolean> delete(@RequestBody Map<String, Set<Long>> map) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Set<Long> ids = map.get("ids");
        boolean b = orgService.removeByIds(ids);
        return R.ok(b);
    }

    @PostMapping("/orgTree")
    public R<List<CommonTreeNodeVo>> orgTree() {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        List<CommonTreeNodeVo> tree = orgService.findOrgTree(tid);
        return R.ok(tree);
    }

}
