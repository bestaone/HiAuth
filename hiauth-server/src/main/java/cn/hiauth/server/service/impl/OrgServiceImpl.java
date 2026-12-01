package cn.hiauth.server.service.impl;

import cn.hiauth.server.api.vo.CommonTreeNodeVo;
import cn.hiauth.server.entity.Org;
import cn.hiauth.server.mapper.OrgMapper;
import cn.hiauth.server.service.OrgService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * 部门
 *
 * @author zgs
 */
@Service
public class OrgServiceImpl extends ServiceImpl<OrgMapper, Org> implements OrgService {

    private static List<CommonTreeNodeVo> buildOrgTree(List<Org> list) {
        list.sort(Comparator.comparing(Org::getSort));
        List<CommonTreeNodeVo> vos = new ArrayList<>();
        for (Org o : list) {
            if (o.getPid() == null) {
                CommonTreeNodeVo vo = CommonTreeNodeVo.convertToVo(o);
                buildChild(vo, list, 1);
                vos.add(vo);
            }
        }
        return vos;
    }

    private static void buildChild(CommonTreeNodeVo parent, List<Org> list, int depth) {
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
    public Set<Long> findOrgIdsByUserId(Long tid, Long userId) {
        return baseMapper.findOrgIdsByUserId(tid, userId);
    }

    @Override
    public List<CommonTreeNodeVo> findOrgTree(Long tid) {
        LambdaQueryWrapper<Org> queryWrapper = new LambdaQueryWrapper<>();
        if (tid != null) {
            queryWrapper.eq(Org::getTid, tid);
        }
        List<Org> orgs = baseMapper.selectList(queryWrapper);
        return buildOrgTree(orgs);
    }

}
