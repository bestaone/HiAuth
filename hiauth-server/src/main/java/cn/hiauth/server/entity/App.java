package cn.hiauth.server.entity;

import cn.webestar.scms.commons.entity.CommonDo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Map;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_app", autoResultMap = true)
@Schema(name = "App", description = "应用")
public class App extends CommonDo<Long> {

    @TableField("tid")
    @Schema(description = "创建应用的企业TID")
    private Long tid;

    @TableField("name")
    @Schema(description = "名称")
    private String name;

    @TableField("icon")
    @Schema(description = "图标")
    private String icon;

    @TableField("home")
    @Schema(description = "主页")
    private String home;

    @TableField("remark")
    @Schema(description = "说明")
    private String remark;

    @Schema(description = "扩展字段")
    @TableField(value = "extend", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> extend;

}
