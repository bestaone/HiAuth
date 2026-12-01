package cn.hiauth.server.api.vo;

import cn.hiauth.server.entity.User;
import cn.hiauth.server.utils.DateTimeUtils;
import cn.webestar.scms.commons.api.PageVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Data
public class UserVo {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "租户ID")
    private Long tid;

    @Schema(description = "用户id")
    private Long accountId;

    @Schema(description = "租户用户号")
    private String no;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "创建时间")
    private String createdAt;

    @Schema(description = "是否为租户管理员")
    private Boolean isTenantAdmin;

    @Schema(description = "所属部门")
    private Set<Long> orgIds;

    @Schema(description = "角色")
    private Set<Long> roleIds;

    public static UserVo convert(User o, Set<Long> orgIds, Set<Long> roleIds) {
        UserVo vo = new UserVo();
        vo.setId(o.getId());
        vo.setTid(o.getTid());
        vo.setAccountId(o.getAccountId());
        vo.setNo(o.getNo());
        vo.setName(o.getName());
        vo.setEmail(o.getEmail());
        vo.setCreatedAt(DateTimeUtils.format(o.getCreatedAt()));
        vo.setIsTenantAdmin(o.getIsTenantAdmin());
        vo.setOrgIds(orgIds);
        vo.setRoleIds(roleIds);
        return vo;
    }

    public static List<UserVo> convert(List<User> os) {
        List<UserVo> vos = new ArrayList<>();
        os.forEach(i -> vos.add(convert(i, null, null)));
        return vos;
    }

    public static PageVo<UserVo> toPageVo(IPage<User> page) {
        List<UserVo> vos = convert(page.getRecords());
        PageVo<UserVo> pageVo = new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), vos);
        return pageVo;
    }

}
