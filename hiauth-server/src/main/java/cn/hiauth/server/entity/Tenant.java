package cn.hiauth.server.entity;

import cn.webestar.scms.commons.entity.CommonDo;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_tenant", autoResultMap = true)
@Schema(name = "Tenant", description = "租户")
public class Tenant extends CommonDo<Long> {

    @TableField("name")
    @Schema(description = "名称")
    private String name;

    @TableField("icon")
    @Schema(description = "图标")
    private String icon;

    @TableField(value = "code", updateStrategy = FieldStrategy.NEVER)
    @Schema(description = "租户编码")
    private String code;

    @TableField("app_count")
    @Schema(description = "应用数")
    private Integer appCount;

    @TableField("org_count")
    @Schema(description = "部门数")
    private Integer orgCount;

    @TableField("user_count")
    @Schema(description = "租户用户数")
    private Integer userCount;

    @TableField("deleted_by")
    @Schema(description = "删除人（租户成员 ID）")
    private Long deletedBy;

    @TableField("deleted_at")
    @Schema(description = "删除时间")
    private OffsetDateTime deletedAt;

    @TableLogic(value = "false", delval = "true")
    @TableField("deleted")
    @Schema(description = "是否已删除")
    private Boolean deleted;

    @TableField("status")
    @Schema(description = "租户状态")
    private String status;

}
