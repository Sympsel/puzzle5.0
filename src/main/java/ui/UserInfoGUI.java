package ui;

import cn.hutool.core.io.FileUtil;
import info.Record;
import info.User;
import util.UserManager;
import util.GUIUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.TreeSet;

public class UserInfoGUI extends JDialog {
    private Object[][] data;
    private JTable table;
    private JLabel avgStepsLabel;
    private JLabel avgTimeLabel;
    private JLabel minStepsLabel;
    private JLabel minTimeLabel;
    private JLabel avatarLabel;
    private Window parent;

    public UserInfoGUI(Window parent) {
        this.parent = parent;
        setTitle("用户数据");
        setSize(700, 500);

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

        // 左侧面板 - 包含头像和用户名
        JPanel leftPanel = new JPanel(new BorderLayout(5, 0));

        // 使用工具类创建头像和用户标签
        User onlineUser = UserManager.getOnlineUser();
        avatarLabel = GUIUtil.createAvatarLabel(onlineUser.getUsername(), 50);
        JLabel userLabel = GUIUtil.createUserLabel(onlineUser, new Font("微软雅黑", Font.BOLD, 16));

        leftPanel.add(avatarLabel, BorderLayout.WEST);
        leftPanel.add(userLabel, BorderLayout.CENTER);

        // 功能按钮区域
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
                createButton("退出登录", _ -> logout())
        };

        for (JButton button : buttons) {
            buttonPanel.add(button);
        }

        return buttonPanel;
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
        // 禁止重新排列列
        table.getTableHeader().setReorderingAllowed(false);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // 创建底部面板（保持不变）
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        // 修改为4列统计信息
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("统计信息"));

        updateData();

        Font statsFont = new Font("微软雅黑", Font.BOLD, 14);
        avgStepsLabel.setFont(statsFont);
        avgTimeLabel.setFont(statsFont);
        minStepsLabel.setFont(statsFont);
        minTimeLabel.setFont(statsFont);

        statsPanel.add(avgStepsLabel);
        statsPanel.add(avgTimeLabel);
        statsPanel.add(minStepsLabel);
        statsPanel.add(minTimeLabel);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(_ -> dispose());
        actionPanel.add(closeButton);

        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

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
        // 重新计算并更新统计信息
        updateData();
        // 重新验证和重绘
        revalidate();
        repaint();
    }

    private void updateData() {
        double avgSteps = 0;
        double avgTime = 0;
        int minSteps = 0;
        long minTime = 0;

        TreeSet<Record> records = UserManager.getOnlineUser().getRecords();
        if (records != null) {
            for (Record record : records) {
                avgSteps += record.getStep();
                avgTime += record.getUseTime();
                minSteps = minSteps == 0 ? record.getStep() : Math.min(minSteps, record.getStep());
                minTime = minTime == 0 ? record.getUseTime() : Math.min(minTime, record.getUseTime());
            }
            int size = records.size();
            avgSteps /= size;
            avgTime /= size;
        }

        avgStepsLabel = new JLabel(String.format("平均步数: %.1f", avgSteps), JLabel.CENTER);
        avgTimeLabel = new JLabel(String.format("平均用时: %.1f秒", avgTime), JLabel.CENTER);
        minStepsLabel = new JLabel("最少步数: " + minSteps, JLabel.CENTER);
        minTimeLabel = new JLabel("最少用时: " + minTime + "秒", JLabel.CENTER);
    }
}
