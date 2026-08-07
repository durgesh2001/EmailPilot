package com.email.EmailPilot;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmailPilotApplication {

	public static void main(String[] args) {

		// Print working directory to see where Java is running from
		String currentDirectory = System.getProperty("user.dir");
		System.out.println("📂 Current Working Directory: " + currentDirectory);

		try {
			// Configure Dotenv to look explicitly in the working directory
			Dotenv dotenv = Dotenv.configure()
					.directory(currentDirectory)
					.filename(".env")
					.load(); // Removed ignoreIfMissing() so it throws an error if not found

			dotenv.entries().forEach(entry -> {
				System.setProperty(entry.getKey(), entry.getValue());
				System.out.println("✅ Loaded from .env -> " + entry.getKey() + " = " + entry.getValue());
			});

		} catch (Exception e) {
			System.err.println("❌ CRITICAL ERROR: Could not find or read .env file!");
			System.err.println("Details: " + e.getMessage());
			System.err.println("Please make sure a file named '.env' exists directly inside: " + currentDirectory);
		}

		SpringApplication.run(EmailPilotApplication.class, args);
	}

}
