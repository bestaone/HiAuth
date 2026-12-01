package cn.hiauth.server.service;

import cn.hiauth.server.api.dto.resource.FindResourceIdsByRoleAndAppDto;
import cn.hiauth.server.api.vo.CommonTreeNodeVo;
import cn.hiauth.server.entity.Resource;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Set;

/**
 * 系统资源
 */
public interface ResourceService extends IService<Resource> {

    List<Resource> findByAppIdAndRoleIds(Long appId, Set<Long> roleIds);

    List<CommonTreeNodeVo> findResourceTree(Long appId);

    Set<Long> findResourceIdsByRoleAndApp(FindResourceIdsByRoleAndAppDto dto);

}
