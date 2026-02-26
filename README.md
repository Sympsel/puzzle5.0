# 拼图游戏 (Puzzle Game)

## 项目简介
这是一个基于Java Swing开发的拼图游戏，支持用户注册登录、多图片管理、游戏记录保存等功能。玩家可以通过键盘方向键移动拼图块，完成拼图挑战。

## 功能特性

### 用户系统
- 用户注册（含验证码功能）
- 用户登录（记录上次登录用户）
- 用户信息查看（头像、历史记录）
- 头像设置
- 账号注销

### 游戏功能
- 4x4拼图（可配置行列数）
- 键盘方向键移动拼图块
- 计时器记录游戏用时
- 步数统计
- 自动检测拼图完成
- 游戏记录保存（时间、步数）

### 图片管理
- 多图片切换
- 图片添加（支持png、jpg格式）
- 图片删除（支持多选）
- 图片预览（空格键）
- 图片自动序列化

### 配置系统
- JSON配置文件管理
- 可配置项：
    - 游戏行列数
    - 图片尺寸
    - 支持的文件类型
    - 随机打乱次数
    - 边框粗细等

## 技术栈

- **JDK版本**: Java 22
- **GUI框架**: Swing
- **构建工具**: Maven
- **主要依赖**:
    - Lombok (1.18.30) - 简化POJO代码
    - Hutool (5.8.38) - 工具类库
    - FlatLaf (3.6.1) - 现代化Swing外观
    - Gson (2.8.9) - JSON处理

## 项目结构

```
src/
├── main/
│   └── java/
│       ├── entity/          # 实体类
│       │   ├── MainJFrame.java   # 主窗口抽象类
│       │   ├── User.java         # 用户实体
│       │   └── Record.java       # 游戏记录实体
│       ├── ui/               # 界面类
│       │   ├── LoginGUI.java     # 登录界面
│       │   ├── RegisterGUI.java  # 注册界面
│       │   ├── GameGUI.java      # 游戏主界面
│       │   └── UserInfoGUI.java  # 用户信息界面
│       └── util/             # 工具类
│           ├── JsonRW.java       # JSON读写
│           ├── UserManager.java  # 用户管理
│           ├── ImageHandle.java  # 图片处理
│           ├── ImageView.java    # 图片显示组件
│           ├── ImageManager.java # 图片管理界面
│           ├── GUIUtil.java      # GUI工具类
│           ├── CodeGenerator.java# 验证码生成
│           └── FileDeal.java     # 文件操作
└── resources/                # 资源文件
    ├── default_avatar.png    # 默认头像
    └── default_image.png     # 默认游戏图片
```

## 配置文件

### config.json
```json
{
    "defaultAvatar": "src/main/java/resource/default_avatar.png",
    "defaultImage": "src/main/java/resource/default_image.png",
    "rows": 4,
    "cols": 4,
    "widthWhole": 300,
    "heightWhole": 300,
    "imageTypeSupport": ["png", "jpg"],
    "userDataDir": "userData",
    "randomCount": 1000,
    "runPath": "run",
    "wholeImageBorderSize": 3,
    "subImageBorderSize": 3
}
```

### history.json
```json
{
    "lastUsedDirectory": "图片路径",
    "lastLoginUsername": "上次登录用户名"
}
```

## 核心类说明

### 实体类
- **User**: 用户信息（用户名、密码、图片集、记录集、头像）
- **Record**: 游戏记录（时间、步数、用时）
- **MainJFrame**: 主窗口基类（菜单栏、快捷键等通用功能）

### 界面类
- **LoginGUI**: 登录界面，显示上次登录用户头像
- **RegisterGUI**: 注册界面，含验证码功能
- **GameGUI**: 游戏主界面，拼图逻辑核心
- **UserInfoGUI**: 用户信息界面，显示历史记录和统计信息

### 工具类
- **UserManager**: 用户管理（登录状态、用户集合操作）
- **JsonRW**: JSON文件读写（配置、历史记录）
- **ImageHandle**: 图片切割处理
- **ImageView**: 自定义图片显示组件
- **ImageManager**: 图片管理界面（缩略图、多选、预览）

## 游戏操作

### 键盘操作
- **方向键**: 移动空白块周围的图片
- **ESC**: 退出游戏
- **R**: 重新开始
- **空格**: 随机切换图片
- **N**: 添加图片
- **H**: 查看用户信息
- **Q**: 显示/隐藏原图（调试功能）

### 图片管理操作
- **Ctrl+单击**: 多选图片
- **Shift+单击**: 区间选择
- **Delete**: 删除选中图片
- **空格**: 预览选中图片

## 安装运行

1. 确保JDK 22已安装
2. 克隆项目
3. 使用Maven编译打包：
   ```bash
   mvn clean package
   ```
4. 或者直接运行主类 `Main`

## 注意事项

- 首次运行会自动创建`userData`和`run`目录
- 用户数据保存在`userData/[用户名]/`目录下
- 游戏运行时的临时图片保存在`run/`目录
- 支持png、jpg格式图片
- 建议使用方形图片以获得最佳体验
