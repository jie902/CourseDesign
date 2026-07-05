package guat.lxy.smarshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class SmarShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmarShopApplication.class, args);
    }

}
