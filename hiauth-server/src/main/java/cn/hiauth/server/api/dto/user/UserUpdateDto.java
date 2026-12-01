package cn.hiauth.server.api.dto.user;

import cn.hiauth.server.entity.User;
import cn.webestar.scms.commons.api.UpdateBody;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class UserUpdateDto extends UpdateBody {

    @Schema(description = "id")
    @NotNull(message = "不能为NULL")
    private Long id;

    @Schema(description = "用户id")
    private Long accountId;

    @Schema(description = "部门id")
    private Set<Long> orgIds;

    @Schema(description = "租户用户号")
    private String no;

    @Schema(description = "姓名")
    @NotBlank(message = "不能为空")
    @Size(min = 2, max = 10, message = "长度必须在2到10个字符之间")
    private String name;

    @Schema(description = "邮箱")
    @Email
    @Size(min = 5, max = 50, message = "长度必须在5到50个字符之间")
    private String email;

    @Schema(description = "是否为租户管理员")
    @NotNull(message = "不能为NULL")
    private Boolean isTenantAdmin;

    @Schema(description = "角色id")
    private Set<Long> roleIds;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public User toDo() {
        User o = new User();
        o.setId(id);
        o.setAccountId(accountId);
        o.setNo(no);
        o.setName(name);
        o.setEmail(email);
        o.setIsTenantAdmin(isTenantAdmin);
        return o;
    }


}
