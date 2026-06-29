package com.cdut.zhyldocservice;

import com.cdut.zhyldocservice.util.PasswordUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TempTest {

    @Autowired
    private PasswordUtil passwordUtil; // 你的工具类

  @Test
    public void generatePwd() {
        String encoded = passwordUtil.encode("123456");
        System.out.println("生成的密文是：");
        System.out.println(encoded);
    }
}
