package cn.hiauth.server.api.dto.resource;

import cn.hiauth.server.entity.Resource;
import cn.webestar.scms.commons.api.PageBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class ResourcePageDto extends PageBody {

    @Schema(description = "应用id")
    @NotNull(message = "不能为NULL")
    private Long appId;

    @Schema(description = "父节点")
    private Long pid;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "资源类型 MENU 或 DP")
    private String type;

    @Schema(description = "编码")
    private String permission;

    @Schema(description = "URL")
    private String path;

    @Schema(description = "api")
    private String api;

    @Override
    public LambdaQueryWrapper<Resource> toQueryWapper() {
        LambdaQueryWrapper<Resource> queryWrapper = new LambdaQueryWrapper<>();
        if (appId != null) {
            queryWrapper.eq(Resource::getAppId, appId);
        }
        if (pid != null) {
            queryWrapper.eq(Resource::getPid, pid);
        }
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Resource::getPermission, keyword)
                    .or().like(Resource::getPath, keyword)
                    .or().like(Resource::getApi, keyword)
                    .or().like(Resource::getName, keyword)
            );
        }
        if (StringUtils.hasText(permission)) {
            queryWrapper.like(Resource::getPermission, permission);
        }
        if (StringUtils.hasText(path)) {
            queryWrapper.like(Resource::getPath, path);
        }
        if (StringUtils.hasText(api)) {
            queryWrapper.like(Resource::getApi, api);
        }
        if (StringUtils.hasText(name)) {
            queryWrapper.like(Resource::getName, name);
        }
        if (type != null) {
            queryWrapper.eq(Resource::getType, type);
        }
        return queryWrapper;
    }

}
