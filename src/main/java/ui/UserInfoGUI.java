package ui;

import cn.hutool.core.io.FileUtil;
import info.Record;
import info.User;
import util.Config;
import util.FileDeal;
import util.UserManager;
import util.GUIUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Objects;
import java.util.TreeSet;

public class UserInfoGUI extends JDialog {
    private Object[][] data;
    private JTable table;
    private JLabel avgStepsLabel;
    private JLabel avgTimeLabel;
    private JLabel minStepsLabel;
    private JLabel minTimeLabel;
    private JLabel avatarLabel;
    private final Window parent;

    public UserInfoGUI(Window parent) {
        this.parent = parent;
        setTitle("用户数据");
        setSize(700, 410);

        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 1. 顶部面板 - 现在包含头像和用户信息
        add(createTopPanel(), BorderLayout.NORTH);

        // 2. 中部面板 - 记录表格
        add(createCenterPanel(), BorderLayout.CENTER);

        // 3. 底部面板 - 统计信息和操作按钮
        add(createBottomPanel(), BorderLayout.SOUTH);

        setAlwaysOnTop(true);
        setModal(true);
        setVisible(true);
    }

    private void loadHistory() {
        User onlineUser = UserManager.getOnlineUser();
        TreeSet<Record> records = onlineUser.getRecords();
        data = new Object[records.size()][3];

        for (int i = 0; i < records.size(); i++) {
            Record record = records.toArray(new Record[0])[i];
            data[i][0] = record.getDateTime();
            data[i][1] = record.getStep();
            data[i][2] = record.getUseTime();
        }
    }

    // 创建顶部面板
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel leftPanel = new JPanel(new BorderLayout(5, 0));

        User onlineUser = UserManager.getOnlineUser();
        avatarLabel = GUIUtil.createAvatarLabel(onlineUser.getUsername(), 50);
        JLabel userLabel = GUIUtil.createUserLabel(onlineUser, new Font("微软雅黑", Font.BOLD, 16));

        leftPanel.add(avatarLabel, BorderLayout.WEST);
        leftPanel.add(userLabel, BorderLayout.CENTER);

        JPanel rightPanel = getButtonPanel(onlineUser);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel getButtonPanel(User onlineUser) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        // 可配置的按钮列表
        JButton[] buttons = {
                createButton("设置头像", _ -> setAvatar()),
                createButton("清空记录", _ -> confirmAndClearRecords(onlineUser)),
                createButton("退出登录", _ -> logout()),
                createButton("注销账号", _ -> cancelAccount())
        };

