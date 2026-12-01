package cn.hiauth.server.entity;

import cn.webestar.scms.commons.entity.CommonDo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

import java.util.Map;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_user", autoResultMap = true)
@Schema(name = "User", description = "租户用户")
public class User extends CommonDo<Long> {

    @TableField("tid")
    @Schema(description = "租户ID")
    private Long tid;

    @TableField("account_id")
    @Schema(description = "登录账号ID")
    private Long accountId;

    @TableField("no")
    @Schema(description = "租户用户号")
    private String no;

    @TableField("name")
    @Schema(description = "姓名")
    private String name;

    @TableField("email")
    @Schema(description = "邮箱")
    private String email;

    @TableField("is_tenant_admin")
    @Schema(description = "是否为租户管理员")
    private Boolean isTenantAdmin;

    @TableField("last_entered_at")
    @Schema(description = "最近进入租户时间")
    private OffsetDateTime lastEnteredAt;

    @Schema(description = "扩展字段")
    @TableField(value = "extend", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> extend;

}
