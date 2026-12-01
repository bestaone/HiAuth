package cn.hiauth.server.controller.tenantspace;

import cn.hiauth.server.api.dto.dict.DictCreateDto;
import cn.hiauth.server.api.dto.dict.DictLimitDto;
import cn.hiauth.server.api.dto.dict.DictPageDto;
import cn.hiauth.server.api.dto.dict.DictUpdateDto;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.Dict;
import cn.hiauth.server.service.DictService;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.R;
import cn.webestar.scms.commons.SysCode;
import cn.webestar.scms.commons.api.PageVo;
import cn.webestar.scms.security.SessionContextHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Validated
@ResourceApi
@RestController
@RequestMapping("/api/tenantSpace/dictMgr")
public class DictMgrController {

    @Autowired
    private DictService dictService;

    @PostMapping("/page")
    public R<PageVo<Dict>> page(@RequestBody @Valid DictPageDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        Page<Dict> p = new Page<>(dto.getPageNum(), dto.getPageSize(), true);
        LambdaQueryWrapper<Dict> qw = dto.toQueryWapper();
        qw.orderByAsc(Dict::getSort);
        qw.orderByDesc(Dict::getCreatedAt);
        IPage<Dict> page = dictService.pageByPid(p, qw);
        return R.ok(new PageVo<>(page));
    }

    @PostMapping("/findById")
    public R<Dict> findById(@RequestParam("id") Long id) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Dict o = dictService.getById(id);
        return R.ok(o);
    }

    @PostMapping("/create")
    public R<Dict> create(@RequestBody @Valid DictCreateDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Dict dict = dto.toDo();
        dict.setTid(tid);
        dictService.save(dict);
        return R.ok(dict);
    }

    @PostMapping("/update")
    public R<Dict> update(@RequestBody @Valid DictUpdateDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Dict o = dto.toDo();
        dictService.updateById(o);
        return R.ok(dictService.getById(o.getId()));
    }

    @PostMapping("/delete")
    public R<Boolean> delete(@RequestBody Map<String, Set<Long>> map) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        Set<Long> ids = map.get("ids");
        int childCount = dictService.childCount(ids);
        Assert.isTrue(childCount == 0, SysCode.biz(2), "有子级数据，不能删除");
        boolean b = dictService.removeByIds(ids);
        return R.ok(b);
    }

    @PostMapping("/findSubDict")
    public R<List<Dict>> findSubDict(@RequestBody @Valid DictLimitDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        Page<Dict> p = new Page<>(dto.getOffset(), dto.getLimit(), true);
        LambdaQueryWrapper<Dict> qw = dto.toQueryWapper();
        qw.orderByAsc(Dict::getSort);
        qw.orderByDesc(Dict::getCreatedAt);
        IPage<Dict> page = dictService.pageByPid(p, qw);
        return R.ok(page.getRecords());
    }

    @PostMapping("/findDict")
    public R<List<Dict>> findDict(@RequestBody @Valid DictLimitDto dto) {
        Long tid = SessionContextHolder.getTenantId();
        Assert.notNull(tid, SysCode.biz(1), "未登录租户空间");
        dto.setTid(tid);
        List<Dict> list = dictService.list(dto.toQueryWapper());
        return R.ok(list);
    }

}
