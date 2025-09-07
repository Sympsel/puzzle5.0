package ui;

import cn.hutool.core.util.StrUtil;
import entity.MainJFrame;
import entity.User;
import util.Config;
import util.UserManager;
import util.CodeGenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * 按下Tab键切换焦点
 */
public class RegisterGUI extends MainJFrame {
    private JTextField usernameTextField;
    private JTextField passwordTextField;
    private JTextField confirmPasswordTextField;
    private JTextField codeTextField;
    private JLabel codeDisplayLabel; // 新增：验证码显示标签

    private String code;
    public RegisterGUI() {
        super();
        code = CodeGenerator.getCode();
        initTextField();
        initComponents();
        setSize(400, 400);
        setLocationRelativeTo(null);
        setVisible(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int keyCode = e.getKeyCode();
                if (keyCode == KeyEvent.VK_ENTER) {
                    registerVerify();
                }
            }
        });
    }

    public void setTextField(String username, String password, String confirmPassword, String code) {
        usernameTextField.setText(username);
        passwordTextField.setText(password);
        confirmPasswordTextField.setText(confirmPassword);
        codeTextField.setText(code);
    }


    private void initTextField() {
        this.usernameTextField = new JTextField(20);
        this.passwordTextField = new JTextField(20);
        this.confirmPasswordTextField = new JTextField(20);
        this.codeTextField = new JTextField(20);

        codeTextField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    registerVerify();
                }
            }
        });
    }

    @Override
    public void initComponents() {
        setLayout(new BorderLayout());

        setTop();
        setTextFields();
        setButtons();
    }

    private void setTop() {
        JPanel panel = new JPanel();
        JLabel label = createLabel("拼图游戏 - 注册", 150, 50);
        panel.add(label);
        add(panel, BorderLayout.NORTH);
        // todo 删除测试颜色
        panel.setBackground(Color.cyan);
    }

    private void setButtons() {
        JPanel panel = new JPanel();
        JButton finishButton = createButton("完成", 100, 30, true, _ -> {
            registerVerify();
        });
        JButton backButton = createButton("返回", 100, 30, true,  _ -> {
            LoginGUI loginGUI = new LoginGUI();
            loginGUI.setTextContent("", "");
            dispose();
        });

        addAll(panel, finishButton, backButton);
        panel.setSize(400, 100);
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        // todo 去除调试颜色
        panel.setBackground(Color.green);
        add(panel, BorderLayout.SOUTH);
    }

    private void setTextFields() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 10, 5);

        TextFieldLayout(panel, gbc, confirmPasswordTextField, "确认密码：", 2, 100, 30);

        // 修改验证码部分的布局
        JPanel codePanel = new JPanel(new BorderLayout(5, 0));
        codePanel.add(codeTextField, BorderLayout.CENTER);

        // 创建验证码显示标签，设置大小和样式
        codeDisplayLabel = new JLabel(code, SwingConstants.CENTER);
        codeDisplayLabel.setPreferredSize(new Dimension(codeTextField.getPreferredSize().width / 2,
                codeTextField.getPreferredSize().height));
        codeDisplayLabel.setOpaque(true);
        codeDisplayLabel.setBackground(Color.LIGHT_GRAY);
        codeDisplayLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        codePanel.add(codeDisplayLabel, BorderLayout.EAST);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel("验证码："), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        panel.add(codePanel, gbc);
        gbc.weightx = 0.0;

        TextFieldLayout(panel, gbc, usernameTextField, "用户名：", 0, 100, 30);
        TextFieldLayout(panel, gbc, passwordTextField, "密码：", 1, 100, 30);

        panel.setPreferredSize(new Dimension(300, 300));
        add(panel, BorderLayout.CENTER);
    }

    private void registerVerify() {
        String usernameInput = usernameTextField.getText().toLowerCase();
        String passwordInput = passwordTextField.getText();
        String confirmPasswordInput = confirmPasswordTextField.getText();
        String codeInput = codeTextField.getText().toLowerCase();

        String regex = "^[a-zA-Z0-9]+$";
        if (!usernameInput.matches(regex) || !passwordInput.matches(regex)) {
            JOptionPane.showMessageDialog(this, "用户名或密码不能含有特殊字符！");
            return;
        }

        if (usernameInput.isEmpty() || passwordInput.isEmpty() || confirmPasswordInput.isEmpty() || codeInput.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请完善注册信息！");
            return;
        }

        if (StrUtil.isBlank(usernameInput) || StrUtil.isBlank(passwordInput)) {
            JOptionPane.showMessageDialog(this, "用户名或密码不能为含有空字符！");
            return;
        }

        if (UserManager.userExists(usernameInput)) {
            JOptionPane.showMessageDialog(this, "用户名已存在！");
            return;
        }

        if (!passwordInput.equals(confirmPasswordInput)) {
            JOptionPane.showMessageDialog(this, "两次输入密码不一致！");
            return;
        }

        if (!codeInput.equals(code.toLowerCase())) {
            JOptionPane.showMessageDialog(this, "验证码错误！");
            code = CodeGenerator.getCode();
            codeDisplayLabel.setText(code); // 更新验证码显示
            return;
        }

        User user = new User(usernameInput, passwordInput, null, null, null);
        UserManager.saveUserToFile(user);

        Config.saveLastUser(usernameInput);

        LoginGUI loginGUI = new LoginGUI();
        loginGUI.setTextContent(usernameInput, passwordInput);
        dispose();
    }
}