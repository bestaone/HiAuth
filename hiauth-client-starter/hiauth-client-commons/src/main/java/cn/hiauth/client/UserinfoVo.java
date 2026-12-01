package cn.hiauth.client;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class UserinfoVo {

    private Long tid;
    private Long orgId;
    private Long appId;
    private Long accountId;
    private Long userId;
    private String name;
    private String username;
    private String phoneNum;
    private String avatarUrl;
    private List<String> authorities;
    private Boolean isTenantAdmin;

    public static UserinfoVo toVo(Authentication auth) {
        UserinfoVo vo = new UserinfoVo();
        vo.setTid(auth.getTid());
        vo.setOrgId(auth.getOrgId());
        vo.setAppId(auth.getAppId());
        vo.setAccountId(auth.getAccountId());
        vo.setUserId(auth.getUserId());
        vo.setName(auth.getName());
        vo.setUsername(auth.getUsername());
        vo.setPhoneNum(auth.getPhoneNum());
        vo.setAvatarUrl(auth.getAvatarUrl());
        if (auth.getAuthorities() != null && !auth.getAuthorities().isEmpty()) {
            vo.setAuthorities(new ArrayList<>());
            auth.getAuthorities().forEach(item -> vo.getAuthorities().add(item.get("code")));
        }
        vo.setIsTenantAdmin(auth.getIsTenantAdmin());
        return vo;
    }

}
