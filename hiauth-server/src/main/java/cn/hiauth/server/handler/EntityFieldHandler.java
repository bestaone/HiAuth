package cn.hiauth.server.handler;

import cn.webestar.scms.commons.entity.CommonDo;
import cn.webestar.scms.mybatisplus.handler.CommonMetaObjectHandler;
import cn.webestar.scms.security.SessionContextHolder;
import cn.webestar.scms.security.SessionPrincipal;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

/**
 * @author zgs
 */
@Primary
@Component
public class EntityFieldHandler extends CommonMetaObjectHandler {

    public static Long currentUserId() {
        SessionPrincipal principal = SessionContextHolder.current();
        return principal == null ? null : principal.userId();
    }

    @Override
    public void insertFill(MetaObject metaObject) {
        if (metaObject.getOriginalObject() instanceof CommonDo<?> entity) {
            Long userId = currentUserId();
            OffsetDateTime now = OffsetDateTime.now();
            entity.setCreatedBy(userId);
            entity.setUpdatedBy(userId);
            entity.setCreatedAt(now);
            entity.setUpdatedAt(now);
        } else {
            super.insertFill(metaObject);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        if (metaObject.getOriginalObject() instanceof CommonDo<?> entity) {
            entity.setUpdatedBy(currentUserId());
            entity.setUpdatedAt(OffsetDateTime.now());
        } else {
            super.updateFill(metaObject);
        }
    }

}
