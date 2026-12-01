package cn.hiauth.server.entity;

import cn.webestar.scms.commons.entity.CommonDo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_role", autoResultMap = true)
@Schema(name = "Role", description = "角色")
public class Role extends CommonDo<Long> {

    @TableField("tid")
    @Schema(description = "tid")
    private Long tid;

    @TableField("name")
    @Schema(description = "名称")
    private String name;

    @TableField("description")
    @Schema(description = "备注")
    private String description;

    @TableField("enabled")
    @Schema(description = "是否可用")
    private Boolean enabled;

}
