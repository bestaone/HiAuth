package cn.hiauth.client;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class Authentication {

    private Long appId;
    private Long tid;
    private Long orgId;
    private Long accountId;
    private Long userId;
    private String name;
    private String username;
    private String phoneNum;
    private String avatarUrl;
    private List<Map<String, String>> authorities;
    private SecurityUser principal;
    private Boolean isTenantAdmin;

}
