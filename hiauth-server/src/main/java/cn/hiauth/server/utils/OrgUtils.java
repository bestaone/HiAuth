package cn.hiauth.server.utils;

import cn.hiauth.server.entity.Org;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class OrgUtils {

    public static List<Org> sort(List<Org> orgs) {
        // 找到所有根节点
        List<Org> root = new ArrayList<>();
        orgs.forEach(i -> {
            if (i.getPid() == null) {
                root.add(i);
            }
        });
        // 从根节点开始构建
        List<Org> list = new ArrayList<>();
        root.forEach(i -> {
            list.add(i);
            list.addAll(getChild(i, orgs));
        });
        return list;
    }

    private static List<Org> getChild(Org org, List<Org> orgs) {
        List<Org> list = new ArrayList<>();
        if (org != null) {
            orgs.forEach(i -> {
                if (Objects.equals(org.getId(), i.getPid())) {
                    list.add(i);
                    list.addAll(getChild(i, orgs));
                }
            });
        }
        return list;
    }

}
