package cn.hiauth.server.api.dto.resource;

import cn.hiauth.server.entity.Resource;
import cn.hiauth.server.entity.bo.ResourceAction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import cn.webestar.scms.commons.api.UpdateBody;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ResourceUpdateDto extends UpdateBody {

    @Schema(description = "id")
    @NotNull(message = "不能为NULL")
    private Long id;

    @Schema(description = "父节点")
    private Long pid;

    @Schema(description = "名称")
    @NotBlank(message = "不能为空")
    @Size(min = 2, max = 20, message = "长度必须在2到20个字符之间")
    private String name;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "编码")
    @NotBlank
    @Size(max = 100)
    private String permission;

    @Schema(description = "URL")
    @Size(max = 100, message = "长度不能超过100")
    private String path;

    @Schema(description = "api")
    @Size(max = 50)
    private String api;

    @Schema(description = "资源类型 MENU 或 DP")
    @NotNull(message = "不能为空")
    @Pattern(regexp = "MENU|DP")
    private String type;

    @Schema(description = "图标")
    @Size(max = 20)
    private String icon;

    @Schema(description = "是否可用")
    private Boolean visible;

    @Schema(description = "动作")
    private List<@NotNull @Valid ResourceAction> actions;

    @Schema(description = "扩展字段")
    private Map<String, ?> extend;

    @Schema(description = "备注")
    @Size(max = 50)
    private String remark;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public Resource toDo() {
        Resource o = new Resource();
        o.setId(id);
        o.setPid(pid);
        o.setName(name);
        o.setSort(sort);
        o.setPermission(permission);
        o.setPath(path);
        o.setApi(api);
        o.setType(type);
        o.setActions(actions);
        o.setVisible(visible);
        o.setIcon(icon);
        o.setRemark(remark);
        o.setExtend(extend);
        return o;
    }


}
