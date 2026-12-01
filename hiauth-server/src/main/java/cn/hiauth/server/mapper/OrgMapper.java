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
                INSERT INTO t_org_user (id, user_id, org_id) VALUES
                <foreach collection="orgUsers" item="o" index="index" separator=",">
                    (#{o.id}, #{o.userId}, #{o.orgId})
                </foreach>
                </script>
            """)
    void addOrgUser(@Param("orgUsers") List<Map<String, Object>> orgUsers);

    @Insert("""
                <script>
                INSERT INTO t_org_user (id, user_id, org_id) VALUES
                <foreach collection="orgUsers" item="o" index="index" separator=",">
                    (#{o.id}, #{o.userId}, #{o.orgId})
                </foreach>
                ON CONFLICT DO NOTHING
                </script>
            """)
    void modifyOrgUser(@Param("orgUsers") List<Map<String, Object>> orgUsers);

    @Delete("""
                <script>
                DELETE FROM t_org_user ou USING t_user u
                WHERE u.id = ou.user_id AND u.tid=#{tid} AND ou.user_id=#{userId}
                    AND org_id NOT IN <foreach collection="orgIds" item="orgId" index="index" open="(" separator="," close=")">#{orgId}</foreach>
                </script>
            """)
    void resetUserOrg(@Param("tid") Long tid, @Param("userId") Long userId, @Param("orgIds") Set<Long> orgIds);

    @Delete("""
                <script>
                DELETE FROM t_org_user ou USING t_user u
                WHERE u.id = ou.user_id AND u.tid=#{tid} AND ou.user_id IN <foreach collection="userIds" item="userId" index="index" open="(" separator="," close=")">#{userId}</foreach>
                </script>
            """)
    void del(@Param("tid") Long tid, @Param("userIds") Set<Long> userIds);

}
