package cn.hiauth.server.controller.common;

import cn.hiauth.server.api.vo.SysMenuVo;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.File;
import cn.hiauth.server.service.FileService;
import cn.hiauth.server.utils.Constant;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.R;
import cn.webestar.scms.commons.SysCode;
import io.micrometer.core.instrument.util.IOUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Validated
@ResourceApi
@RestController
@RequestMapping("/api/common")
public class CommonController {

    private static String menu;
    private static String tenantMenu;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private FileService fileService;

    @PostMapping("/codes")
    public R codes() {
        String[] codes = new String[]{"AC_100100", "AC_100110", "AC_100120", "AC_100010"};
        return R.ok(codes);
    }

    @GetMapping("/sysMenus")
    public R<List<SysMenuVo>> sysMenus(@RequestParam("type") Integer type) throws IOException {
        String file = "/mock/sysMenu.json";
        String json = null;
        if (type == 1) {
            if (menu == null) {
                ClassPathResource resource = new ClassPathResource(file);
                menu = IOUtils.toString(resource.getInputStream());
                menu = menu.replace("\"{commonIsHide}\"", "false")
                        .replace("\"{systemIsHide}\"", "false")
                        .replace("\"{tenantIsHide}\"", "true");
            }
            json = menu;
        } else if (type == 2) {
            if (tenantMenu == null) {
                ClassPathResource resource = new ClassPathResource(file);
                tenantMenu = IOUtils.toString(resource.getInputStream());
                tenantMenu = tenantMenu.replace("\"{commonIsHide}\"", "false")
                        .replace("\"{systemIsHide}\"", "true")
                        .replace("\"{tenantIsHide}\"", "false");
            }
            json = tenantMenu;
        }
        List<SysMenuVo> list = objectMapper.readValue(json, List.class);
        return R.ok(list);
    }

    @GetMapping("/sysAction")
    public R<Map<String, ?>> sysAction() throws IOException {
        ClassPathResource resource = new ClassPathResource("/mock/sysAction.json");
        String content = IOUtils.toString(resource.getInputStream());
        Map<String, ?> map = objectMapper.readValue(content, Map.class);
        return R.ok(map);
    }

    @PostMapping("/file/uploadImg")
    public R<String> handleFileUpload(@RequestParam("file") MultipartFile file) throws IOException {
        Assert.isTrue(!file.isEmpty(), SysCode.biz(1), "文件错误");
        Assert.isTrue(file.getSize() < 500 * 1024, SysCode.biz(2), "文件大小不得超过0.5M");
        String filename = file.getOriginalFilename();
        Assert.notNull(filename, SysCode.biz(3), "文件名错误");
        String extName = filename.substring(filename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString().replace("-", "") + extName;
        File f = new File();
        f.setCode(newFileName);
        f.setOriginName(filename);
        f.setName(newFileName);
        f.setExt(extName);
        f.setData(file.getBytes());
        fileService.save(f);
        Map<String, String> map = new HashMap<>();
        map.put("fileUrl", Constant.IMG_API + newFileName);
        return R.ok(Constant.IMG_API + newFileName);
    }

}
