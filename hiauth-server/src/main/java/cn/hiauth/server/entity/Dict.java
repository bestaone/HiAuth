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
@TableName(value = "t_dict", autoResultMap = true)
@Schema(name = "Dict", description = "字典")
public class Dict extends CommonDo<Long> {

    @TableField("tid")
    @Schema(description = "tid")
    private Long tid;

    @TableField("pid")
    @Schema(description = "父节点ID")
    private Long pid;

    @TableField("sort")
    @Schema(description = "排序")
    private Integer sort;

    @TableField("code")
    @Schema(description = "编码")
    private String code;

    @TableField("name")
    @Schema(description = "名称")
    private String name;

    @TableField("value")
    @Schema(description = "值")
    private String value;

    @TableField("has_child")
    @Schema(description = "是否有子节点")
    private Boolean hasChild;

    @TableField("enabled")
    @Schema(description = "是否启用")
    private Boolean enabled;

}
