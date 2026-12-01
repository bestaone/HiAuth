package cn.hiauth.server.api.dto.tenant;

import cn.hiauth.server.entity.Tenant;
import cn.webestar.scms.commons.api.CreateBody;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "TenantCreateDto")
public class TenantCreateDto extends CreateBody {

    @Schema(description = "租户编码，留空时自动生成")
    @Pattern(regexp = "[A-Za-z0-9]{5}", message = "租户编码须为 5 位英文字母或数字")
    private String code;

    @Schema(description = "名称")
    @NotBlank(message = "不能为空")
    @Size(min = 2, max = 20, message = "长度必须在2到20个字符之间")
    private String name;

    @Schema(description = "租户状态")
    @NotNull(message = "不能为NULL")
    @Pattern(regexp = "TRIAL|ACTIVE|SUSPENDED|CANCELLED")
    private String status;

    @Override
    public Tenant toDo() {
        Tenant o = new Tenant();
        o.setCode(code);
        o.setName(name);
        o.setAppCount(0);
        o.setOrgCount(0);
        o.setUserCount(0);
        o.setStatus(status);
        o.setDeleted(false);
        return o;
    }

}
