import util.FileHandler;
import util.GUIUtil;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class Collect {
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
}
