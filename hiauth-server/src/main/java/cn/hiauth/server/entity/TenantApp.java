package cn.hiauth.server.entity;

import cn.webestar.scms.commons.entity.BasicDo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_tenant_app", autoResultMap = true)
@Schema(name = "TenantApp", description = "租户应用关联")
public class TenantApp extends BasicDo<Long> {

    @TableField("tid")
    @Schema(description = "租户id")
    private Long tenantId;

    @TableField("app_id")
    @Schema(description = "应用id")
    private Long appId;

}
