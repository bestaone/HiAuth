package cn.hiauth.server.entity;

import cn.webestar.scms.commons.entity.BasicDo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_sys_log", autoResultMap = true)
@Schema(name = "SysLog", description = "系统日志")
public class SysLog extends BasicDo<Long> {

    @TableField("tid")
    @Schema(description = "tid")
    private Long tid;

    @TableField("actor")
    @Schema(description = "事件触发者")
    private String actor;

    @TableField("actor_ip")
    @Schema(description = "触发者ip")
    private String actorIp;

    @TableField("actor_type")
    @Schema(description = "触发者类型，1：系统，2：租户用户")
    private Integer actorType;

    @TableField("occurred_at")
    @Schema(description = "事件产生时间")
    private OffsetDateTime occurredAt;

    @TableField("event_desc")
    @Schema(description = "事件描述")
    private String eventDesc;

    @TableField("created_at")
    @Schema(description = "创建时间")
    private OffsetDateTime createdAt;

    @TableField("actor_account_id")
    @Schema(description = "事件触发者用户id")
    private Long actorAccountId;

    @TableField("event_type")
    @Schema(description = "事件分类")
    private String eventType;

    @TableField("event_level")
    @Schema(description = "事件等级")
    private Integer eventLevel;

    @TableField("event_result")
    @Schema(description = "事件结果")
    private String eventResult;

    @TableField("source_sys")
    @Schema(description = "事件产生的系统")
    private String sourceSys;

    @TableField("username")
    @Schema(description = "触发者的用户名")
    private String username;

    @TableField("actor_user_id")
    @Schema(description = "触发者租户用户id")
    private Long actorUserId;

    @TableField("source_module")
    @Schema(description = "事件产生的模块")
    private String sourceModule;

}
