package cn.hiauth.server.service;

import cn.hiauth.server.api.dto.RegisterDto;
import cn.hiauth.server.api.vo.TenantResourceTreeNodeVo;
import cn.hiauth.server.api.vo.IndexTenantAppVo;
import cn.hiauth.server.entity.Tenant;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Set;

/**
 * 租户
 */
public interface TenantService extends IService<Tenant> {

    List<TenantResourceTreeNodeVo> findTenantResourceTree(Long tid);

    boolean softDelete(Set<Long> ids);

    void create(Tenant tenant);

    void register(RegisterDto dto);

    List<IndexTenantAppVo> findIndexTenantAppByAccountId(Long accountId, Long appId);

    void saveTenantAppBatch(Long tid, Set<Long> appIds);

}
