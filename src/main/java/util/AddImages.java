package util;

import cn.hutool.core.io.FileUtil;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

@SuppressWarnings("unused")
public class AddImages {
    public static void setPicture(JFrame jFrame, String path) {
        ImageIcon icon = new ImageIcon(path);
        JLabel jLabel = new JLabel(icon);
        jFrame.add(jLabel);
    }

    public static void setPicture(JFrame jFrame, String path, int x, int y, int width, int height) {
        ImageIcon icon = new ImageIcon(path);
        JLabel jLabel = new JLabel(icon);
        jLabel.setBounds(x, y, width, height);
        jLabel.setBorder(new BevelBorder(BevelBorder.RAISED));
        jFrame.add(jLabel);
    }

    public static void resizeAndSplitImage(String srcPath, String destDirPath, int targetWidth, int targetHeight, int rows, int cols) {
        try {
            File srcFile = new File(srcPath);
            BufferedImage inputImage = ImageIO.read(srcFile);
            BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, inputImage.getType());

            Graphics graphics = resizedImage.getGraphics();
            graphics.drawImage(inputImage, 0, 0, targetWidth, targetHeight, null);
            graphics.dispose();

            if (!FileUtil.exist(destDirPath)) {
                FileUtil.mkdir(destDirPath);
            }

            int smallImageWidth = targetWidth / cols;
            int smallImageHeight = targetHeight / rows;

            int count = 1;
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    BufferedImage bufferedImage = resizedImage.getSubimage(col * smallImageWidth, row * smallImageHeight, smallImageWidth, smallImageHeight);

                    File outputFile = new File(destDirPath + "/" + count + ".png");
                    ImageIO.write(bufferedImage, "png", outputFile);
                    count++;
                }
            }
            System.out.println("图片已保存到：" + destDirPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String getFileType(String fileName) {
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    public static JTextField createTextFieldToAddImage(JFrame jFrame, JTextField jtextField, int x, int y, int width, int height) {
        jFrame.setLayout(null);
        jtextField.setBounds(x, y, width, height);
        jFrame.getContentPane().add(jtextField);
        return jtextField;
    }
}
