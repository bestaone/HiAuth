package cn.hiauth.server.api.dto;

import cn.hiauth.server.entity.Tenant;
import cn.hiauth.server.entity.Account;
import cn.hiauth.server.utils.Constant;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class RegisterDto {

    @Size(min = 2, max = 20, message = "长度必须在2到30个字符之间")
    @Schema(description = "租户名称")
    private String tenantName;

    @Size(min = 5, max = 20, message = "长度必须在2到20个字符之间")
    @Schema(description = "用户名")
    private String username;

    @Size(min = 5, max = 20, message = "长度必须在5到20个字符之间")
    @Schema(description = "密码")
    private String password;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号码格式不正确")
    @Schema(description = "手机号码")
    private String phoneNum;

    @Size(min = 3, max = 6, message = "长度必须在3到6个字符之间")
    @Schema(description = "短信验证码")
    private String smsCode;

    public Tenant toTenant() {
        Tenant tenant = new Tenant();
        tenant.setName(tenantName);
        tenant.setStatus("ACTIVE");
        return tenant;
    }

    public Account toAccount() {
        Account account = new Account();
        account.setName(username);
        account.setUsername(username);
        account.setPhoneNum(phoneNum);
        account.setPwd(password);
        account.setAvatarUrl(Constant.ACCOUNT_DEFAULT_AVATAR);
        account.setIsSysAdmin(false);
        account.setStatus(1);
        account.setRegisteredAt(OffsetDateTime.now());
        return account;
    }

}
