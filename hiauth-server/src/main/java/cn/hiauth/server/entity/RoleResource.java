package cn.hiauth.server.entity;

import cn.webestar.scms.commons.entity.BasicDo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_role_resource", autoResultMap = true)
@Schema(name = "RoleResource", description = "角色应用资源关联")
public class RoleResource extends BasicDo<Long> {

    @TableField("tid")
    @Schema(description = "租户id")
    private Long tid;

    @TableField("role_id")
    @Schema(description = "角色id")
    private Long roleId;

    @TableField("resource_id")
    @Schema(description = "应用资源id")
    private Long resourceId;

    @TableField("app_id")
    @Schema(description = "应用id")
    private Long appId;

    @TableField(value = "actions", typeHandler = JacksonTypeHandler.class)
    @Schema(description = "已授予的操作编码")
    private List<String> actions;

}
