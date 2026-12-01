package cn.hiauth.server.api.vo;

import cn.hiauth.server.entity.App;
import cn.hiauth.server.entity.Resource;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TenantResourceTreeNodeVo {

    @Schema(description = "应用id")
    private Long appId;
    @Schema(description = "资源id")
    private Long rid;
    @Schema(description = "1:应用，2：资源")
    private Integer type;
    private String name;
    private List<TenantResourceTreeNodeVo> children = new ArrayList<>();
    ;

    public static TenantResourceTreeNodeVo convertToVo(App o) {
        TenantResourceTreeNodeVo vo = new TenantResourceTreeNodeVo();
        vo.setAppId(o.getId());
        vo.setType(1);
        vo.setName(o.getName());
        return vo;
    }

    public static TenantResourceTreeNodeVo convertToVo(Resource o) {
        TenantResourceTreeNodeVo vo = new TenantResourceTreeNodeVo();
        vo.setAppId(o.getAppId());
        vo.setRid(o.getId());
        vo.setType(2);
        vo.setName(o.getName());
        return vo;
    }

}
