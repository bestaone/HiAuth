package cn.hiauth.server.api.dto.role;

import cn.hiauth.server.entity.Role;
import cn.webestar.scms.commons.api.UpdateBody;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RoleUpdateDto extends UpdateBody {

    @Schema(description = "id")
    @NotNull(message = "不能为NULL")
    private Long id;

    @Schema(description = "名称")
    @NotBlank(message = "不能为空")
    @Size(min = 2, max = 20, message = "长度必须在2到20个字符之间")
    private String name;

    @Schema(description = "备注")
    @Size(max = 100, message = "长度不能超过100")
    private String description;

    @Schema(description = "是否可用")
    @NotNull(message = "不能为NULL")
    private Boolean enabled;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public Role toDo() {
        Role o = new Role();
        o.setId(id);
        o.setName(name);
        o.setDescription(description);
        o.setEnabled(enabled);
        return o;
    }


}
