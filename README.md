# Bhavani Chanda – Portfolio (Java + Spring Boot)

Spring Boot 3 backend serving a responsive HTML/CSS/JS frontend.

- `GET  /api/portfolio` – returns all content from `src/main/resources/portfolio.json`
- `POST /api/contact` – validated contact form (honeypot + 5 msgs/hour/IP limit; messages are emailed to you via Resend)

## Run locally in VS Code

1. Install JDK 17+ and Maven (or the VS Code "Extension Pack for Java" + "Spring Boot Extension Pack").
2. Open this folder in VS Code.
3. Terminal: `mvn spring-boot:run`
4. Open http://localhost:8080

## Edit your content

Change text, links, projects in `src/main/resources/portfolio.json` (no Java changes needed).
Replace `static/images/profile.jpg` and `static/Bhavani_Chanda_Resume.docx` to update photo/resume.

## Deploy on Render

1. Push this folder to a new GitHub repo.
2. Render → New → Web Service → select the repo → Language/Runtime: **Docker** → Create.
   (Or New → Blueprint, which reads `render.yaml`.)
3. Done: Render builds the Dockerfile and gives you a public URL.

Note: free Render services sleep after inactivity, so the first visit may take ~30-60 s.

## Get contact messages in your Gmail (Resend, works on Render free tier)

1. Sign up free at https://resend.com using **bhavanichanda5@gmail.com** (use the same Gmail).
2. In Resend: API Keys -> Create API Key -> copy it.
3. On Render: your service -> Environment -> add `RESEND_API_KEY` = (your key) -> Save (it redeploys).
4. Every message sent from the contact form now arrives in your inbox. Hit **Reply** to answer the visitor directly.

Locally, without a key, messages are only printed in the terminal.
Check the Spam folder the first time. To send from your own domain or to other addresses, verify a domain in Resend and change `portfolio.mail.from` / `portfolio.mail.to` in `application.properties`.

## Live Demo

[Visit My Portfolio](https://bhavani-portfolio-k623.onrender.com/)
