
// 在 util 包中创建 ConfigManager.java
package util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {
    private static final File configFile = new File("config.json");

    @SuppressWarnings("all")
    public static void saveLastUser(String username) {
        Map<String, Object> config = new HashMap<>();
        config.put("lastLoginUsername", username);

        try {
            FileUtil.writeUtf8String(JSONUtil.formatJsonStr(JSONUtil.toJsonStr(config)), configFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("all")
    public static String getLastUser() {
        try {
            if (FileUtil.exist(configFile)) {
                String content = FileUtil.readUtf8String(configFile);
                Map<String, Object> config = JSONUtil.toBean(content, Map.class);
                return (String) config.get("lastLoginUsername");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}