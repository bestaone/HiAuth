package cn.hiauth.server.entity;

import cn.webestar.scms.commons.entity.CommonDo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
@TableName(value = "t_account", autoResultMap = true)
@Schema(name = "Account", description = "用户")
public class Account extends CommonDo<Long> {

    @TableField("name")
    @Schema(description = "名称")
    private String name;

    @TableField("gender")
    @Schema(description = "性别，0：未知，1：男，2：女")
    private Integer gender;

    @TableField("avatar_url")
    @Schema(description = "头像")
    private String avatarUrl;

    @TableField("phone_num")
    @Schema(description = "手机号码")
    private String phoneNum;

    @TableField("username")
    @Schema(description = "用户名")
    private String username;

    @TableField("pwd")
    @Schema(description = "密码")
    private String pwd;

    @TableField("registered_at")
    @Schema(description = "注册时间")
    private OffsetDateTime registeredAt;

    @TableField("is_sys_admin")
    @Schema(description = "是否为系统管理员")
    private Boolean isSysAdmin;

    @TableField("wx_openid")
    @Schema(description = "微信openid")
    private String wxOpenid;

    @TableField("wx_unionid")
    @Schema(description = "微信unionid")
    private String wxUnionid;

    @TableField("wxmp_openid")
    @Schema(description = "微信小程序openid")
    private String wxmpOpenid;

    @JsonIgnore
    @TableField("last_login_ip")
    @Schema(description = "最近登录 IP")
    private String lastLoginIp;

    @TableField("last_login_at")
    @Schema(description = "最后登录时间")
    private OffsetDateTime lastLoginAt;

    @TableField("status")
    @Schema(description = "状态，0：禁用，1：启用")
    private Integer status;

    @Schema(description = "扩展字段")
    @TableField(value = "extend", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> extend;

}
