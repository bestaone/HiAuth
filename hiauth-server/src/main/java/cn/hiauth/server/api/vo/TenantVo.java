package cn.hiauth.server.api.vo;

import cn.hiauth.server.entity.Tenant;
import cn.webestar.scms.commons.api.PageVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TenantVo {

    private Long id;
    private String code;
    private String name;
    private String icon;
    private Integer orgCount;
    private Integer userCount;
    private Integer appCount;
    private String status;

    public static TenantVo convert(Tenant tenant) {
        TenantVo vo = new TenantVo();
        vo.setId(tenant.getId());
        vo.setCode(tenant.getCode());
        vo.setName(tenant.getName());
        vo.setIcon(tenant.getIcon());
        vo.setAppCount(tenant.getAppCount());
        vo.setOrgCount(tenant.getOrgCount());
        vo.setUserCount(tenant.getUserCount());
        vo.setStatus(tenant.getStatus());
        return vo;
    }

    public static List<TenantVo> convert(List<Tenant> tenants) {
        List<TenantVo> tenantVos = new ArrayList<>();
        tenants.forEach(i -> tenantVos.add(convert(i)));
        return tenantVos;
    }

    public static PageVo<TenantVo> toPageVo(IPage<Tenant> page) {
        List<TenantVo> vos = convert(page.getRecords());
        PageVo<TenantVo> pageVo = new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), vos);
        return pageVo;
    }
}
