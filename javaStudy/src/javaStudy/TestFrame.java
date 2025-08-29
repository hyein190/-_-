package javaStudy;


import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;
import java.util.Random;

public class TestFrame extends JFrame{
	
	Random random = new Random();
	 int a=random.nextInt(100);
	 int b=random.nextInt(100);

	public TestFrame() {
		setTitle("곱셈 연습");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(500,300);

		Container contentPane = getContentPane();
		contentPane.setLayout(null);
		
		JLabel newLabel = new JLabel(a+"*"+b);
		newLabel.setBounds(182,59,124,15);
		contentPane.add(newLabel);
		
		JButton newBtn = new JButton("입력");
		newBtn.setBounds(150,133,70,23);
		contentPane.add(newBtn);
		
		JButton newBtn2 = new JButton("다음");
		newBtn2.setBounds(240,133,70,23);
		contentPane.add(newBtn2);
		
		JTextField textfield = new JTextField();
		textfield.setBounds(190,203,96,21);
		contentPane.add(textfield);
		textfield.setColumns(10);
		
		newBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	String answerStr=textfield.getText();
            	int answer = Integer.valueOf(answerStr);
            	if(answer==a*b) {
            		newLabel.setText("정답");
            	}
            	else {
            		newLabel.setText("오답");
            	}


            }
        });
		
		newBtn2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
           	 a=random.nextInt(100);
        	 b=random.nextInt(100);
        	 newLabel.setText(a+"*"+b);
            }
        });
		setVisible(true);
	}
	
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		TestFrame tf= new TestFrame();
	}

}
