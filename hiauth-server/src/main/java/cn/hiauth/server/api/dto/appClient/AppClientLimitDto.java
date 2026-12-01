package cn.hiauth.server.api.dto.appClient;

import cn.webestar.scms.commons.api.LimitBody;
import cn.webestar.scms.commons.entity.Entity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class AppClientLimitDto extends LimitBody<Entity> {

    @Schema(description = "租户id")
    private Long tid;

    @Schema(description = "名称")
    private String name;

    @Override
    public LambdaQueryWrapper<Entity> toQueryWapper() {
        return null;
    }

}
