package cn.hiauth.server.api.vo;

import cn.hiauth.server.entity.Account;
import cn.webestar.scms.commons.api.PageVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class AccountVo {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号码")
    private String phoneNum;

    @Schema(description = "性别，0：未知，1：男，2：女")
    private Integer gender;

    @Schema(description = "状态，0：禁用，1：启用")
    private Integer status;

    @Schema(description = "注册时间")
    private OffsetDateTime registeredAt;

    @Schema(description = "最后登录时间")
    private OffsetDateTime lastLoginAt;

    @Schema(description = "最近登录 IP")
    private String lastLoginIp;

    @Schema(description = "是否为系统管理员")
    private Integer isSysAdmin;

    public static AccountVo convert(Account o) {
        AccountVo vo = new AccountVo();
        vo.setId(o.getId());
        vo.setName(o.getName());
        vo.setAvatar(o.getAvatarUrl());
        vo.setUsername(o.getUsername());
        vo.setPhoneNum(o.getPhoneNum());
        vo.setGender(o.getGender());
        vo.setStatus(o.getStatus());
        vo.setRegisteredAt(o.getRegisteredAt());
        vo.setLastLoginAt(o.getLastLoginAt());
        vo.setLastLoginIp(o.getLastLoginIp());
        if (o.getIsSysAdmin() != null && o.getIsSysAdmin()) {
            vo.setIsSysAdmin(1);
        } else {
            vo.setIsSysAdmin(0);
        }
        return vo;
    }

    public static List<AccountVo> convert(List<Account> os) {
        List<AccountVo> vos = new ArrayList<>();
        os.forEach(i -> vos.add(convert(i)));
        return vos;
    }

    public static PageVo<AccountVo> toPageVo(IPage<Account> page) {
        List<AccountVo> vos = convert(page.getRecords());
        PageVo<AccountVo> pageVo = new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), vos);
        return pageVo;
    }

}
