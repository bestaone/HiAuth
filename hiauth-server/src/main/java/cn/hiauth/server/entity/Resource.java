package cn.hiauth.server.entity;

import cn.hiauth.server.entity.bo.ResourceAction;
import cn.webestar.scms.commons.entity.BasicDo;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_resource", autoResultMap = true)
@Schema(name = "Resource", description = "系统资源")
public class Resource extends BasicDo<Long> {

    @TableField(updateStrategy = FieldStrategy.NEVER)
    private Long tid;

    @TableField(value = "app_id", updateStrategy = FieldStrategy.NEVER)
    @Schema(description = "应用id")
    private Long appId;

    @TableField(value = "pid", updateStrategy = FieldStrategy.ALWAYS)
    @Schema(description = "父节点")
    private Long pid;

    @TableField("sort")
    @Schema(description = "排序")
    private Integer sort;

    @TableField("name")
    @Schema(description = "名称")
    private String name;

    @TableField("type")
    @Schema(description = "资源类型 MENU 或 DP")
    private String type;

    @TableField(value = "permission", updateStrategy = FieldStrategy.ALWAYS)
    @Schema(description = "编码")
    private String permission;

    @TableField("path")
    @Schema(description = "URL")
    private String path;

    @TableField("api")
    @Schema(description = "api")
    private String api;

    @TableField("icon")
    @Schema(description = "图标")
    private String icon;

    @TableField(value = "actions", typeHandler = JacksonTypeHandler.class)
    private List<ResourceAction> actions;

    @TableField("visible")
    @Schema(description = "是否显示")
    private Boolean visible;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private OffsetDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.ALWAYS, update = "statement_timestamp()")
    private OffsetDateTime updatedAt;

    @TableField("remark")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "扩展字段")
    @TableField(value = "extend", typeHandler = JacksonTypeHandler.class)
    private Map<String, ?> extend;

}
