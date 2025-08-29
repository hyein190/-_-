package javaStudy;

import java.awt.EventQueue;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.ImageIcon;
import javax.swing.JProgressBar;
import javax.swing.JToolBar;
import javax.swing.JTextArea;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Locale;
import java.util.Random;
public class windowbuilder {
	private final cat cat = new cat();
	int HUNGER,CLEAN,HAPPY,FATIGUE,HEALTH;
	private JFrame frame;
	private Timer autoTimer;
	private final JLabel lblTime = new JLabel();
	int seconds=0;
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					windowbuilder window = new windowbuilder();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public windowbuilder() {
		
		initialize();
	}
	
	

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setBounds(100, 100, 436, 302);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		//JLabel lblNewLabel = new JLabel("New label");
		//lblNewLabel.setIcon(new ImageIcon(windowbuilder.class.getResource("/javaStudy/ChatGPT_Image_삼색고양이-removebg-preview.png")));
		
		//Image original=Toolkit

		

        
		Image originalImage = Toolkit.getDefaultToolkit().getImage("resource/ChatGPT_Image_삼색고양이-removebg-preview.png");
        Image resizedImage = originalImage.getScaledInstance(120,89,Image.SCALE_SMOOTH); //이미지 크기 조정
        ImageIcon resizedIcon = new ImageIcon(resizedImage);
        
        //JLabel lblTime_1 = new JLabel("New label");
        lblTime.setText("⏰ 00:00");
        lblTime.setBounds(15, 10, 85, 30);
        frame.getContentPane().add(lblTime);
        
        JLabel imageLabel = new JLabel(resizedIcon);
        imageLabel.setBounds(146,10,111,99);
        frame.getContentPane().add(imageLabel);
        
        JProgressBar progressBar = new JProgressBar();
        progressBar.setToolTipText("");
        progressBar.setValue(cat.getHUNGER());
        progressBar.setBounds(51, 119, 146, 14);
        frame.getContentPane().add(progressBar);
        
        JProgressBar progressBar_1 = new JProgressBar();
        progressBar_1.setValue(cat.getHAPPY());
        progressBar_1.setBounds(51, 170, 146, 14);
        frame.getContentPane().add(progressBar_1);
        
        JProgressBar progressBar_2 = new JProgressBar();
        progressBar_2.setValue(cat.getCLEAN());
        progressBar_2.setBounds(249, 119, 146, 14);
        frame.getContentPane().add(progressBar_2);
        
        JProgressBar progressBar_3 = new JProgressBar();
        progressBar_3.setValue(cat.getFATIGUE());
        progressBar_3.setBounds(51, 143, 146, 14);
        frame.getContentPane().add(progressBar_3);
        
        JProgressBar progressBar_4 = new JProgressBar();
        progressBar_4.setValue(cat.getHEALTH());
        progressBar_4.setBounds(249, 143, 146, 14);
        frame.getContentPane().add(progressBar_4);
        
        JLabel lblNewLabel = new JLabel("배고픔");
        lblNewLabel.setBounds(10, 119, 58, 15);
        frame.getContentPane().add(lblNewLabel);
        
        JLabel lblNewLabel_1 = new JLabel("행복도");
        lblNewLabel_1.setBounds(10, 170, 57, 15);
        frame.getContentPane().add(lblNewLabel_1);
        
        JLabel lblNewLabel_2 = new JLabel("피로도");
        lblNewLabel_2.setBounds(10, 143, 57, 15);
        frame.getContentPane().add(lblNewLabel_2);
        
        JLabel lblNewLabel_3 = new JLabel("청결도");
        lblNewLabel_3.setBounds(209, 118, 57, 15);
        frame.getContentPane().add(lblNewLabel_3);
        
        JLabel lblNewLabel_4 = new JLabel("건강");
        lblNewLabel_4.setBounds(209, 142, 57, 15);
        frame.getContentPane().add(lblNewLabel_4);
        
        JLabel lblNewLabel_6 = new JLabel("");
        //lblNewLabel_6.setOpaque(true);
        //lblNewLabel_6.setBackground(Color.WHITE);
        lblNewLabel_6.setBounds(280, 35, 90, 20);
        frame.getContentPane().add(lblNewLabel_6);
        
        JButton btnNewButton = new JButton("놀아주기");
        btnNewButton.setBounds(40, 230, 90, 23);
        frame.getContentPane().add(btnNewButton);
        
        JButton btnNewButton_1 = new JButton("먹이주기");
        btnNewButton_1.setBounds(40, 195, 90, 23);
        frame.getContentPane().add(btnNewButton_1);
        
        JButton btnNewButton_2 = new JButton("씻기기");
        btnNewButton_2.setBounds(150, 195, 90, 23);
        frame.getContentPane().add(btnNewButton_2);
        
