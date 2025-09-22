package com.explainsf.springaicoding.Controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
public class CaptchaController {

    @Autowired
    private DefaultKaptcha producer;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/captcha")
    public void getCaptcha(HttpServletResponse response) throws Exception {
        // 生成文字
        String text = producer.createText();
        // 生成图片
        BufferedImage image = producer.createImage(text);

        // 随机生成一个 key 返回给前端
        String captchaId = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set("captcha:" + captchaId, text, 60, TimeUnit.SECONDS);

        // 把 key 返回给前端 (放在响应头 或者 额外接口返回 json，这里简单用 header)
        response.setHeader("Captcha-Id", captchaId);

        // 写图片流
        response.setContentType("image/jpeg");
        OutputStream os = response.getOutputStream();
        ImageIO.write(image, "jpg", os);
        os.flush();
        os.close();
    }
}
