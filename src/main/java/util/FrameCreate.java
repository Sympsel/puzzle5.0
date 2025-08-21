package util;

import javax.swing.*;
import java.awt.event.KeyListener;

public class FrameCreate {
    /**
     *
     * @param jFrame 窗口的对象
     * @param title 标题
     * @param width 宽度
     * @param height 高度
     * @param canResize 是否可改变窗口大小
     * @param isAlwaysOnTop 是否置顶
     * @param getFocusable 是否获取焦点
     * @param actionOnClose 关闭窗口时行为
     * @param keyListener 键盘监听
     */
    public static void createFrame(JFrame jFrame, String title, int width, int height,
                                   boolean canResize, boolean isAlwaysOnTop, boolean getFocusable,
                                   int actionOnClose, KeyListener keyListener) {
        // 窗口标题
        jFrame.setTitle(title);
        // 窗口大小
        jFrame.setSize(width, height);
        // 取消默认对齐
        jFrame.setLayout(null);
        jFrame.setAlwaysOnTop(isAlwaysOnTop);
        jFrame.setResizable(canResize);
        jFrame.setDefaultCloseOperation(actionOnClose);
        jFrame.setLocationRelativeTo(null);
        // 是否启用输入法
        jFrame.enableInputMethods(false);
        jFrame.addKeyListener(keyListener);
        jFrame.setFocusable(getFocusable);

        jFrame.setVisible(true);
    }

    public static void createWindow(JDialog jDialog, String picturePath) {
        //创建管理图片的容器
        JLabel jLabel = new JLabel(new ImageIcon(picturePath));
        jLabel.setBounds(0, 0, 180, 180);
        jDialog.getContentPane().add(jLabel);
        jDialog.setSize(200, 200);
        jDialog.setAlwaysOnTop(true);
        jDialog.setLocationRelativeTo(null);
        jDialog.setModal(true);
        jDialog.setVisible(true);
    }
}
