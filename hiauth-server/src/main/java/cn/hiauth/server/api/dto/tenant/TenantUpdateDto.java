package cn.hiauth.server.api.dto.tenant;

import cn.hiauth.server.entity.Tenant;
import cn.webestar.scms.commons.api.UpdateBody;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "TenantUpdateDto")
public class TenantUpdateDto extends UpdateBody {

    @Schema(description = "id")
    @NotNull(message = "不能为NULL")
    private Long id;

    @Schema(description = "名称")
    @Size(min = 2, max = 20, message = "长度必须在2到20个字符之间")
    private String name;

    @Schema(description = "租户状态")
    @Pattern(regexp = "TRIAL|ACTIVE|SUSPENDED|CANCELLED")
    private String status;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public Tenant toDo() {
        Tenant o = new Tenant();
        o.setId(id);
        o.setName(name);
        o.setStatus(status);
        return o;
    }

}
