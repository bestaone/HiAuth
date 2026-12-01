package cn.hiauth.server.api.vo;

import cn.hiauth.server.entity.bo.TenantAppInfo;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class IndexTenantAppVo {

    private Long tid;
    private String tenantName;
    private List<TenantAppInfo> apps = new ArrayList<>();

    public static List<IndexTenantAppVo> convert(List<TenantAppInfo> cais) {
        List<IndexTenantAppVo> vos = new ArrayList<>();
        Map<Long, IndexTenantAppVo> map = new HashMap<>();
        if (cais != null && !cais.isEmpty()) {
            cais.forEach(o -> {
                IndexTenantAppVo cai = map.get(o.getTenantId());
                if (cai == null) {
                    cai = new IndexTenantAppVo();
                    cai.setTid(o.getTenantId());
                    cai.setTenantName(o.getTenantName());
                    cai.setApps(new ArrayList<>());
                    map.put(o.getTenantId(), cai);
                }
                cai.getApps().add(o);
            });
        }
        vos = map.values().stream().collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        return vos;
    }

}
