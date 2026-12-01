package cn.hiauth.server.api.dto.app;

import cn.hiauth.server.entity.App;
import cn.webestar.scms.commons.api.LimitBody;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class AppLimitDto extends LimitBody {

    @TableField("tid")
    @Schema(description = "创建应用的企业TID")
    private Long tid;

    @Schema(description = "名称")
    private String name;

    @Override
    public LambdaQueryWrapper<App> toQueryWapper() {
        LambdaQueryWrapper<App> queryWrapper = new LambdaQueryWrapper<>();
        if (tid != null) {
            queryWrapper.eq(App::getTid, tid);
        }
        if (StringUtils.hasText(name)) {
            queryWrapper.eq(App::getName, name);
        }
        queryWrapper.last("OFFSET " + this.getOffset() + " LIMIT " + this.getLimit());
        return queryWrapper;
    }

}
