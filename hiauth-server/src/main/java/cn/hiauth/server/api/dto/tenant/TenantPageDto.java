package cn.hiauth.server.api.dto.tenant;

import cn.hiauth.server.entity.Tenant;
import cn.webestar.scms.commons.api.PageBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class TenantPageDto extends PageBody {

    @Schema(description = "租户编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "租户状态")
    private String status;

    @Override
    public LambdaQueryWrapper<Tenant> toQueryWapper() {
        LambdaQueryWrapper<Tenant> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(code)) {
            queryWrapper.eq(Tenant::getCode, code);
        }
        if (StringUtils.hasText(name)) {
            queryWrapper.like(Tenant::getName, name);
        }
        if (status != null) {
            queryWrapper.eq(Tenant::getStatus, status);
        }
        return queryWrapper;
    }

}
