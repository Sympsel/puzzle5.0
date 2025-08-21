package ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UserInfoGUI extends JFrame {
    static {
        FlatLightLaf.setup();
    }

    public UserInfoGUI() {
        setTitle("步数历史记录查看器 - sympsel");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 1. 顶部面板 - 现在包含头像和用户信息
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // 2. 中部面板 - 记录表格
        JPanel centerPanel = createCenterPanel();
        add(centerPanel, BorderLayout.CENTER);

        // 3. 底部面板 - 统计信息和操作按钮
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // 创建顶部面板（带头像）
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 左侧面板 - 包含头像和用户名
        JPanel leftPanel = new JPanel(new BorderLayout(5, 0));

        // 添加方形头像
        ImageIcon originalIcon = new ImageIcon("D:\\Code\\program\\puzzle\\userData\\sympsel\\34.png");
        Image scaledImage = originalIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
        JLabel avatarLabel = new JLabel(new ImageIcon(scaledImage));
        avatarLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));

        // 用户名标签向右移动
        JLabel userLabel = new JLabel("用户名: sympsel");
        userLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        userLabel.setBorder(new EmptyBorder(0, 10, 0, 0)); // 左边距10px

        leftPanel.add(avatarLabel, BorderLayout.WEST);
        leftPanel.add(userLabel, BorderLayout.CENTER);

        // 功能按钮区域
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = new JButton("刷新数据");
        JButton exportBtn = new JButton("导出记录");

        buttonPanel.add(refreshBtn);
        buttonPanel.add(exportBtn);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    // 创建中部表格面板（保持不变）
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        String[] columns = {"记录时间", "步数", "用时(秒)"};
        Object[][] data = {
                {"2025-08-17 18:03:58", 129, 34},
                {"2025-08-17 17:56:44", 154, 48},
                {"2025-08-17 17:39:27", 135, 36},
                {"2025-08-17 17:16:19", 135, 74},
                {"2025-08-17 17:12:19", 129, 35}
        };

        // 创建不可编辑的TableModel
        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // 所有单元格都不可编辑
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 禁止重新排列列
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // 创建底部面板（保持不变）
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        // 修改为4列统计信息
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("统计信息"));

        // 计算统计数据（基于示例数据）
        double avgSteps = 136.4;  // (129+154+135+135+129)/5
        double avgTime = 45.4;   // (34+48+36+74+35)/5
        int minSteps = 129;      // 最小步数
        int minTime = 34;        // 最短用时

        JLabel avgStepsLabel = new JLabel(String.format("平均步数: %.1f", avgSteps), JLabel.CENTER);
        JLabel avgTimeLabel = new JLabel(String.format("平均用时: %.1f秒", avgTime), JLabel.CENTER);
        JLabel minStepsLabel = new JLabel("最少步数: " + minSteps, JLabel.CENTER);
        JLabel minTimeLabel = new JLabel("最少用时: " + minTime + "秒", JLabel.CENTER);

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
        JButton closeBtn = new JButton("关闭");
        actionPanel.add(closeBtn);

        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }



    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UserInfoGUI viewer = new UserInfoGUI();
            viewer.setVisible(true);
        });
    }
}