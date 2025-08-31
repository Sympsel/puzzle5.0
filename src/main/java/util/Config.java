
// 在 util 包中创建 Config.java
package util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;

import java.io.File;
import java.util.*;

@SuppressWarnings("all")
public class Config {
    private static final File configFile = new File("config.json");

    private Config() {
        throw new AssertionError("不可实例化的对象：Config");
    }

    public static void saveLastUser(String username) {
        set("lastLoginUsername", username);
    }

    public static String getLastUser() {
        try {
            if (isConfigExist()) {
                String content = FileUtil.readUtf8String(configFile);
                Map<String, Object> config = JSONUtil.toBean(content, Map.class);
                return (String) config.get("lastLoginUsername");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Object get(String key) {
        try {
            if (isConfigExist()) {
                String content = FileUtil.readUtf8String(configFile);
                Map<String, Object> config = JSONUtil.toBean(content, Map.class);
                return config.get(key);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String getStr(String key) {
        Object o = get(key);
        if (o == null) {
            throw new RuntimeException("键" + key + "不存在");
        }
        return (String) o;
    }

    public static int getInt(String key) {
        Object o = get(key);
        if (o == null) {
            throw new RuntimeException("键" + key + "不存在");
        }
        return (int) o;
    }

    public static void set(String key, Object value) {
        Map<String, Object> config = new HashMap<>();

        // 先读取现有配置
        try {
            if (FileUtil.exist(configFile)) {
                String content = FileUtil.readUtf8String(configFile);
                if (content != null && !content.isEmpty()) {
                    config = JSONUtil.toBean(content, Map.class);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 更新指定键值
        config.put(key, value);

        // 保存完整配置
        try {
            FileUtil.writeUtf8String(JSONUtil.formatJsonStr(JSONUtil.toJsonStr(config)), configFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 从配置文件中移除指定的键值对
     * @param key 要移除的键
     */
    public static void remove(String key) {
        Map<String, Object> config = new HashMap<>();

        // 先读取现有配置
        try {
            if (FileUtil.exist(configFile)) {
                String content = FileUtil.readUtf8String(configFile);
                if (content != null && !content.isEmpty()) {
                    config = JSONUtil.toBean(content, Map.class);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return; // 如果读取失败，直接返回
        }

        // 移除指定键
        if (config.containsKey(key)) {
            config.remove(key);

            // 保存更新后的配置
            try {
                FileUtil.writeUtf8String(JSONUtil.formatJsonStr(JSONUtil.toJsonStr(config)), configFile);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static List<String> getStringList(String key) {
        try {
            if (FileUtil.exist(configFile)) {
                String content = FileUtil.readUtf8String(configFile);
                Map<String, Object> config = JSONUtil.toBean(content, Map.class);
                Object value = config.get(key);
                if (value != null) {
                    return JSONUtil.toList(JSONUtil.parseArray(value), String.class);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public static HashSet<String> getStringSet(String key) {
        List<String> stringList = getStringList(key);
        return new HashSet<>(stringList);
    }
    
    public static boolean isContains(String key) {
        return get(key) != null;
    }
    
    private static boolean isConfigExist() {
        return FileUtil.exist(configFile);
    }
}