// 修改 ImageManager.java 文件
package util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ImageManager {


    public static JPanel createImagePanel(File folder) {
        JPanel mainPanel = new JPanel(new BorderLayout());

        List<File> images = listImages(folder);
        if (images.isEmpty()) {
            JLabel emptyLabel = new JLabel("目录下无图片！", SwingConstants.CENTER);
            mainPanel.add(emptyLabel, BorderLayout.CENTER);
            return mainPanel;
        }

        /* ---------- 流式缩略图面板 ---------- */
        JPanel flowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        List<ThumbnailLabel> labels = new ArrayList<>();
        for (File img : images) {
            ThumbnailLabel lbl = new ThumbnailLabel(img);
            labels.add(lbl);
            flowPanel.add(lbl);
        }

        /* ---------- 预览窗口（单例） ---------- */
        JDialog previewDialog = new JDialog(SwingUtilities.getWindowAncestor(mainPanel), "预览", Dialog.ModalityType.MODELESS);
        previewDialog.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        JLabel previewLabel = new JLabel("", SwingConstants.CENTER);
        previewDialog.add(new JScrollPane(previewLabel));

        // 添加关闭按钮到预览窗口
//        JPanel previewButtonPanel = new JPanel();
//        JButton closePreviewButton = new JButton("关闭");
//        closePreviewButton.addActionListener(e -> previewDialog.setVisible(false));
//        previewButtonPanel.add(closePreviewButton);
//        previewDialog.add(previewButtonPanel, BorderLayout.SOUTH);

        /* ---------- 全局键盘监听 ---------- */
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(e -> {
                    if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_SPACE) {
                        List<ThumbnailLabel> sel = getSelected(labels);
                        if (sel.size() != 1) return false; // 仅唯一选中时响应

                        if (!previewDialog.isVisible()) {
                            showPreview(sel.getFirst().imgFile, previewLabel, previewDialog);
                        } else {
                            previewDialog.setVisible(false);
                        }
                        return true; // 消费空格
                    }
                    return false;
                });

        mainPanel.add(new JScrollPane(flowPanel), BorderLayout.CENTER);

        // 添加操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(_ -> {
            mainPanel.removeAll();
            JPanel newPanel = createImagePanel(folder);
            mainPanel.add(newPanel, BorderLayout.CENTER);
            mainPanel.revalidate();
            mainPanel.repaint();
        });

        buttonPanel.add(refreshButton);
        mainPanel.add(buttonPanel, BorderLayout.NORTH);

        return mainPanel;
    }

    /* ---------------------------- 工具方法 ---------------------------- */

    private static List<File> listImages(File folder) {
        List<File> list = new ArrayList<>();
        File[] fs = folder.listFiles();
        if (fs == null) return list;
        for (File f : fs) {
            String n = f.getName().toLowerCase();
            if (n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png")
                    || n.endsWith(".gif") || n.endsWith(".bmp")) list.add(f);
        }
        return list;
    }

    private static List<ThumbnailLabel> getSelected(List<ThumbnailLabel> labels) {
        List<ThumbnailLabel> sel = new ArrayList<>();
        for (ThumbnailLabel lbl : labels) if (lbl.selected) sel.add(lbl);
        return sel;
    }

    private static void showPreview(File imgFile, JLabel label, JDialog dialog) {
        ImageIcon src = new ImageIcon(imgFile.getAbsolutePath());
        Image img = src.getImage();

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int maxW = (int) (screen.width * 0.9);
        int maxH = (int) (screen.height * 0.9);

        int w = img.getWidth(null);
        int h = img.getHeight(null);

        if (w > maxW || h > maxH) {
            double scale = Math.min(1.0 * maxW / w, 1.0 * maxH / h);
            w = (int) (w * scale);
            h = (int) (h * scale);
        }

        Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(scaled));
        dialog.setTitle("预览 - " + imgFile.getName());
        dialog.setSize(w + 20, h + 40);
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }

    /* ---------------------------- 缩略图组件 ---------------------------- */

    private static class ThumbnailLabel extends JLabel {
        private static final int SIZE = 150;
        private final File imgFile;
        private boolean selected = false;

        ThumbnailLabel(File imgFile) {
            super();
            this.imgFile = imgFile;
            setPreferredSize(new Dimension(SIZE, SIZE));
            setHorizontalAlignment(CENTER);
            setVerticalAlignment(CENTER);
            setOpaque(true);
            setBackground(Color.WHITE);

            try {
                ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
                Image scaled = icon.getImage()
                        .getScaledInstance(SIZE, SIZE, Image.SCALE_SMOOTH);
                setIcon(new ImageIcon(scaled));
            } catch (Exception e) {
                setText("无法加载图片");
                setHorizontalAlignment(SwingConstants.CENTER);
            }

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int index = getIndex();
                    List<ThumbnailLabel> all = getAllSiblings();

                    if (SwingUtilities.isLeftMouseButton(e)) {
                        if (e.isControlDown()) {
                            // Ctrl+单击：切换单张
                            setSelected(!selected);
                        } else if (e.isShiftDown()) {
                            // Shift+单击：区间选择
                            int lastSel = lastSelectedIndex(all);
                            if (lastSel != -1) {
                                int from = Math.min(lastSel, index);
                                int to   = Math.max(lastSel, index);
                                clearAllSelection(all);
                                for (int i = from; i <= to; i++) all.get(i).setSelected(true);
                            } else {
                                clearAllSelection(all);
                                setSelected(true);
                            }
                        } else {
                            // 普通单击：单选
                            clearAllSelection(all);
                            setSelected(true);
                        }
                    }
                }
            });
        }

        /* ------------------- 选择逻辑辅助 ------------------- */

        private List<ThumbnailLabel> getAllSiblings() {
            Component[] comps = getParent().getComponents();
            List<ThumbnailLabel> list = new ArrayList<>();
            for (Component c : comps) if (c instanceof ThumbnailLabel) list.add((ThumbnailLabel) c);
            return list;
        }

        private int getIndex() {
            return getAllSiblings().indexOf(this);
        }

        private static int lastSelectedIndex(List<ThumbnailLabel> list) {
            for (int i = list.size() - 1; i >= 0; i--)
                if (list.get(i).selected) return i;
            return -1;
        }

        private static void clearAllSelection(List<ThumbnailLabel> list) {
            for (ThumbnailLabel lbl : list) lbl.setSelected(false);
        }

        private void setSelected(boolean b) {
            selected = b;
            setBorder(selected
                    ? BorderFactory.createLineBorder(Color.RED, 3)
                    : BorderFactory.createEmptyBorder());
        }
    }
}
