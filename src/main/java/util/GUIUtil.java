package util;

import entity.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.HashSet;

public class GUIUtil {
    public static final HashSet<String> typeSupport = Config.getStringSet("imageTypeSupport");

    /**
     * 设置文件选择器
     * @param title 标题
     * @param typeSupport 支持的文件类型，以字符串HashSet集合传入
     * @return 文件选择结果
     */
    public static JFileChooser setAndGetFileChooser(String title, HashSet<String> typeSupport) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(title);
        fileChooser.setCurrentDirectory(new File("."));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        if (typeSupport != null) {
            for (String type : typeSupport) {
                FileFilter filter = new FileNameExtensionFilter(type.toUpperCase() + "文件（*." + type + "）", type);
                fileChooser.addChoosableFileFilter(filter);
            }
        }
        return fileChooser;
    }

    public static JLabel createAvatarLabel(String username, int size) {
        JLabel avatarLabel = new JLabel(new ImageIcon(Inner(username, size)));
        avatarLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        return avatarLabel;
    }

    // 创建用户信息标签的公共方法
    public static JLabel createUserLabel(User user, Font font) {
        JLabel userLabel = new JLabel("用户名: " + user.getUsername());
        userLabel.setFont(font);
        userLabel.setBorder(new EmptyBorder(0, 10, 0, 0));
        return userLabel;
    }

    // 刷新头像的公共方法
    public static void refreshAvatar(JLabel avatarLabel, String username, int size) {
        avatarLabel.setIcon(new ImageIcon(Inner(username, size)));
    }

    private static Image Inner(String username, int size) {
        String filename = Config.getStr("userDataDir") + "/" + username + "/avatar/0.png";
        File avatarFile = new File(filename);
        if (!avatarFile.exists()) {
            filename = Config.getStr("defaultAvatar");
        }
        ImageIcon originalIcon = new ImageIcon(filename);
        return originalIcon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
    }

    public static <T extends Window> void showFileSelectionDialog(T parent, String title, FileHandler fileHandler) {
        JTextField pathField = new JTextField(30);
        JButton browseButton = new JButton("从文件夹中选择");

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));

        inputPanel.add(new JLabel("文件路径:"), BorderLayout.WEST);
        inputPanel.add(pathField, BorderLayout.CENTER);
        inputPanel.add(browseButton, BorderLayout.EAST);

        panel.add(inputPanel, BorderLayout.CENTER);

        // 文件选择事件
        browseButton.addActionListener(_ -> {
            JFileChooser fileChooser = GUIUtil.setAndGetFileChooser(title, GUIUtil.typeSupport);
            if (fileChooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
                pathField.setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });

        // 显示对话框
        int option = JOptionPane.showConfirmDialog(parent, panel, title, JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION && !pathField.getText().trim().isEmpty()) {
            String filePath = pathField.getText().trim().replace("\"", "").replace("\\", "/");

            File selectedFile = new File(filePath);
            if (selectedFile.exists()) {
                try {
                    fileHandler.handle(filePath);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(parent, "处理文件时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(parent, "文件不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static JButton createButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        return button;
    }
}
