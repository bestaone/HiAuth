package cn.hiauth.server.api.vo;

import cn.hiauth.server.entity.App;
import cn.hiauth.server.entity.Oauth2RegisteredClient;
import cn.webestar.scms.commons.api.PageVo;
import cn.webestar.scms.commons.entity.BasicDo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jayway.jsonpath.JsonPath;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
public class TenantAppVo extends BasicDo<String> {

    @Schema(description = "租户ID")
    private Long tid;

    @Schema(description = "租户ID")
    private Long appId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "创建时间")
    private OffsetDateTime createdAt;

    @Schema(description = "说明")
    private String remark;


    @Schema(description = "clientId")
    private String clientId;

    @Schema(description = "")
    private String clientSecret;

    @TableField("client_name")
    @Schema(description = "")
    private String clientName;

    @Schema(description = "")
    private String redirectUris;

    @Schema(description = "")
    private String scopes;

    @Schema(description = "token有效期，分钟")
    private Integer accessTokenTimeToLive;

    public static TenantAppVo convert(Oauth2RegisteredClient o, App app) {
        TenantAppVo vo = new TenantAppVo();
        vo.setId(o.getId());
        vo.setTid(o.getTid());
        vo.setAppId(o.getAppId());
        vo.setClientId(o.getClientId());
        if (o.getClientIdIssuedAt() != null) {
            vo.setCreatedAt(o.getClientIdIssuedAt().atZone(ZoneId.systemDefault()).toOffsetDateTime());
        }
//        vo.setClientSecret(o.getClientSecret());
//        if(!StringUtils.isBlank(o.getClientSecret())){
//            vo.setClientSecret("**********");
//        }
        vo.setClientName(o.getClientName());
        vo.setRedirectUris(o.getRedirectUris());
        vo.setScopes(o.getScopes());
        vo.setName(app.getName());
        vo.setIcon(app.getIcon());
        vo.setRemark(app.getRemark());
        try {
            Integer accessTokenTimeToLive = JsonPath.read(o.getTokenSettings(), "$.['settings\\.token\\.access-token-time-to-live'][1]");
            vo.setAccessTokenTimeToLive(accessTokenTimeToLive / 3600);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return vo;
    }

    public static List<TenantAppVo> convert(List<Oauth2RegisteredClient> os, Map<Long, App> apps) {
        List<TenantAppVo> vos = new ArrayList<>();
        os.forEach(i -> {
            App app = apps.get(i.getAppId());
            if (app != null) {
                vos.add(convert(i, app));
            }
        });
        return vos;
    }

    public static PageVo<TenantAppVo> toPageVo(IPage<Oauth2RegisteredClient> page, Map<Long, App> apps) {
        List<TenantAppVo> vos = convert(page.getRecords(), apps);
        PageVo<TenantAppVo> pageVo = new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), vos);
        return pageVo;
    }

}
