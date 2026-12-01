package cn.hiauth.server.controller.common;

import cn.hiauth.server.api.dto.resource.ResourceCreateDto;
import cn.hiauth.server.api.dto.resource.ResourcePageDto;
import cn.hiauth.server.api.dto.resource.ResourceUpdateDto;
import cn.hiauth.server.api.dto.resource.FindResourceIdsByRoleAndAppDto;
import cn.hiauth.server.api.vo.CommonTreeNodeVo;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.Resource;
import cn.hiauth.server.service.ResourceService;
import cn.webestar.scms.commons.R;
import cn.webestar.scms.commons.api.PageVo;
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
@RequestMapping("/api/common/resourceMgr")
public class ResourceMgrController {

    @Autowired
    private ResourceService resourceService;

    @PostMapping("/page")
    public R<PageVo<Resource>> page(@RequestBody @Valid ResourcePageDto dto) {
        Page<Resource> p = new Page<>(dto.getPageNum(), dto.getPageSize(), true);
        IPage<Resource> page = resourceService.page(p, dto.toQueryWapper());
        page.getRecords().sort(Comparator.comparing(Resource::getSort));
        return R.ok(new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @PostMapping("/findById")
    public R<Resource> findById(@RequestParam("id") Long id) {
        Resource o = resourceService.getById(id);
        return R.ok(o);
    }

    @PostMapping("/create")
    public R<Resource> create(@RequestBody @Valid ResourceCreateDto body) {
        Resource o = body.toDo();
        resourceService.save(o);
        return R.ok(resourceService.getById(o.getId()));
    }

    @PostMapping("/update")
    public R<Resource> update(@RequestBody @Valid ResourceUpdateDto body) {
        Resource o = body.toDo();
        resourceService.updateById(o);
        return R.ok(resourceService.getById(o.getId()));
    }

    @PostMapping("/delete")
    public R<Boolean> delete(@RequestBody Map<String, Set<Long>> map) {
        Set<Long> ids = map.get("ids");
        boolean b = resourceService.removeByIds(ids);
        return R.ok(b);
    }

    @PostMapping("/tree")
    public R<List<CommonTreeNodeVo>> tree(@RequestParam("appId") Long appId) {
        List<CommonTreeNodeVo> tree = resourceService.findResourceTree(appId);
        return R.ok(tree);
    }

    @PostMapping("/findResourceIdsByRoleAndApp")
    public R<Set<Long>> findResourceIdsByRoleAndApp(@RequestBody @Valid FindResourceIdsByRoleAndAppDto dto) {
        Set<Long> ids = resourceService.findResourceIdsByRoleAndApp(dto);
        return R.ok(ids);
    }

}