        for (JButton button : buttons) {
            buttonPanel.add(button);
        }
        return buttonPanel;
    }

    private void cancelAccount() {
        int i = JOptionPane.showOptionDialog(this, "确定要注销登录吗？这将删除你所有信息", "注销账号",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, new Object[]{"确定", "取消"}, "取消");
        if (i == JOptionPane.NO_OPTION) {
            return;
        }
        User onlineUser = UserManager.getOnlineUser();
        UserManager.removeUser(onlineUser);
        UserManager.removeRunData();
        File userDataDir = new File(Config.getStr("userDataDir") + "/" + onlineUser.getUsername());
        if (userDataDir.exists()) {
            FileDeal.deleteDirectory(userDataDir);
        }
        parent.dispose();
        this.dispose();
        new LoginGUI();
    }

    private void logout() {
        int i = JOptionPane.showOptionDialog(this, "确定要退出登录吗？", "退出登录",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, new Object[]{"确定", "取消"}, "取消");
        if (i == JOptionPane.NO_OPTION) {
            return;
        }
        UserManager.removeRunData();
        parent.dispose();
        this.dispose();
        new LoginGUI();
    }

    private JButton createButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        return button;
    }

    private void confirmAndClearRecords(User onlineUser) {
        int i = JOptionPane.showConfirmDialog(this, "确定要清空所有记录吗？", "提示", JOptionPane.YES_NO_OPTION);
        if (i == JOptionPane.YES_OPTION) {
            UserManager.clearRecordsAndSave(onlineUser, this);
        }
    }

    private void setAvatar() {
        GUIUtil.showFileSelectionDialog(this, "选择头像（尽量是方形的）", filePath -> {
            String username = UserManager.getOnlineUser().getUsername();
            String avatarPath = "userData/" + username + "/avatar/0.png";
            System.out.println(avatarPath);
            FileUtil.copy(new File(filePath), new File(avatarPath), true);
            UserManager.saveAvatarToFile(username, avatarPath);
            JOptionPane.showMessageDialog(this, "设置成功！");
            refresh();
        });
    }

    // 创建中部表格面板（保持不变）
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("历史记录", createHistoryPanel());
         tabbedPane.addTab("图片管理", createImageManagementPanel());
         tabbedPane.addTab("设置", createSettingsPanel());
        panel.add(tabbedPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 左侧面板 - 配置项列表
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("配置项"));
        leftPanel.setPreferredSize(new Dimension(150, 0));

        // 配置项列表
        String[] configItems = {"用户数据路径", "运行路径", "默认头像", "默认图片", "图片逆向打乱次数",
                "游戏整图宽度", "游戏整图高度", "游戏图片行数", "游戏图片列数"};
        JList<String> configList = new JList<>(configItems);
        configList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        configList.setSelectedIndex(0);

        JScrollPane listScrollPane = new JScrollPane(configList);
        leftPanel.add(listScrollPane, BorderLayout.CENTER);

        // 右侧面板 - 配置详情
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("配置详情"));

        // 创建卡片面板用于切换不同配置项的详情
        JPanel detailPanel = new JPanel(new CardLayout());

        // 用户数据路径配置面板
        JPanel userDataDirPanel = createConfigDetailPanel("userDataDir", "用户数据存储路径");
        detailPanel.add(userDataDirPanel, "用户数据路径");

        // 运行路径配置面板
        JPanel runPathPanel = createConfigDetailPanel("runPath", "程序运行时数据路径");
        detailPanel.add(runPathPanel, "运行路径");

        // 默认头像配置面板
        JPanel defaultAvatarPanel = createConfigDetailPanel("defaultAvatar", "默认头像路径");
        detailPanel.add(defaultAvatarPanel, "默认头像");

        // 默认图片配置面板
        JPanel defaultImagePanel = createConfigDetailPanel("defaultImage", "默认游戏图片路径");
        detailPanel.add(defaultImagePanel, "默认图片");

        JPanel disruptStepPanel = createConfigDetailPanel("randomCount", "图片逆向打乱次数");
        detailPanel.add(disruptStepPanel, "图片逆向打乱次数");

        JPanel widthPanel = createConfigDetailPanel("widthWhole", "游戏整图宽度");
        detailPanel.add(widthPanel, "游戏整图宽度");

        JPanel heightPanel = createConfigDetailPanel("heightWhole", "游戏整图高度");
        detailPanel.add(heightPanel, "游戏整图高度");

        JPanel rowsPanel = createConfigDetailPanel("rows", "游戏图片行数");
        detailPanel.add(rowsPanel, "游戏图片行数");

        JPanel colsPanel = createConfigDetailPanel("cols", "游戏图片列数");
        detailPanel.add(colsPanel, "游戏图片列数");

        rightPanel.add(detailPanel, BorderLayout.CENTER);

        // 监听列表选择变化
        configList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = configList.getSelectedValue();
                CardLayout cl = (CardLayout) (detailPanel.getLayout());
                cl.show(detailPanel, selected);
            }
        });

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createConfigDetailPanel(String configKey, String description) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 描述标签
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(descLabel, BorderLayout.NORTH);

        // 配置值显示和编辑区域
        JPanel valuePanel = new JPanel(new BorderLayout(5, 5));

        JLabel valueLabel = new JLabel("当前值:");
        String text;
        if (Config.get(configKey) instanceof String) {
            text = Config.getStr(configKey);
        } else if (Config.get(configKey) instanceof Integer) {
            text = String.valueOf(Config.getInt(configKey));
        } else {
            throw new RuntimeException("未知类型: " + Objects.requireNonNull(Config.get(configKey)).getClass().getName());
        }
        JTextField valueField = new JTextField(text);
        valueField.setEditable(false);

        JButton editButton = new JButton("修改");
        JButton selectButton = new JButton("选择文件");

        // 根据配置项类型决定是否显示文件选择按钮
        if (configKey.contains("avatar") || configKey.contains("image")) {
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            buttonPanel.add(editButton);
            buttonPanel.add(selectButton);

            selectButton.addActionListener(_ ->
                GUIUtil.showFileSelectionDialog(this, "选择文件", filePath -> {
                    Config.set(configKey, filePath);
//                    Config.save();
                    valueField.setText(filePath);
                }));
        } else {
            editButton.setText("编辑");
        }

        editButton.addActionListener(_ -> {
            String newValue = JOptionPane.showInputDialog(this,
                    "请输入新的值:", Config.get(configKey));
            if (newValue != null && !newValue.trim().isEmpty()) {
                if (newValue.matches("\\d+")) {
                    Config.set(configKey, Integer.parseInt(newValue));
                } else {
                    Config.set(configKey, newValue);
                }
//                Config.save();
                valueField.setText(newValue);
            }
        });

        valuePanel.add(valueLabel, BorderLayout.WEST);
        valuePanel.add(valueField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(editButton);
        if (configKey.contains("avatar") || configKey.contains("image")) {
            buttonPanel.add(selectButton);
        }

        valuePanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(valuePanel, BorderLayout.CENTER);

        // 显示配置键名
        JLabel keyLabel = new JLabel("配置键: " + configKey);
        keyLabel.setFont(new Font("微软雅黑", Font.ITALIC, 12));
        keyLabel.setForeground(Color.GRAY);
        panel.add(keyLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel mainPanel = new JPanel(new BorderLayout());
        String[] columns = {"记录时间", "步数", "用时(秒)"};
        loadHistory();
        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);
        table.getTableHeader().setReorderingAllowed(false);

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        updateData();

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("统计信息"));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font statsFont = new Font("微软雅黑", Font.BOLD, 14);
        avgStepsLabel.setFont(statsFont);
        avgTimeLabel.setFont(statsFont);
        minStepsLabel.setFont(statsFont);
        minTimeLabel.setFont(statsFont);

        statsPanel.add(avgStepsLabel);
        statsPanel.add(avgTimeLabel);
        statsPanel.add(minStepsLabel);
        statsPanel.add(minTimeLabel);

        mainPanel.add(statsPanel, BorderLayout.SOUTH);

        panel.add(mainPanel, BorderLayout.CENTER);
        return panel;
    }


    private JPanel createImageManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("图片管理功能正在开发中...");

        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        panel.add(titleLabel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        // 只保留操作按钮
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(_ -> dispose());
        actionPanel.add(closeButton);

        panel.add(actionPanel, BorderLayout.CENTER);

        return panel;
    }

    public void refresh() {
        User onlineUser = UserManager.getOnlineUser();
        String onlineUsername = onlineUser.getUsername();
        // 刷新头像
        GUIUtil.refreshAvatar(avatarLabel, onlineUsername, 50);
        // 重新加载用户数据
        UserManager.loadUserFromFile();
        // 重新加载历史记录数据
        loadHistory();
        // 更新表格数据
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        // 清空现有数据
        model.setRowCount(0);
        for (Object[] row : data) {
            model.addRow(row);
        }
        updateData();
        revalidate();
        repaint();
    }

    private void updateData() {
        double avgSteps = 0;
        double avgTime = 0;
        int minSteps = 0;
        long minTime = 0;

        TreeSet<Record> records = UserManager.getOnlineUser().getRecords();
        if (records != null && !records.isEmpty()) {
            for (Record record : records) {
                avgSteps += record.getStep();
                avgTime += record.getUseTime();
                minSteps = minSteps == 0 ? record.getStep() : Math.min(minSteps, record.getStep());
                minTime = minTime == 0 ? record.getUseTime() : Math.min(minTime, record.getUseTime());
            }
            int size = records.size();
            avgSteps /= size;
            avgTime /= size;
        } else {
            avgSteps = -1;
            avgTime = -1;
            minSteps = -1;
            minTime = -1;
        }

        avgStepsLabel = new JLabel(String.format("平均步数: %.1f", avgSteps), JLabel.CENTER);
        avgTimeLabel = new JLabel(String.format("平均用时: %.1f秒", avgTime), JLabel.CENTER);
        minStepsLabel = new JLabel("最少步数: " + minSteps, JLabel.CENTER);
        minTimeLabel = new JLabel("最少用时: " + minTime + "秒", JLabel.CENTER);
    }
}
