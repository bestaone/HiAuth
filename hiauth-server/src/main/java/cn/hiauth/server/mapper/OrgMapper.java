package cn.hiauth.server.mapper;

import cn.hiauth.server.entity.Org;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 部门
 */
@Mapper
public interface OrgMapper extends BaseMapper<Org> {

    @Select("""
                SELECT O.org_id FROM t_org_user O
                JOIN t_user u ON u.id = O.user_id
                JOIN t_org g ON g.id = O.org_id AND g.tid = u.tid
                WHERE u.tid=#{tid} AND O.user_id=#{userId}
            """)
    Set<Long> findOrgIdsByUserId(@Param("tid") Long tid, @Param("userId") Long userId);

    @Insert("""
                <script>
                INSERT INTO t_org_user (id, user_id, org_id, is_primary) VALUES
                <foreach collection="orgUsers" item="o" index="index" separator=",">
                    (#{o.id}, #{o.userId}, #{o.orgId}, #{o.primary})
                </foreach>
                </script>
            """)
    void addOrgUser(@Param("orgUsers") List<Map<String, Object>> orgUsers);

    @Select("SELECT org_id FROM t_org_user WHERE user_id=#{userId} AND is_primary")
    Long primaryOrg(Long userId);

    @Delete("""
                <script>
                DELETE FROM t_org_user ou USING t_user u
                WHERE u.id = ou.user_id AND u.tid=#{tid} AND ou.user_id IN <foreach collection="userIds" item="userId" index="index" open="(" separator="," close=")">#{userId}</foreach>
                </script>
            """)
    void del(@Param("tid") Long tid, @Param("userIds") Set<Long> userIds);

}
