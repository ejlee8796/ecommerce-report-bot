package com.company.bi.bot;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;

import com.company.bi.bot.ecommerce.ECommerceStarter;

@EnableAutoConfiguration(exclude={DataSourceAutoConfiguration.class})
@SpringBootApplication
public class BotApplication {

	@Autowired ECommerceStarter eCommerceStarter;

	public static void main(String[] args) throws Exception {
		if (args.length < 1) {
			System.err.println("Usage: java -jar bot.jar <serviceId>");
			System.exit(1);
		}

		int serviceId = Integer.parseInt(args[0]);

		ConfigurableApplicationContext context = SpringApplication.run(BotApplication.class, args);
		BotApplication app = context.getBean(BotApplication.class);

		app.eCommerceStarter.start(serviceId);

		if (context != null) { context.close(); }
	}

}
