package ui;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import entity.MainJFrame;
import util.UserManager;
import info.Record;
import util.GUIUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class GameGUI extends MainJFrame {
    private int x, y;
    private ImageView imageView;
    private final int rows;
    private final int cols;
    private Timer timer;
    private int step;
    private long time;
    /**
     * 整图的宽度，不是界面的宽度
     */
    private final int width;
    /**
     * 整图的高度，不是界面的宽度
     */
    private final int height;
    /**
     * 当前图片
     */
    private String path;

    public GameGUI() {
        super();
        System.out.println("当前用户：" + UserManager.getOnlineUser().getUsername());

        // todo 行列可配置
        rows = cols = 4;
        this.step = 0;
        this.time = 0;
        this.width = 300;
        this.height = 300;
        // todo 从在线用户加载图片
        this.path = "D:\\Code\\program\\puzzle5.0\\userData\\sympsel\\images\\1.jpg";

        setSize(400, 400);
        initComponents();
        enableInputMethods(false);

        setFocusable(true);
        requestFocus();
        setLocationRelativeTo(null);
        setAlwaysOnTop(true);

        setVisible(true);

        dealWithLogic();
    }

    private void dealWithLogic() {
        timer = new Timer(1000, _ -> {
            time++;
            System.out.println("Time: " + time + " seconds");
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (isGameOver()) {
                    dealAfterGameOver();
                } else {
                    if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_UP ||
                            code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_DOWN) {
                        timer.start();
                        move(code);
                        step++;
                        imageView.repaint();
                        if (isGameOver()) {
                            dealAfterGameOver();
                        }
                    }
                }

                if (code == KeyEvent.VK_Q) {
                    Graphics g = imageView.getGraphics();
                    imageView.drawImage(g, imageView.getImage(), 0, 0, imageView.getWidth(), imageView.getHeight());
                    g.dispose();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_Q) {
                    Graphics g = imageView.getGraphics();
                    imageView.drawCroppedImages(g);
                    repaint();
                    g.dispose();
                }
            }
        });
    }

    private boolean isGameOver() {
        if (x != rows - 1 || y != cols - 1) {
            return false;
        }
        for (int i = 0; i < rows - 1; i++) {
            for (int j = 0; j < cols; j++) {
                if (imageView.getDataElement(i, j) != i * cols + j + 1) {
                    return false;
                }
            }
        }

        for (int i = rows - 1, j = 0; j < cols - 1; j++) {
            if (imageView.getDataElement(i, j) != i * cols + j + 1) {
                return false;
            }
        }
        return imageView.getDataElement(rows - 1, cols - 1) == 0;
    }

    /**
     * time为 0 说明是调用一键通关获胜的，不予记录
     */
    private void dealAfterGameOver() {
        JOptionPane.showOptionDialog(this, "你完成了拼图！", "游戏结束", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, new Object[]{"回车继续"}, "重新开始");

        if (time != 0) {
            System.out.println("step: " + step);
            System.out.println("time: " + time);
            // todo 处理结束
            Record record = new Record(DateUtil.now(), step, time);
            UserManager.addRecord(UserManager.getOnlineUser().getUsername(), record);
        }
        step = 0;
        timer.stop();
        replay();
    }

    private void replay() {
        System.out.println("重新开始");

        step = 0;
        time = 0;
        if (timer != null) {
            timer.stop();
        }

        disruptImage();

        // 请求焦点，确保键盘监听器正常工作
        requestFocusInWindow();

        // 重新绘制
        imageView.repaint();
    }

    @Override
    public void initComponents() {
        setLayout(new BorderLayout());
        initImage();
        JPanel panel = new JPanel(new GridBagLayout());
        panel.add(imageView);
        add(panel, BorderLayout.SOUTH);
    }

    @Override
    public void updateMenuBar() {
        JMenu functionMenu = getFunctionMenu();

        JMenuItem restartItem = new JMenuItem("重新开始");
        restartItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0));
        restartItem.addActionListener(_ -> replay());

        JMenuItem addImageItem = new JMenuItem("添加图片");
        addImageItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, 0));
        addImageItem.addActionListener(_ -> addImage());


        JMenuItem usrInfoItem = new JMenuItem("用户信息");
        usrInfoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, 0));
        usrInfoItem.addActionListener(_ -> getHistory());

        addAll(functionMenu, restartItem);
        functionMenu.addSeparator();
        addAll(functionMenu, addImageItem, usrInfoItem);
        functionMenu.addSeparator();


    }

    private void initImage() {
        imageView = new ImageView(path, width, height, rows, cols);
        imageView.setData(new int[rows][cols]);
        disruptImage();
    }

    private void addImage() {
        GUIUtil.showFileSelectionDialog(this, "选择一张图片（尽量是方形的）", filePath -> {
            UserManager.addImage(UserManager.getOnlineUser().getUsername(), filePath);
            JOptionPane.showMessageDialog(this, "添加成功！");
        });
    }

    private void getHistory() {
        new UserInfoGUI();
    }

    private void recoverImage() {
        int[][] data = new int[rows][cols];
        for (int i = 0; i < rows * cols - 1; i++) {
            data[i / rows][i % cols] = i + 1;
        }
        data[rows - 1][cols - 1] = 0;
        x = rows - 1;
        y = cols - 1;
        imageView.setData(data);
        imageView.repaint();
    }

    private void disruptImage() {
        recoverImage();
        Random r = new Random();
        for (int i = 0; i < 1000; i++) {
            move(r.nextInt(4) + 37);
        }
        imageView.repaint();
    }

    /**
     * 交换位置 -因为swing坐标系x, y与数组坐标系x, y相反，所以参数x参数y在取值的时候会对调
     *
     * @param newX 新位置的x坐标
     * @param newY 新位置的y坐标
     */
    @SuppressWarnings("all")
    private void swap(int newX, int newY) {
        if (x == newX && y == newY) {
            return;
        }
        int temp = imageView.getDataElement(y, x);

        imageView.setDateElement(y, x, imageView.getDataElement(newY, newX));
        imageView.setDateElement(newY, newX, temp);
        x = newX;
        y = newY;
    }

    private void move(int VK_CODE) {
        switch (VK_CODE) {
            case 37:
                if (x != 0) {
                    swap(x - 1, y);
                }
                break;
            case 38:
                if (y != 0) {
                    swap(x, y - 1);
                }
                break;
            case 39:
                if (x != cols - 1) {
                    swap(x + 1, y);
                }
                break;
            case 40:
                if (y != rows - 1) {
                    swap(x, y + 1);
                }
                break;
        }
    }

    public static void testPrint(int[][] data) {
        if (data == null) {
            System.out.println("data is null");
            return;
        }
        for (int[] ints : data) {
            for (int val : ints) {
                System.out.print(val + " ");
            }
            System.out.println();
        }
    }
}
