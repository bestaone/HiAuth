package cn.hiauth.server.utils;

import cn.hiauth.server.entity.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ResourceUtils {

    public static List<Resource> sort(List<Resource> datas) {
        // 找到所有根节点
        List<Resource> root = new ArrayList<>();
        datas.forEach(i -> {
            if (i.getPid() == null) {
                root.add(i);
            }
        });
        // 从根节点开始构建
        List<Resource> list = new ArrayList<>();
        root.forEach(i -> {
            list.add(i);
            list.addAll(getChild(i, datas));
        });
        return list;
    }

    private static List<Resource> getChild(Resource node, List<Resource> datas) {
        List<Resource> list = new ArrayList<>();
        if (node != null) {
            datas.forEach(i -> {
                if (Objects.equals(node.getId(), i.getPid())) {
                    list.add(i);
                    list.addAll(getChild(i, datas));
                }
            });
        }
        return list;
    }

}
