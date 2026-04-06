import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdvancedCalculator extends JFrame {
    private JTextField display;
    private double firstNumber = 0;
    private double memory = 0;  // 记忆存储
    private String operator = "";
    private boolean newInput = true;
    
    public AdvancedCalculator() {
        setTitle("java计算器");
        setSize(400, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // 显示框
        display = new JTextField();
        display.setFont(new Font("Consolas", Font.BOLD, 32));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(new Color(50, 50, 50));
        display.setForeground(Color.WHITE);
        
        // 按钮布局
        String[][] buttons = {
            {"MC", "MR", "M+", "M-", "C"},
            {"7", "8", "9", "/", "√"},
            {"4", "5", "6", "*", "x²"},
            {"1", "2", "3", "-", "1/x"},
            {"0", ".", "=", "+", "De"}
        };
        
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 5, 5, 5));
        panel.setBackground(new Color(240, 240, 240));
        
        // 添加按钮
        for (String[] row : buttons) {
            for (String text : row) {
                JButton btn = new JButton(text);
                btn.setFont(new Font("微软雅黑", Font.BOLD, 18));
                btn.addActionListener(new ButtonListener());
                
                // 设置按钮颜色
                if (text.equals("=")) {
                    btn.setBackground(new Color(76, 175, 80));
                    btn.setForeground(Color.WHITE);
                } else if (text.matches("[MC]|[MR]|[M+]|[M-]")) {
                    btn.setBackground(new Color(255, 193, 7));
                } else if (text.matches("[√]|[x²]|[1/x]")) {
                    btn.setBackground(new Color(33, 150, 243));
                    btn.setForeground(Color.WHITE);
                } else if (text.equals("C") || text.equals("De")) {
                    btn.setBackground(new Color(244, 67, 54));
                    btn.setForeground(Color.WHITE);
                } else if (text.matches("[/]|[*]|[-]|[+]")) {
                    btn.setBackground(new Color(255, 87, 34));
                    btn.setForeground(Color.WHITE);
                }
                
                panel.add(btn);
            }
        }
        
        setLayout(new BorderLayout(10, 10));
        add(display, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
        
        // 设置内边距
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        setVisible(true);
    }
    
    class ButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String cmd = e.getActionCommand();
            String currentText = display.getText();
            
            try {
                // 数字和小数点
                if (cmd.matches("[0-9.]")) {
                    if (newInput) {
                        display.setText(cmd);
                        newInput = false;
                    } else {
                        // 避免多个小数点
                        if (cmd.equals(".") && currentText.contains(".")) {
                            return;
                        }
                        display.setText(currentText + cmd);
                    }
                }
                // 运算符
                else if (cmd.matches("[+\\-*/]")) {
                    firstNumber = Double.parseDouble(display.getText());
                    operator = cmd;
                    newInput = true;
                }
                // 等号
                else if (cmd.equals("=")) {
                    double secondNumber = Double.parseDouble(display.getText());
                    double result = calculate(firstNumber, secondNumber, operator);
                    display.setText(formatResult(result));
                    newInput = true;
                }
                // 平方
                else if (cmd.equals("x²")) {
                    double num = Double.parseDouble(display.getText());
                    display.setText(formatResult(num * num));
                    newInput = true;
                }
                // 平方根
                else if (cmd.equals("√")) {
                    double num = Double.parseDouble(display.getText());
                    if (num < 0) {
                        JOptionPane.showMessageDialog(null, "负数没有平方根");
                    } else {
                        display.setText(formatResult(Math.sqrt(num)));
                    }
                    newInput = true;
                }
                // 倒数
                else if (cmd.equals("1/x")) {
                    double num = Double.parseDouble(display.getText());
                    if (num == 0) {
                        JOptionPane.showMessageDialog(null, "除数不能为0");
                    } else {
                        display.setText(formatResult(1 / num));
                    }
                    newInput = true;
                }
                // 记忆功能
                else if (cmd.equals("MC")) {
                    memory = 0;
                } else if (cmd.equals("MR")) {
                    display.setText(String.valueOf(memory));
                    newInput = true;
                } else if (cmd.equals("M+")) {
                    memory += Double.parseDouble(display.getText());
                    newInput = true;
                } else if (cmd.equals("M-")) {
                    memory -= Double.parseDouble(display.getText());
                    newInput = true;
                }
                // 清空
                else if (cmd.equals("C")) {
                    display.setText("0");
                    firstNumber = 0;
                    operator = "";
                    newInput = true;
                }
                // 退格
                else if (cmd.equals("De")) {
                    if (currentText.length() > 1) {
                        display.setText(currentText.substring(0, currentText.length() - 1));
                    } else {
                        display.setText("0");
                        newInput = true;
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "输入格式错误！");
                display.setText("0");
                newInput = true;
            } catch (ArithmeticException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
                display.setText("0");
                newInput = true;
            }
        }
        
        private double calculate(double a, double b, String op) {
            switch (op) {
                case "+": return a + b;
                case "-": return a - b;
                case "*": return a * b;
                case "/": 
                    if (b == 0) throw new ArithmeticException("除数不能为0！");
                    return a / b;
                default: return b;
            }
        }
        
        private String formatResult(double result) {
            // 如果是整数，去掉小数点
            if (result == (long) result) {
                return String.valueOf((long) result);
            }
            // 限制小数位数
            return String.format("%.10f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdvancedCalculator());
    }
}