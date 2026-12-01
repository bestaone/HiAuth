package cn.hiauth.server.entity;

import cn.webestar.scms.commons.entity.BasicDo;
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
@TableName(value = "t_tenant_log", autoResultMap = true)
@Schema(name = "TenantLog", description = "租户操作日志")
public class TenantLog extends BasicDo<Long> {

    @TableField("tid")
    private Long tid;

    @TableField("operator")
    @Schema(description = "操作人")
    private String operator;

    @TableField("opt_at")
    @Schema(description = "操作时间")
    private OffsetDateTime optAt;

    @TableField("opt_ip")
    @Schema(description = "操作来源IP地址")
    private String optIp;

    @TableField("opt_desc")
    @Schema(description = "操作描述")
    private String optDesc;

    @TableField("opt_type")
    @Schema(description = "操作类型")
    private String optType;

    @TableField("source_sys")
    @Schema(description = "来源系统")
    private String sourceSys;

    @TableField("source_target")
    @Schema(description = "来源页面或模块")
    private String sourceTarget;

    @TableField("source_api")
    @Schema(description = "来源接口")
    private String sourceApi;

    @TableField("level")
    @Schema(description = "日志等级")
    private Integer level;

    @TableField("source_module")
    @Schema(description = "来源模块")
    private String sourceModule;

    @Schema(description = "操作元数据")
    @TableField(value = "metadata", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> metadata;

}
