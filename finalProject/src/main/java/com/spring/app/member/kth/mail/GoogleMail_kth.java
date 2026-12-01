package com.spring.app.member.kth.mail;

import java.util.Properties;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

@Component
public class GoogleMail_kth {

    // 회원가입 인증메일 보내기
    public void sendMail(String email, String certificationCode) {

        sendMail(email, certificationCode, "회원가입");

    }


    // 인증 목적에 따른 이메일 보내기
    public void sendMail(String email, String certificationCode, String purpose) {

        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();

        mailSender.setHost("smtp.gmail.com");
        mailSender.setPort(587);
        mailSender.setUsername("rhinoceros445@gmail.com");
        mailSender.setPassword("bajk cell jgqb pxoo");
        mailSender.setDefaultEncoding("UTF-8");

        Properties prop = mailSender.getJavaMailProperties();

        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");
        prop.put("mail.smtp.starttls.required", "true");
        prop.put("mail.smtp.connectiontimeout", "5000");
        prop.put("mail.smtp.timeout", "5000");
        prop.put("mail.smtp.writetimeout", "5000");

        // 메일 내용 작성
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(mailSender.getUsername());
        message.setTo(email);

        // 인증 목적에 따른 메일 제목
        message.setSubject("[한식맛ZIP] " + purpose + " 이메일 인증");

        // 메일 본문
        message.setText(
        		
            "한식맛ZIP에서 "+ purpose + "을 위한 인증번호를 안내드립니다.\n\n"
            + "인증번호는 " + certificationCode + " 입니다.\n\n"
            + "5분 이내에 인증번호를 입력해주세요.\n\n"
        );

        // 메일 발송
        mailSender.send(message);

    }

}