package cn.hiauth.client.resource;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * @author zgs
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({HiAuthClientResourceProperties.class})
public class HiAuthClientResourceAutoConfig {


}