        JButton btnNewButton_3 = new JButton("재우기");
        btnNewButton_3.setBounds(260, 195, 90, 23);
        frame.getContentPane().add(btnNewButton_3);
        
        JButton btnNewButton_4 = new JButton("약주기");
        btnNewButton_4.setBounds(150, 230, 90, 23);
        frame.getContentPane().add(btnNewButton_4);
        
        JButton btnNewButton_5 = new JButton("돈벌기");
        btnNewButton_5.setBounds(260, 230, 90, 23);
        frame.getContentPane().add(btnNewButton_5);
        
        JLabel lblNewLabel_5 = new JLabel("coin:"+cat.getCOIN());
        lblNewLabel_5.setBounds(351, 10, 57, 15);
        frame.getContentPane().add(lblNewLabel_5);
        //JLabel lblNewLabel_5 = new JLabel("New label");
       // lblNewLabel_5.setIcon(new ImageIcon(windowbuilder.class.getResource("/javaStudy/ChatGPT Image 다마고치 고양이 방.png")));
        //lblNewLabel_5.setBounds(10, 10, 398, 99);
        //frame.getContentPane().add(lblNewLabel_5);
        
        Image originalImage2 = Toolkit.getDefaultToolkit().getImage("resource/ChatGPT Image 다마고치 고양이 방.png");
        Image resizedImage2 = originalImage2.getScaledInstance(383,99,Image.SCALE_SMOOTH); //이미지 크기 조정
        ImageIcon resizedIcon2 = new ImageIcon(resizedImage2);
        JLabel imageLabel2 = new JLabel(resizedIcon2);
        imageLabel2.setBounds(12,10,383,99);
        frame.getContentPane().add(imageLabel2);
        
        btnNewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	cat.play();
            	lblNewLabel_6.setOpaque(true);
                lblNewLabel_6.setBackground(Color.WHITE);
            	lblNewLabel_6.setText("재밌다 냥!");
                progressBar_1.setValue(cat.getHAPPY());
             
            }}
        );
        btnNewButton_1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	cat.feed();
            	lblNewLabel_6.setOpaque(true);
                if(cat.getTF()==1){lblNewLabel_6.setBackground(Color.WHITE);lblNewLabel_6.setText("맛있다 냥!");}
                if(cat.getTF()==0){lblNewLabel_6.setBackground(Color.WHITE);lblNewLabel_6.setText("돈이 부족해 냥!");}
                progressBar.setValue(cat.getHUNGER());
                lblNewLabel_5.setText("coin:"+cat.getCOIN());
            }}
        );
        btnNewButton_2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	cat.bath();
            	lblNewLabel_6.setOpaque(true);
                lblNewLabel_6.setBackground(Color.WHITE);	
            	lblNewLabel_6.setText("깨끗해졌다 냥!");
            	progressBar_2.setValue(cat.getCLEAN());
            }}
        );
        btnNewButton_3.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	cat.sleep();
            	lblNewLabel_6.setOpaque(true);
                lblNewLabel_6.setBackground(Color.WHITE);
            	lblNewLabel_6.setText("잘 잤다 냥!");
            	progressBar_3.setValue(cat.getFATIGUE());
            }}
        );
        btnNewButton_4.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	cat.heal();
            	lblNewLabel_6.setOpaque(true);
                lblNewLabel_6.setBackground(Color.WHITE);
                if(cat.getTF()==1){lblNewLabel_6.setBackground(Color.WHITE);lblNewLabel_6.setText("다 나았다 냥!");}
                if(cat.getTF()==0){lblNewLabel_6.setBackground(Color.WHITE);lblNewLabel_6.setText("돈이 부족해 냥!");}
            	progressBar_4.setValue(cat.getHEALTH());
            	lblNewLabel_5.setText("coin:"+cat.getCOIN());
            }}
        );
        btnNewButton_5.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	int reward=Fishing.play(frame);
            	if(reward>0) {
            		cat.coin+=reward;
            
            	}else{
            		
            	}
            	
            	lblNewLabel_5.setText("coin:"+cat.getCOIN());
            }}
        );
        
        autoTimer = new Timer(2000,  e -> {
        	seconds++;
        int m = seconds/60, s = seconds%60;
        lblTime.setText(String.format("⏰ %02d:%02d", m, s));
        lblNewLabel_5.setText("coin:"+cat.getCOIN());
        lblNewLabel_6.setOpaque(false);
        lblNewLabel_6.setText("");
        cat.tick();
        progressBar.setValue(cat.getHUNGER());
        progressBar_1.setValue(cat.getHAPPY());
        progressBar_2.setValue(cat.getCLEAN());
        progressBar_3.setValue(cat.getFATIGUE());
        progressBar_4.setValue(cat.getHEALTH());
        
        
        
     
        });
        autoTimer.start();
        if(cat.getHEALTH()==0) {autoTimer.stop();}
	}
}
