package cn.hiauth.server.api.dto.dict;

import cn.hiauth.server.entity.Dict;
import cn.webestar.scms.commons.api.UpdateBody;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DictUpdateDto extends UpdateBody {

    @Schema(description = "id")
    @NotNull(message = "不能为NULL")
    private Long id;

    @Schema(description = "排序")
    private Integer sort;

    @NotBlank(message = "不能为空")
    @Size(min = 2, max = 50, message = "长度必须在2到50个字符之间")
    @Schema(description = "编码")
    private String code;

    @Schema(description = "父节点ID")
    private Long pid;

    @Schema(description = "启用/禁用")
    private Boolean enabled;

    @NotBlank(message = "不能为空")
    @Size(min = 2, max = 20, message = "长度必须在2到20个字符之间")
    @Schema(description = "名称")
    private String name;

    @NotBlank(message = "不能为空")
    @Size(min = 1, max = 200, message = "长度必须在2到200个字符之间")
    @Schema(description = "值")
    private String value;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public Dict toDo() {
        Dict o = new Dict();
        o.setId(id);
        o.setSort(sort);
        o.setCode(code);
        o.setPid(pid);
        o.setName(name);
        o.setEnabled(enabled);
        o.setValue(value);
        return o;
    }


}
