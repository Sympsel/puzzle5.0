package ui;

import cn.hutool.core.io.FileUtil;
import lombok.Getter;
import lombok.Setter;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;



@SuppressWarnings("unused")
public class ImageView extends JPanel {
    @Getter
    private Image image;
    private int rows;
    private int cols;
    private final File srcFile;
    @Getter
    @Setter
    private int[][] data;

    public void setDateElement(int x, int y, int value) {
        data[x][y] = value;
    }

    public int getDataElement(int x, int y) {
        return data[x][y];
    }

    public ImageView(String filePath) {
        this.srcFile = new File(filePath);
        try (FileInputStream fis = new FileInputStream(filePath)) {
            image = ImageIO.read(fis);
            int h = image.getHeight(null);
            int w = image.getWidth(null);
            setBounds(0, 0, w, h);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        enableInputMethods(false);
    }

    public ImageView(String filePath, int width, int height) {
        this.srcFile = new File(filePath);
        try (FileInputStream fis = new FileInputStream(filePath)) {
            image = ImageIO.read(fis);
            setBounds(0, 0, width, height);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        enableInputMethods(false);
    }

    public ImageView(String filePath, int width, int height, int rows, int cols) {
        try (FileInputStream fis = new FileInputStream(filePath)) {
            image = ImageIO.read(fis);

            this.srcFile = new File(filePath);
            String type = FileUtil.getType(srcFile);
            if (!srcFile.exists()) {
                throw new RuntimeException("文件不存在: " + filePath);
            }
            this.rows = rows;
            this.cols = cols;
            this.setSize(width, height);
            this.setPreferredSize(new Dimension(width, height));

            File runtimeDir = getFile();

            if (type == null || type.isEmpty()) {
                throw new RuntimeException("无法识别文件类型: " + filePath);
            }

            // 标准化文件类型（JPEG格式处理）
            String standardizedType = type.toLowerCase();
            if ("jpg".equals(standardizedType) || "jpeg".equals(standardizedType)) {
                standardizedType = "jpeg";
            }

            // 加载并调整图片大小
            BufferedImage resizedImage = loadAndResizeImage(filePath, width, height);
            image = resizedImage;

            // 保存调整后的图片
            File dest = new File(runtimeDir, "whole." + type);
            boolean success = ImageIO.write(resizedImage, standardizedType, dest);
            if (!success) {
                // 如果写入失败，尝试使用PNG格式作为备选
                success = ImageIO.write(resizedImage, "png", new File(runtimeDir, "whole.png"));
                if (!success) {
                    throw new RuntimeException("写入文件失败，格式: " + standardizedType);
                }
            }

            // 切割图片并保存
            cropAndSaveImages(resizedImage, rows, cols, runtimeDir, type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

//        addKeyListener(this);
        enableInputMethods(false);
    }

    private File getFile() {
        File runtimeDir = new File("run");
        if (!runtimeDir.exists()) {
            boolean mkStatus = runtimeDir.mkdirs();
            if (!mkStatus) {
                throw new RuntimeException("创建目录失败");
            }
        }
        // 运行时目录，先删除旧图片，再创建
        if (runtimeDir.exists()) {
            File[] files = runtimeDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    boolean delete = file.delete();
                    if (!delete) {
                        throw new RuntimeException("删除文件失败！");
                    }
                }
            }
        }
        return runtimeDir;
    }

    private BufferedImage loadAndResizeImage(String filePath, int width, int height) {
        try (FileInputStream fis = new FileInputStream(filePath)) {
            BufferedImage originalImage = ImageIO.read(fis);
            BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics g = resizedImage.createGraphics();
            g.drawImage(originalImage, 0, 0, width, height, null);
            g.dispose();
            return resizedImage;
        } catch (IOException e) {
            throw new RuntimeException("处理图片时发生错误: " + filePath, e);
        }
    }

    private void cropAndSaveImages(BufferedImage image, int rows, int cols, File runtimeDir, String type) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("行数和列数必须大于0");
        }
        int smallImageWidth = image.getWidth() / cols;
        int smallImageHeight = image.getHeight() / rows;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int x = j * smallImageWidth;
                int y = i * smallImageHeight;

                BufferedImage subImage = image.getSubimage(x, y, smallImageWidth, smallImageHeight);

                int index = i * cols + j + 1;
                File subImageFile = new File(runtimeDir, index + "." + type);

                try {
                    ImageIO.write(subImage, type, subImageFile);
                } catch (IOException e) {
                    throw new RuntimeException("保存子图像失败: " + subImageFile.getName(), e);
                }
            }
        }
    }

    private Image getSubimage(Image image, int x, int y, int width, int height) {
        if (image instanceof BufferedImage) {
            return ((BufferedImage) image).getSubimage(x, y, width, height);
        } else {
            BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics g = bufferedImage.getGraphics();
            g.drawImage(image, 0, 0, width, height, x, y, x + width, y + height, null);
            g.dispose();
            return bufferedImage;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (image == null) {
            return;
        }

        if (rows == 1 && cols == 1) {
            drawImage(g, image, 0, 0, getWidth(), getHeight());
        } else if (rows > 1 && cols > 1) {
            drawCroppedImages(g);
        } else {
            throw new RuntimeException("非法的行数或列数！");
        }
    }

    public void drawImage(Graphics g, Image image, int x, int y, int width, int height) {
        g.drawImage(image, x, y, width, height, null);
    }

    public void drawCroppedImages(Graphics g) {
        if (data == null) {
            return;
        }

        if (data.length != rows || data[0].length != cols) {
            throw new RuntimeException("数据行列数与图片切割行列数不匹配！");
        }

        int smallImageWidth = image.getWidth(null) / cols;
        int smallImageHeight = image.getHeight(null) / rows;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int x = j * smallImageWidth;
                int y = i * smallImageHeight;

                // 根据data中的值确定绘制哪个子图像
                int dataIndex = data[i][j];
                if (dataIndex > 0) {
                    // 计算对应子图像在原图中的位置
                    int srcRow = (dataIndex - 1) / cols;
                    int srcCol = (dataIndex - 1) % cols;
                    int srcX = srcCol * smallImageWidth;
                    int srcY = srcRow * smallImageHeight;

                    // 从原图中获取子图像
                    Image subImage = getSubimage(image, srcX, srcY, smallImageWidth, smallImageHeight);

                    // 在目标位置绘制子图像
                    drawImage(g, subImage, x, y, smallImageWidth, smallImageHeight);
                }
            }
        }
    }
}