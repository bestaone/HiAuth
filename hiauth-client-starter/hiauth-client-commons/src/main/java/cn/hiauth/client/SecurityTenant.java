package cn.hiauth.client;

import lombok.Data;

@Data
public class SecurityTenant {

    private Long id;
    private String name;

    public SecurityTenant(Long id, String name) {
        this.id = id;
        this.name = name;
    }

}
