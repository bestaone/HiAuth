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
@TableName(value = "t_org", autoResultMap = true)
@Schema(name = "Org", description = "部门")
public class Org extends CommonDo<Long> {

    @TableField("tid")
    @Schema(description = "租户id")
    private Long tid;

    @TableField("pid")
    @Schema(description = "父部门")
    private Long pid;

    @TableField("sort")
    @Schema(description = "排序号")
    private Integer sort;

    @TableField("code")
    @Schema(description = "部门编码")
    private String code;

    @TableField("name")
    @Schema(description = "部门名称")
    private String name;

    @TableField("status")
    @Schema(description = "状态，0：禁用，1：启用")
    private Integer status;

    @TableField("remark")
    @Schema(description = "备注")
    private String remark;

}
