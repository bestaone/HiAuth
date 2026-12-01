package cn.hiauth.client;

import lombok.Data;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zgs
 */
@Data
public class SessionContext implements Serializable {

    private String clientName;
    private String cachePrefix;
    private Integer cacheExpire;
    private String accessToken;
    private String refreshToken;
    private OffsetDateTime expire;
    private Authentication auth;
    private HiAuthToken token;
    private Map<String, String> extend = new HashMap<>();

    public SessionContext(String clientName, String cachePrefix, Integer cacheExpire) {
        this.clientName = clientName;
        this.cachePrefix = cachePrefix;
        this.cacheExpire = cacheExpire;
    }

}
