package cn.hiauth.server.service;

import cn.hiauth.server.api.vo.CommonTreeNodeVo;
import cn.hiauth.server.entity.Org;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Set;

/**
 * 部门
 */
public interface OrgService extends IService<Org> {

    List<CommonTreeNodeVo> findOrgTree(Long tid);

    Set<Long> findOrgIdsByUserId(Long tid, Long userId);

}
