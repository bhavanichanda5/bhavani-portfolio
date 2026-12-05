# Portfolio

Personal portfolio site built with Spring Boot. The backend serves the page, exposes the content as JSON, and handles the contact form. The frontend is plain HTML, CSS and JavaScript with no build step.

## Live Demo

🔗 **https://bhavani-portfolio-k623.onrender.com/**

Hosted on Render's free tier, so the first load after a period of inactivity can take up to a minute while the instance wakes up.

## Stack

- Java 17, Spring Boot 3.3 (Web, Validation)
- Vanilla JS frontend, rendered from the API response
- Resend for contact-form email
- Docker, deployed on Render

## How it works

All content (skills, projects, experience, links) lives in `portfolio.json`. The frontend fetches it from `/api/portfolio` on load and builds the page, so updating the site means editing one JSON file and redeploying.

| Method | Endpoint         | Description                             |
| ------ | ---------------- | --------------------------------------- |
| GET    | `/api/portfolio` | Returns the portfolio content as JSON   |
| POST   | `/api/contact`   | Validates a message and emails it to me |

The contact endpoint has a hidden honeypot field and a limit of 5 messages per hour per IP. It sends mail through Resend's HTTP API rather than SMTP, because Render's free tier blocks outbound SMTP ports.

## Project structure

```
src/main
├── java/com/bhavani/portfolio
│   ├── PortfolioApplication.java
│   ├── PortfolioController.java    # REST endpoints, rate limiting
│   ├── PortfolioService.java       # loads portfolio.json
│   ├── ContactService.java         # Resend integration
│   ├── ContactRequest.java         # request DTO + validation
│   └── ApiExceptionHandler.java
└── resources
    ├── portfolio.json
    ├── application.properties
    └── static/                     # index.html, css, js, images, resume
```

## Run locally

Requires JDK 17+ and Maven.

```bash
mvn spring-boot:run
```

Then open http://localhost:8080. Without an API key, contact messages are only logged to the console.

## Configuration

| Variable         | Description                                   |
| ---------------- | --------------------------------------------- |
| `RESEND_API_KEY` | Resend API key. If unset, emails are skipped  |
| `PORT`           | Server port (set by Render, defaults to 8080) |

The sender and recipient addresses are set in `application.properties` (`portfolio.mail.from` / `portfolio.mail.to`). Resend's test sender can only deliver to the address the account was created with. Sending to others requires a verified domain.

## Deployment

The `Dockerfile` does a multi-stage build (Maven, then a slim JRE image). On Render, create a Web Service from the repo with the Docker runtime and set `RESEND_API_KEY` under Environment. `render.yaml` is included for Blueprint deploys.

## Contact

- Email: bhavanichanda5@gmail.com
- LinkedIn: https://www.linkedin.com/in/bhavani-chanda-1ba3b93b9/
- GitHub: https://github.com/bhavanichanda5
- LeetCode: https://leetcode.com/u/chbhavani/
