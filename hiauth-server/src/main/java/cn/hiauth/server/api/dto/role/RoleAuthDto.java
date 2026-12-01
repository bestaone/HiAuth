package cn.hiauth.server.api.dto.role;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import java.util.List;
import java.util.Set;

@Data
public class RoleAuthDto {

    @Schema(description = "应用id")
    @NotNull(message = "不能为NULL")
    private Long appId;

    @Schema(description = "角色id")
    @NotNull(message = "不能为NULL")
    private Long roleId;

    @Schema(description = "资源id")
    private Set<Long> resourceIds;

    @Schema(description = "资源 ID 对应的操作编码，省略某资源表示保留原值，空列表表示清空")
    private Map<Long, @NotNull List<@NotBlank String>> actions;

}
