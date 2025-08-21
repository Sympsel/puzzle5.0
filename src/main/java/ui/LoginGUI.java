package ui;

import entity.MainJFrame;
import info.User;
import util.UserManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * 按下Tab键切换焦点
 */
public class LoginGUI extends MainJFrame {
    private JTextField usernameTextField;
    private JTextField passwordTextField;

    public void setTextContent(String username, String password) {
        usernameTextField.setText(username);
        passwordTextField.setText(password);

    }

    public LoginGUI() {
        super();

        initTextField();
        initComponents();

        enableInputMethods(false);
        setVisible(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int keyCode = e.getKeyCode();
                if (keyCode == KeyEvent.VK_ENTER) {
                    loginVerify();
                }
            }
        });
    }

    private void initTextField() {
        this.usernameTextField = new JTextField(20);
        this.passwordTextField = new JTextField(20);

        passwordTextField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loginVerify();
                }
            }
        });
    }

    @Override
    public void updateMenuBar() {
        JMenu functionMenu = getFunctionMenu();
        functionMenu.add(new JMenuItem("注销账号"));
        functionMenu.add(new JMenuItem("退出登录"));
        functionMenu.add(new JSeparator());
    }

    @Override
    public void initComponents() {
        setLayout(new BorderLayout());

        setTextFields();
        setTop();
        setButtons();
    }

    private void setTextFields() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 10, 5);

        TextFieldLayout(panel, gbc, usernameTextField, "用户名：", 0, 100, 30);
        TextFieldLayout(panel, gbc, passwordTextField, "密码：", 1, 100, 30);

        panel.setPreferredSize(new Dimension(300, 300));
        add(panel, BorderLayout.CENTER);
    }

    private void setTop() {
        JPanel panel = new JPanel();
        JLabel label = createLabel("拼图游戏 - 登录", 150, 50);
        panel.add(label);
        add(panel, BorderLayout.NORTH);
        // todo 删除测试颜色
        panel.setBackground(Color.cyan);
    }

    private void setButtons() {
        JPanel panel = new JPanel();
        JButton registerButton = createButton("注册", 100, 30, true, e -> {
            new RegisterGUI();
            dispose();
        });
        JButton loginButton = createButton("登录", 100, 30, true, _ -> {
            loginVerify();
        });

        addAll(panel, registerButton, loginButton);
        panel.setSize(400, 100);
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        // todo 去除调试颜色
        panel.setBackground(Color.green);
        add(panel, BorderLayout.SOUTH);
    }

    private void loginVerify() {
        String username = usernameTextField.getText().toLowerCase();
        String password = passwordTextField.getText();
        UserManager.loadUserFromFile();
        if (UserManager.userExists(username)) {
            User user = UserManager.getUser(username);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "该用户不存在，请前往注册！");
                return;
            }
            if (user.getPassword().equals(password)) {
                UserManager.setOnlineUser(user);
                new GameGUI();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "用户名或密码错误！");
            }
        } else {
            JOptionPane.showMessageDialog(this, "该用户不存在，请前往注册！");
        }
    }
}
