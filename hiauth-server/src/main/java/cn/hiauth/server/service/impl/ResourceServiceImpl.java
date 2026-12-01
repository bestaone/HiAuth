package cn.hiauth.server.service.impl;

import cn.hiauth.server.api.dto.resource.FindResourceIdsByRoleAndAppDto;
import cn.hiauth.server.api.vo.CommonTreeNodeVo;
import cn.hiauth.server.entity.App;
import cn.hiauth.server.entity.Resource;
import cn.hiauth.server.entity.bo.ResourceAction;
import cn.hiauth.server.entity.RoleResource;
import cn.hiauth.server.mapper.AppMapper;
import cn.hiauth.server.mapper.ResourceMapper;
import cn.hiauth.server.mapper.RoleResourceMapper;
import cn.hiauth.server.mapper.TenantAppMapper;
import cn.hiauth.server.service.ResourceService;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.SysCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 系统资源
 */
@Service
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, Resource> implements ResourceService {

    @Autowired
    private TenantAppMapper tenantAppMapper;

    @Autowired
    private AppMapper appMapper;

    @Autowired
    private RoleResourceMapper roleResourceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(Resource resource) {
        App app = appMapper.selectOne(new LambdaQueryWrapper<App>()
                .select(App::getId, App::getTid)
                .eq(App::getId, resource.getAppId()).last("FOR SHARE"));
        Assert.notNull(app, SysCode.biz(1), "应用不存在");
        resource.setTid(app.getTid() == null ? 0L : app.getTid());
        if (resource.getActions() != null) {
            actionCodes(resource.getActions());
        }
        return super.save(resource);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(Resource resource) {
        if (resource.getActions() != null) {
            Set<String> codes = actionCodes(resource.getActions());
            Resource current = lambdaQuery().eq(Resource::getId, resource.getId()).last("FOR UPDATE").one();
            if (current == null) {
                return false;
            }
            Set<String> removedCodes = actionCodes(current.getActions());
            removedCodes.removeAll(codes);
            if (!removedCodes.isEmpty()) {
                List<RoleResource> grants = roleResourceMapper.selectList(new LambdaQueryWrapper<RoleResource>()
                        .select(RoleResource::getActions)
                        .eq(RoleResource::getResourceId, resource.getId()));
                Assert.isTrue(grants.stream().allMatch(grant -> Collections.disjoint(removedCodes, grant.getActions())), SysCode.biz(1), "请先撤销角色已使用的操作编码");
            }
        }
        return super.updateById(resource);
    }

    private static Set<String> actionCodes(List<ResourceAction> actions) {
        Set<String> codes = new HashSet<>();
        for (ResourceAction action : actions) {
            Assert.notNull(action, SysCode.biz(1), "操作名称和编码不能为空");
            Assert.notEmpty(action.name(), SysCode.biz(1), "操作名称和编码不能为空");
            Assert.notEmpty(action.code(), SysCode.biz(1), "操作名称和编码不能为空");
            Assert.isTrue(codes.add(action.code()), SysCode.biz(1), "操作编码必须唯一");
        }
        return codes;
    }

    private static List<CommonTreeNodeVo> buildOrgTree(List<Resource> list) {
        list.sort(Comparator.comparing(Resource::getSort));
        List<CommonTreeNodeVo> vos = new ArrayList<>();
        for (Resource o : list) {
            if (o.getPid() == null) {
                CommonTreeNodeVo vo = CommonTreeNodeVo.convertToVo(o);
                buildChild(vo, list, 1);
                vos.add(vo);
            }
        }
        return vos;
    }

    private static void buildChild(CommonTreeNodeVo parent, List<Resource> list, int depth) {
        if (depth > 10) return;
        if (parent != null && list != null && !list.isEmpty()) {
            list.forEach(o -> {
                if (o.getPid() != null && o.getPid().equals(parent.getId())) {
                    CommonTreeNodeVo child = CommonTreeNodeVo.convertToVo(o);
                    buildChild(child, list, depth + 1);
                    parent.getChildren().add(child);
                }
            });
        }
    }

    @Override
    public List<Resource> findByAppIdAndRoleIds(Long appId, Set<Long> roleIds) {
        return this.getBaseMapper().findByAppIdAndRoleIds(appId, roleIds);
    }

    @Override
    public List<CommonTreeNodeVo> findResourceTree(Long appId) {
        LambdaQueryWrapper<Resource> queryWrapper = new LambdaQueryWrapper<>();
        if (appId != null) {
            queryWrapper.eq(Resource::getAppId, appId);
        }
        List<Resource> orgs = baseMapper.selectList(queryWrapper);
        return buildOrgTree(orgs);
    }

    @Override
    public Set<Long> findResourceIdsByRoleAndApp(FindResourceIdsByRoleAndAppDto dto) {
        LambdaQueryWrapper<RoleResource> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RoleResource::getAppId, dto.getAppId());
        queryWrapper.eq(RoleResource::getRoleId, dto.getRoleId());
        List<RoleResource> list = roleResourceMapper.selectList(queryWrapper);
        if (list == null || list.isEmpty()) {
            return Set.of();
        }
        return list.stream().map(RoleResource::getResourceId).collect(HashSet::new, Set::add, Set::addAll);
    }

}
